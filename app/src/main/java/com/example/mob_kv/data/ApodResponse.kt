package com.example.mob_kv.data

import com.google.gson.annotations.SerializedName

data class ApodResponse(
    val url: String,
    @SerializedName("media_type")
    val mediaType: String
)