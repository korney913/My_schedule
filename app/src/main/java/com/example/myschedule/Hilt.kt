package com.example.myschedule

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import android.app.Application
import com.example.myschedule.data.repository.AuthRepositoryImpl
import com.example.myschedule.data.repository.ScheduleRepositoryImpl
import com.example.myschedule.data.repository.TemplateRepositoryImpl
import com.example.myschedule.data.local.AppDatabase
import com.example.myschedule.data.local.dao.EventDao
import com.example.myschedule.data.local.dao.TemplateDao
import com.example.myschedule.domain.AuthRepository
import com.example.myschedule.domain.ScheduleRepository
import com.example.myschedule.domain.TemplateRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import dagger.Binds
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MyScheduleApp : Application()


@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "schedule_database"
        )
        //.fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    @Singleton
    fun provideScheduleEventDao(database: AppDatabase): EventDao {
        return database.eventDao()
    }

    @Provides
    @Singleton
    fun provideTemplateDao(database: AppDatabase): TemplateDao {
        return database.templateDao()
    }
}

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = Firebase.auth

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = Firebase.firestore
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindScheduleRepository(
        impl: ScheduleRepositoryImpl
    ): ScheduleRepository

    @Binds
    @Singleton
    abstract fun bindTemplateRepository(
        impl: TemplateRepositoryImpl
    ): TemplateRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): AuthRepository
}
