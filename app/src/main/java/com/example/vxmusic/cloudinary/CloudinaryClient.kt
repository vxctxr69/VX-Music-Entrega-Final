package com.example.vxmusic.cloudinary

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object CloudinaryClient {

    val api: CloudinaryApi = Retrofit.Builder()
        .baseUrl("https://api.cloudinary.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(CloudinaryApi::class.java)
}