package ru.jcdesign.habitimer

import android.content.Context
import ru.jcdesign.habits.database.HabitsDatabase
import ru.jcdesign.security.EncryptedStorage
import ru.jcdesign.security.PinStorage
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

    @Provides
    @Singleton
    fun providePinStorage(storage: EncryptedStorage): PinStorage = storage

}

