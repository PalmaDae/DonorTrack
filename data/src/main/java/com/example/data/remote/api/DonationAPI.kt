package com.example.data.remote.api

import com.example.data.remote.model.DonationEditRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path

interface DonationAPI {

    @Multipart
    @POST("profile/donations")
    suspend fun addDonation(
        @Part("date") date: RequestBody,
        @Part("donationType") donationType: RequestBody,
        @Part certificateFile: MultipartBody.Part?
    ): Response<Unit>

    @PUT("profile/donations/{id}")
    suspend fun updateDonation(
        @Path("id") id: String,
        @Body request: DonationEditRequest
    ): Response<Unit>

    @DELETE("profile/donations/{id}")
    suspend fun deleteDonation(
        @Path("id") id: String
    ): Response<Unit>
}
