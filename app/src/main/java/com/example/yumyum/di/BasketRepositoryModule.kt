package com.example.yumyum.di

import com.example.yumyum.data.repository.BasketRepositoryImpl
import com.example.yumyum.domain.repository.IBasketRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BasketRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindBasketRepository(
        impl: BasketRepositoryImpl
    ): IBasketRepository
}
