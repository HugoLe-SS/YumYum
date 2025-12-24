package com.example.datasource.di.dao

import com.example.datasource.dao.BasketDao
import com.example.datasource.local.RoomDB.AppDB
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
class BasketDaoModule {
    @Provides
    fun provideBasketDao(db: AppDB): BasketDao = db.getBasketDao()
}
