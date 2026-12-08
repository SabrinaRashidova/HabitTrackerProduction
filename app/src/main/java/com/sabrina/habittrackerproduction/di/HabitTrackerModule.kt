package com.sabrina.habittrackerproduction.di

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.sabrina.habittrackerproduction.data.FirebaseAuthenticationRepository
import com.sabrina.habittrackerproduction.data.SharedPreferencesHabitRepository
import com.sabrina.habittrackerproduction.data.SharedPreferencesAppSettingsRepository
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
    fun provideAuthenticationRepository(firebaseAuth: FirebaseAuth): AuthenticationRepository =
        FirebaseAuthenticationRepository(firebaseAuth)

    @Provides
    @Singleton
    fun provideHabitRepository(@ApplicationContext context: Context): HabitRepository =
        SharedPreferencesHabitRepository(context)

    @Provides
    @Singleton
    fun provideAppSettingsRepository(repository: SharedPreferencesAppSettingsRepository): AppSettingsRepository = repository
}
