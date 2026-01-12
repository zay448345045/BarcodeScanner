/*
 * Copyright (C) 2025 jqssun
 */

package com.atharok.barcodescanner.data.model.shopResponse

import com.google.gson.annotations.SerializedName

data class ShopRequest(
    @SerializedName("gtin") val gtin: String,
    @SerializedName("raw") val raw: Boolean = false
)