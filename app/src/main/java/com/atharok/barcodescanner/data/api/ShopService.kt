/*
 * Copyright (C) 2025 jqssun
 */

package com.atharok.barcodescanner.data.api

import com.atharok.barcodescanner.data.model.shopResponse.ShopRequest
import com.atharok.barcodescanner.data.model.shopResponse.ShopResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface ShopService {

    @POST("gtin")
    suspend fun getShopData(@Body request: ShopRequest): ShopResponse
}