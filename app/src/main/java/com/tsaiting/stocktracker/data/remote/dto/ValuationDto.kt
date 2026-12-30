package com.tsaiting.stocktracker.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ValuationDto(
    @SerializedName("Date") val date: String? = null,
    @SerializedName("Code") val code: String? = null,
    @SerializedName("Name") val name: String? = null,
    @SerializedName("PEratio") val peRatio: String? = null,
    @SerializedName("DividendYield") val dividendYield: String? = null,
    @SerializedName("PBratio") val pbRatio: String? = null,
)
