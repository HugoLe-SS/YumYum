package com.example.yumyum.di

import com.example.yumyum.data.repository.RestaurantRepositoryImpl
import com.example.yumyum.domain.repository.IRestaurantRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

//    @Binds
//    @Singleton
//    abstract fun bindRestaurantRepository(
//        impl: RestaurantRepositoryImpl
//    ): IRestaurantRepository

}