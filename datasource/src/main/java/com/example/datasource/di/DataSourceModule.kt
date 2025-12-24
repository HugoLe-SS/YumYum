package com.example.datasource.di

import android.content.Context
import androidx.room.Room
import com.example.datasource.local.RoomDB.AppDB
import com.example.datasource.local.RoomDB.datasource.Restaurant.RestaurantLocalDataSource
import com.example.datasource.local.RoomDB.datasource.Restaurant.RestaurantLocalDataSourceImpl
import com.example.datasource.local.TransactionProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class DataSourceModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDB {
        return Room.databaseBuilder(
            context,
            AppDB::class.java,
            "app_database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideTransactionProvider(db: AppDB): TransactionProvider {
        return TransactionProvider(db)
    }


}