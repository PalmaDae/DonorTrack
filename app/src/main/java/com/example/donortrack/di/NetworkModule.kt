package com.example.donortrack.di

import com.example.data.remote.RetrofitHelper
import com.example.data.remote.api.DonorAPI
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
class NetworkModule {

    @Provides
    @Singleton
    fun provideDonorApi(): DonorAPI = RetrofitHelper.donorAPI
}
