package com.sabrina.habittrackerproduction.di

import android.content.Context
import androidx.room.Room
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth
import com.sabrina.habittrackerproduction.data.FirebaseAuthenticationRepository
import com.sabrina.habittrackerproduction.data.FirestoreRoomHabitRepository
import com.sabrina.habittrackerproduction.data.LegacySharedPreferencesHabitStore
import com.sabrina.habittrackerproduction.data.SharedPreferencesAppSettingsRepository
import com.sabrina.habittrackerproduction.data.local.HabitDatabase
import com.sabrina.habittrackerproduction.domain.repository.AppSettingsRepository
import com.sabrina.habittrackerproduction.domain.repository.AuthenticationRepository
import com.sabrina.habittrackerproduction.domain.repository.HabitRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object HabitTrackerModule {
    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideAuthenticationRepository(firebaseAuth: FirebaseAuth): AuthenticationRepository =
        FirebaseAuthenticationRepository(firebaseAuth)

    @Provides
    @Singleton
    fun provideHabitRepository(
        database: HabitDatabase,
        firestore: FirebaseFirestore,
        @ApplicationContext context: Context
    ): HabitRepository =
        FirestoreRoomHabitRepository(
            database = database,
            firestore = firestore,
            legacyStore = LegacySharedPreferencesHabitStore(context)
        )

    @Provides
    @Singleton
    fun provideHabitDatabase(@ApplicationContext context: Context): HabitDatabase =
        Room.databaseBuilder(context, HabitDatabase::class.java, "habit-tracker.db").build()

    @Provides
    @Singleton
    fun provideAppSettingsRepository(repository: SharedPreferencesAppSettingsRepository): AppSettingsRepository = repository
}
