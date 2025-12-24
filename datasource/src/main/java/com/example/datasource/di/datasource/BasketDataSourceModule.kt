package com.example.datasource.di.datasource

import com.example.datasource.local.RoomDB.datasource.Basket.BasketLocalDataSource
import com.example.datasource.local.RoomDB.datasource.Basket.BasketLocalDataSourceImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BasketDataSourceModule {
    @Binds
    @Singleton
    abstract fun bindBasketDataSource(
        basketLocalDataSourceImpl: BasketLocalDataSourceImpl
    ): BasketLocalDataSource
}
