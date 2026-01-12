/*
 * Copyright (C) 2025 jqssun
 */

package com.atharok.barcodescanner.data.repositories

import com.atharok.barcodescanner.common.exceptions.NoInternetConnectionException
import com.atharok.barcodescanner.data.api.ShopService
import com.atharok.barcodescanner.data.model.shopResponse.ShopRequest
import com.atharok.barcodescanner.data.model.shopResponse.ShopResponse
import com.atharok.barcodescanner.domain.repositories.ShopProductRepository
import com.atharok.barcodescanner.domain.resources.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ShopProductRepositoryImpl(private val shopService: ShopService): ShopProductRepository {

    override suspend fun fetchShopData(gtin: String): Resource<ShopResponse> = 
        withContext(Dispatchers.IO) {
            try {
                val request = ShopRequest(gtin = gtin, raw = false)
                val response = shopService.getShopData(request)
                Resource.Success(response)
            } catch (exception: Exception) {
                Resource.Failure(
                    throwable = exception,
                    data = emptyMap()
                )
            }
        }
}