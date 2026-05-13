package com.jcdesign.habitimer

import android.content.Context
import com.jcdesign.habits.database.HabitsDatabase
import com.jcdesign.security.EncryptedStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideHabitsDatabase(@ApplicationContext context: Context): HabitsDatabase {
        return HabitsDatabase(context)
    }

    @Provides
    @Singleton
    fun provideEncryptedStorage(@ApplicationContext context: Context): EncryptedStorage {
        return EncryptedStorage(context)
    }

}


