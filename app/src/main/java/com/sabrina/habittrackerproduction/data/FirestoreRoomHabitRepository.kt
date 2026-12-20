package com.sabrina.habittrackerproduction.data

import android.util.Log
import androidx.room.withTransaction
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.android.gms.tasks.Task
import com.sabrina.habittrackerproduction.data.local.HabitDatabase
import com.sabrina.habittrackerproduction.data.local.HabitEntity
import com.sabrina.habittrackerproduction.data.local.HabitSyncStateEntity
import com.sabrina.habittrackerproduction.domain.model.Habit
import com.sabrina.habittrackerproduction.domain.model.starterHabitSuggestions
import com.sabrina.habittrackerproduction.domain.repository.HabitRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Room is the immediate local source; Firestore mirrors the signed-in user's complete habit state. */
class FirestoreRoomHabitRepository(
    private val database: HabitDatabase,
    private val firestore: FirebaseFirestore,
    private val legacyStore: LegacySharedPreferencesHabitStore
) : HabitRepository {
    private val dao = database.habitDao()
    private val syncScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun observe(userId: String): Flow<List<Habit>> = callbackFlow {
        initializeLocalCache(userId)

        val localJob = launch {
            dao.observeForUser(userId).collect { entities ->
                trySend(entities.map { it.toHabit() })
            }
        }

        val collection = habitCollection(userId)
        val listener: ListenerRegistration = collection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "Firestore habit listener failed for signed-in account", error)
                return@addSnapshotListener
            }
            if (snapshot == null || snapshot.metadata.isFromCache) return@addSnapshotListener

            syncScope.launch {
                runCatching {
                    val current = dao.getForUser(userId).map { it.toHabit() }
                    val syncDocument = snapshot.documents.firstOrNull { it.id == SYNC_STATE_DOCUMENT }
                    val cloudInitialized = syncDocument != null
                    val starterCleanupDone = (syncDocument?.getLong(STARTER_CLEANUP_VERSION_FIELD) ?: 0L) >= STARTER_CLEANUP_VERSION
                    val remoteDocuments = snapshot.documents.filter { it.id != SYNC_STATE_DOCUMENT }
                        .sortedBy { it.getLong("position") ?: Long.MAX_VALUE }
                    val allRemoteHabits = remoteDocuments.mapNotNull { documentSnapshot -> documentSnapshot.toHabitOrNull() }
                    // Older app versions stored these built-in ideas as real habits. They are
                    // identifiable by their exact template values; user-created copies have a real start date.
                    val removedStarterIds = allRemoteHabits
                        .filter { it.isUntouchedBuiltInSuggestion() }
                        .mapTo(mutableSetOf(), Habit::id)
                    val remoteHabits = allRemoteHabits.filterNot { it.id in removedStarterIds }
                    val localHabits = current.filterNot { it.isUntouchedBuiltInSuggestion() }
                    if (!cloudInitialized) {
                        // First cloud sync: preserve explicitly saved local habits, not old auto-seeded templates.
                        if (localHabits != current) {
                            database.withTransaction { dao.replaceForUser(userId, localHabits) }
                        }
                        writeRemote(userId, localHabits)
                        if (removedStarterIds.isNotEmpty()) deleteLegacyStarterSeeds(userId, removedStarterIds)
                        return@runCatching
                    }

                    val state = dao.syncState(userId)
                    val reconciled = if (state?.importedLegacyData == true) {
                        val remoteIds = remoteHabits.mapTo(mutableSetOf(), Habit::id)
                        remoteHabits + localHabits.filter { it.id !in remoteIds }
                    } else {
                        remoteHabits
                    }

                    database.withTransaction {
                        dao.replaceForUser(userId, reconciled)
                        dao.saveSyncState(HabitSyncStateEntity(userId, importedLegacyData = false))
                    }
                    if (reconciled != remoteHabits) {
                        val remoteIds = remoteHabits.mapTo(mutableSetOf(), Habit::id)
                        val additions = reconciled.filter { it.id !in remoteIds }
                        writeRemote(userId, additions, startPosition = remoteHabits.size)
                    }
                    if (removedStarterIds.isNotEmpty()) deleteLegacyStarterSeeds(userId, removedStarterIds)
                    else if (!starterCleanupDone) markCloudInitialized(userId)
                }.onFailure { failure ->
                    Log.e(TAG, "Could not reconcile local habits with Firestore", failure)
                }
            }
        }

        awaitClose {
            listener.remove()
            localJob.cancel()
        }
    }

    override suspend fun save(userId: String, habits: List<Habit>) {
        val existing = withContext(Dispatchers.IO) { dao.getForUser(userId).map { it.toHabit() } }
        withContext(Dispatchers.IO) {
            database.withTransaction {
                dao.replaceForUser(userId, habits)
                if (dao.syncState(userId) == null) {
                    dao.saveSyncState(HabitSyncStateEntity(userId, importedLegacyData = false))
                }
            }
        }
        // Firestore queues these per-habit writes while offline; Room updates immediately.
        val replacementById = habits.associateBy(Habit::id)
        val existingById = existing.associateBy(Habit::id)
        existingById.keys.minus(replacementById.keys).forEach { id ->
            habitCollection(userId).document(id).delete().addOnFailureListener { error ->
                Log.e(TAG, "Firestore could not queue habit deletion", error)
            }
        }
        habits.forEachIndexed { index, habit ->
            if (existingById[habit.id] != habit) writeRemote(userId, habit, index)
        }
        markCloudInitialized(userId)
    }

    override suspend fun deleteUserData(userId: String) {
        val collection = habitCollection(userId)
        withContext(Dispatchers.IO) {
            database.withTransaction {
                dao.deleteForUser(userId)
                dao.deleteSyncStateForUser(userId)
            }
            legacyStore.deleteForUser(userId)
        }
        val documents = collection.get().awaitResult().documents
        documents.chunked(400).forEach { page ->
            val batch = firestore.batch()
            page.forEach { batch.delete(it.reference) }
            batch.commit().awaitResult()
        }
    }

    private suspend fun initializeLocalCache(userId: String) = withContext(Dispatchers.IO) {
        database.withTransaction {
            if (dao.syncState(userId) == null) {
                val imported = legacyStore.loadIfPresent(userId)
                // Suggestions are not persisted until the user explicitly chooses one.
                dao.replaceForUser(userId, imported.orEmpty())
                dao.saveSyncState(HabitSyncStateEntity(userId, importedLegacyData = imported != null))
            }
            // Remove exact default records created by older app builds, even if this device is offline.
            val localHabits = dao.getForUser(userId).map { it.toHabit() }
            val userHabits = localHabits.filterNot { it in starterHabitSuggestions }
            if (userHabits != localHabits) dao.replaceForUser(userId, userHabits)
        }
    }

    private fun writeRemote(userId: String, habits: List<Habit>, startPosition: Int = 0) {
        habits.forEachIndexed { index, habit -> writeRemote(userId, habit, startPosition + index) }
        markCloudInitialized(userId)
    }

    private fun writeRemote(userId: String, habit: Habit, position: Int) {
        habitCollection(userId).document(habit.id)
            .set(habit.toFirestoreDocument(position))
            .addOnFailureListener { error ->
                Log.e(TAG, "Firestore could not queue habit update", error)
            }
    }

    private fun habitCollection(userId: String) =
        firestore.collection(USERS_COLLECTION)
            .document(userId)
            .collection(HABIT_DATA_COLLECTION)

    private fun markCloudInitialized(userId: String) {
        habitCollection(userId).document(SYNC_STATE_DOCUMENT)
            .set(mapOf("initialized" to true, STARTER_CLEANUP_VERSION_FIELD to STARTER_CLEANUP_VERSION))
            .addOnFailureListener { error ->
                Log.e(TAG, "Firestore could not queue sync metadata", error)
            }
    }

    private fun deleteLegacyStarterSeeds(userId: String, ids: Set<String>) {
        val batch = firestore.batch()
        ids.forEach { id -> batch.delete(habitCollection(userId).document(id)) }
        batch.set(
            habitCollection(userId).document(SYNC_STATE_DOCUMENT),
            mapOf("initialized" to true, STARTER_CLEANUP_VERSION_FIELD to STARTER_CLEANUP_VERSION)
        )
        batch.commit().addOnFailureListener { error ->
            Log.e(TAG, "Firestore could not remove previously auto-added suggestions", error)
        }
    }

    private fun Habit.isUntouchedBuiltInSuggestion(): Boolean = this in starterHabitSuggestions

    private fun Habit.toFirestoreDocument(position: Int): Map<String, Any> = mapOf(
        "position" to position,
        "name" to name,
        "category" to category,
        "emoji" to emoji,
        "color" to color,
        "reminder" to reminder,
        "days" to days.sorted(),
        "completions" to completions.sorted(),
        "startDate" to startDate.toString()
    )

    private fun com.google.firebase.firestore.DocumentSnapshot.toHabitOrNull(): Habit? = runCatching {
        Habit(
            id = id,
            name = getString("name") ?: error("Missing habit name"),
            category = getString("category") ?: error("Missing habit category"),
            emoji = getString("emoji") ?: error("Missing habit emoji"),
            color = getLong("color") ?: error("Missing habit color"),
            reminder = getString("reminder") ?: error("Missing habit reminder"),
            days = (get("days") as? List<*>)?.mapNotNull { (it as? Number)?.toInt() }?.toSet()
                ?: error("Missing repeat days"),
            completions = (get("completions") as? List<*>)?.filterIsInstance<String>()?.toSet()
                ?: error("Missing completion history"),
            startDate = java.time.LocalDate.parse(getString("startDate") ?: error("Missing start date"))
        )
    }.onFailure { failure -> Log.e(TAG, "Ignoring invalid habit document $id", failure) }.getOrNull()

    private fun HabitEntity.toHabit(): Habit = Habit(
        id = habitId,
        name = name,
        category = category,
        emoji = emoji,
        color = color,
        reminder = reminder,
        days = days.split(',').filter(String::isNotBlank).map(String::toInt).toSet(),
        completions = completions.split(',').filter(String::isNotBlank).toSet(),
        startDate = java.time.LocalDate.parse(startDate)
    )

    private fun Habit.toEntity(userId: String, position: Int): HabitEntity = HabitEntity(
        userId = userId,
        habitId = id,
        position = position,
        name = name,
        category = category,
        emoji = emoji,
        color = color,
        reminder = reminder,
        days = days.sorted().joinToString(","),
        completions = completions.sorted().joinToString(","),
        startDate = startDate.toString()
    )

    private suspend fun com.sabrina.habittrackerproduction.data.local.HabitDao.replaceForUser(
        userId: String,
        habits: List<Habit>
    ) {
        deleteForUser(userId)
        if (habits.isNotEmpty()) insertAll(habits.mapIndexed { index, habit -> habit.toEntity(userId, index) })
    }

    private companion object {
        const val TAG = "HabitSync"
        const val USERS_COLLECTION = "users"
        const val HABIT_DATA_COLLECTION = "habitData"
        const val SYNC_STATE_DOCUMENT = "_sync"
        const val STARTER_CLEANUP_VERSION_FIELD = "starterCleanupVersion"
        const val STARTER_CLEANUP_VERSION = 1L
    }
}

private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
    addOnCompleteListener { task ->
        if (!continuation.isActive) return@addOnCompleteListener
        if (task.isSuccessful) continuation.resume(task.result)
        else continuation.resumeWithException(task.exception ?: IllegalStateException("Firebase operation failed."))
    }
}
