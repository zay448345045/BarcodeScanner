/*
 * Copyright (C) 2025 jqssun
 */

package com.atharok.barcodescanner.data.model.shopResponse

import com.google.gson.annotations.SerializedName

typealias ShopResponse = Map<String, Product>

data class Product(
    @SerializedName("store") val store: String? = "",
    @SerializedName("gtin") val gtin: String? = "",
    @SerializedName("time") val time: Double? = -1.0,
    @SerializedName("raw") val raw: Any? = null,
    @SerializedName("id") val id: String? = "",
    @SerializedName("name") val name: String? = "",
    @SerializedName("brand") val brand: String? = "",
    @SerializedName("categories") val categories: List<String>? = emptyList(),
    @SerializedName("quantity") val quantity: Double? = -1.0,
    @SerializedName("currency") val currency: String? = "GBP",
    @SerializedName("price") val price: Double? = -1.0,
    @SerializedName("unit_price") val unitPrice: Double? = -1.0,
    @SerializedName("unit_of_measure") val unitOfMeasure: String? = "",
    @SerializedName("discounts") val discounts: List<Any>? = emptyList(),
    @SerializedName("promotions") val promotions: List<Promotion>? = emptyList(),
    @SerializedName("images") val images: List<String>? = emptyList(),
    @SerializedName("rating") val rating: Double? = -1.0,
    @SerializedName("rating_count") val ratingCount: Double? = -1.0,
    @SerializedName("url") val url: String? = ""
)

data class Promotion(
    @SerializedName("id") val id: String? = "",
    @SerializedName("name") val name: String? = "",
    @SerializedName("base") val base: String? = "",
    @SerializedName("loyalty") val loyalty: String? = "",
    @SerializedName("url") val url: String? = "",
    @SerializedName("start") val start: Double? = -1.0,
    @SerializedName("end") val end: Double? = -1.0,
    @SerializedName("old_price") val oldPrice: Double? = -1.0,
    @SerializedName("new_price") val newPrice: Double? = -1.0
)