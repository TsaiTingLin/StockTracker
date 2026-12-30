package com.tsaiting.stocktracker.data.remote.dto

import com.google.gson.annotations.SerializedName

data class MonthlyAverageDto(
    @SerializedName("Date") val date: String? = null,
    @SerializedName("Code") val code: String? = null,
    @SerializedName("Name") val name: String? = null,
    @SerializedName("ClosingPrice") val closingPrice: String? = null,
    @SerializedName("MonthlyAveragePrice") val monthlyAveragePrice: String? = null,
)
