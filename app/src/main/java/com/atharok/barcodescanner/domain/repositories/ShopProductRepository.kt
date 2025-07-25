/*
 * Copyright (C) 2025 jqssun
 */

package com.atharok.barcodescanner.domain.repositories

import com.atharok.barcodescanner.data.model.shopResponse.ShopResponse
import com.atharok.barcodescanner.domain.resources.Resource

interface ShopProductRepository {
    suspend fun fetchShopData(gtin: String): Resource<ShopResponse>
}