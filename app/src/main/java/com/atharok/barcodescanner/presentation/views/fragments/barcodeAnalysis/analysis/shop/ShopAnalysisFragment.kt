/*
 * Copyright (C) 2025 jqssun
 */
 
package com.atharok.barcodescanner.presentation.views.fragments.barcodeAnalysis.analysis.shop

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import com.atharok.barcodescanner.common.extensions.setImageFromWeb
import com.atharok.barcodescanner.common.utils.BARCODE_ANALYSIS_KEY
import com.atharok.barcodescanner.data.model.shopResponse.Product
import com.atharok.barcodescanner.data.model.shopResponse.Promotion
import com.atharok.barcodescanner.data.model.shopResponse.ShopResponse
import com.atharok.barcodescanner.databinding.FragmentShopAnalysisBinding
import com.atharok.barcodescanner.databinding.ItemShopProductBinding
import com.atharok.barcodescanner.domain.entity.analysis.BarcodeAnalysis
import com.atharok.barcodescanner.domain.repositories.ShopProductRepository
import com.atharok.barcodescanner.domain.resources.Resource
import com.atharok.barcodescanner.presentation.views.fragments.BaseFragment
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get
import org.koin.android.ext.android.inject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ShopAnalysisFragment : BaseFragment() {

    private var _binding: FragmentShopAnalysisBinding? = null
    private val viewBinding get() = _binding!!

    private val shopRepository: ShopProductRepository by inject()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentShopAnalysisBinding.inflate(inflater, container, false)
        return viewBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        arguments?.getSerializable(BARCODE_ANALYSIS_KEY)?.let { analysis ->
            val barcodeAnalysis = analysis as BarcodeAnalysis
            loadShopData(barcodeAnalysis.barcode.contents)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun loadShopData(gtin: String) {
        showLoading()
        
        lifecycleScope.launch {
            when (val result = shopRepository.fetchShopData(gtin)) {
                is Resource.Success -> {
                    hideLoading()
                    displayShopData(result.data)
                }
                is Resource.Failure -> {
                    hideLoading()
                    hideShopSection()
                }
                is Resource.Progress -> {
                    showLoading()
                }
            }
        }
    }

    private fun showLoading() {
        viewBinding.shopProgressBar.visibility = View.VISIBLE
        viewBinding.shopProductsContainer.visibility = View.GONE
    }

    private fun hideLoading() {
        viewBinding.shopProgressBar.visibility = View.GONE
    }

    private fun hideShopSection() {
        viewBinding.root.visibility = View.GONE
    }

    private fun displayShopData(shopResponse: ShopResponse) {
        if (shopResponse.isEmpty()) {
            hideShopSection()
            return
        }

        viewBinding.shopProductsContainer.visibility = View.VISIBLE
        viewBinding.shopProductsContainer.removeAllViews()

        shopResponse.forEach { (store, product) ->
            val productBinding = ItemShopProductBinding.inflate(layoutInflater)
            setupProductView(productBinding, product)
            viewBinding.shopProductsContainer.addView(productBinding.root)
        }
    }

    private fun setupProductView(binding: ItemShopProductBinding, product: Product) {
        // Store name (always uppercase)
        binding.shopStoreName.text = (product.store?.takeIf { it.isNotEmpty() } ?: "Unknown Store").uppercase()

        // Product name
        binding.shopProductName.text = product.name?.takeIf { it.isNotEmpty() } ?: "Product Name Unavailable"

        // Brand
        val brandText = product.brand?.takeIf { it.isNotEmpty() }?.let { "by $it" } ?: "Brand Unavailable"
        binding.shopProductBrand.text = brandText
        binding.shopProductBrand.visibility = if (product.brand.isNullOrEmpty()) View.GONE else View.VISIBLE

        // Categories
        val categoriesText = product.categories?.takeIf { it.isNotEmpty() }?.joinToString(", ") ?: "No categories"
        binding.shopProductCategories.text = categoriesText

        // Price
        val price = product.price?.takeIf { it > 0 } ?: 0.0
        val currency = product.currency ?: "GBP"
        binding.shopProductPrice.text = formatPrice(price, currency)
        
        // Discounts (displayed in header next to price)
        val discounts = product.discounts?.takeIf { it.isNotEmpty() }
        if (discounts != null) {
            binding.shopDiscountsHeader.visibility = View.VISIBLE
            val discountPrices = discounts.mapNotNull { discount ->
                when (discount) {
                    is Number -> formatPrice(discount.toDouble(), currency)
                    else -> null
                }
            }
            
            if (discountPrices.isNotEmpty()) {
                binding.shopDiscountsHeader.text = "Discounts: ${discountPrices.joinToString(", ")}"
            } else {
                binding.shopDiscountsHeader.text = "Discounts: ${discounts.size} available"
            }
        } else {
            binding.shopDiscountsHeader.visibility = View.GONE
        }

        // Unit price
        val unitPrice = product.unitPrice?.takeIf { it > 0 }
        val unitOfMeasure = product.unitOfMeasure?.takeIf { it.isNotEmpty() }
        if (unitPrice != null && unitOfMeasure != null) {
            binding.shopUnitPrice.text = "${formatPrice(unitPrice, currency)}/$unitOfMeasure"
        } else {
            binding.shopUnitPrice.visibility = View.GONE
        }

        // Stock quantity
        val quantity = product.quantity?.takeIf { it > 0 }
        if (quantity != null) {
            binding.shopProductQuantity.text = "Stock: ${quantity.toInt()}"
        } else {
            binding.shopProductQuantity.visibility = View.GONE
        }

        // Rating (convert from 0-1 float to percentage)
        val rating = product.rating?.takeIf { it > 0 }
        val ratingCount = product.ratingCount?.takeIf { it > 0 }
        if (rating != null) {
            binding.shopRatingContainer.visibility = View.VISIBLE
            val ratingPercentage = (rating * 100).toInt()
            binding.shopProductRating.text = "${ratingPercentage}%"
            if (ratingCount != null) {
                binding.shopRatingCount.text = " (${ratingCount.toInt()} reviews)"
            } else {
                binding.shopRatingCount.visibility = View.GONE
            }
        } else {
            binding.shopRatingContainer.visibility = View.GONE
        }

        // Product ID (now positioned after brand)
        val productId = product.id?.takeIf { it.isNotEmpty() } ?: "N/A"
        binding.shopProductId.text = "ID: $productId"

        // Promotions
        val promotions = product.promotions?.takeIf { it.isNotEmpty() }
        if (promotions != null) {
            binding.shopPromotionsContainer.visibility = View.VISIBLE
            setupPromotions(binding, promotions, currency)
        } else {
            binding.shopPromotionsContainer.visibility = View.GONE
        }


        // Images
        val images = product.images?.takeIf { it.isNotEmpty() }
        if (images != null) {
            binding.shopImagesScroll.visibility = View.VISIBLE
            setupImages(binding, images)
        } else {
            binding.shopImagesScroll.visibility = View.GONE
        }

        // Product URL
        val url = product.url?.takeIf { it.isNotEmpty() }
        if (url != null) {
            binding.shopProductUrl.visibility = View.VISIBLE
            binding.shopProductUrl.text = "View Product"
            binding.shopProductUrl.setOnClickListener {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                context?.startActivity(intent)
            }
        } else {
            binding.shopProductUrl.visibility = View.GONE
        }

        // Last updated time
        val time = product.time?.takeIf { it > 0 }
        if (time != null) {
            binding.shopLastUpdated.visibility = View.VISIBLE
            val date = Date((time * 1000).toLong())
            val formatter = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
            binding.shopLastUpdated.text = "Last updated: ${formatter.format(date)}"
        } else {
            binding.shopLastUpdated.visibility = View.GONE
        }
    }

    private fun setupPromotions(binding: ItemShopProductBinding, promotions: List<Promotion>, currency: String) {
        binding.shopPromotionsList.removeAllViews()
        
        promotions.forEach { promotion ->
            val promotionView = TextView(context).apply {
                textSize = 11f
                setTextColor(context?.getColor(android.R.color.holo_orange_dark) ?: 0)
                
                val text = buildString {
                    promotion.name?.takeIf { it.isNotEmpty() }?.let { append("• $it") }
                    
                    if (promotion.oldPrice != null && promotion.newPrice != null && 
                        promotion.oldPrice!! > 0 && promotion.newPrice!! > 0) {
                        if (isNotEmpty()) append("\n")
                        append("• Was: ${formatPrice(promotion.oldPrice!!, currency)} → Now: ${formatPrice(promotion.newPrice!!, currency)}")
                    }
                    
                    if (promotion.start != null && promotion.end != null && 
                        promotion.start!! > 0 && promotion.end!! > 0) {
                        if (isNotEmpty()) append("\n")
                        val startDate = Date((promotion.start!! * 1000).toLong())
                        val endDate = Date((promotion.end!! * 1000).toLong())
                        val dateFormatter = SimpleDateFormat("MMM dd", Locale.getDefault())
                        append("• Valid: ${dateFormatter.format(startDate)} - ${dateFormatter.format(endDate)}")
                    }
                    
                    promotion.loyalty?.takeIf { it.isNotEmpty() }?.let {
                        if (isNotEmpty()) append("\n")
                        append("• Loyalty: $it")
                    }
                }
                
                this.text = text.ifEmpty { "• ${promotion.name ?: "Promotion available"}" }
                setPadding(0, 4, 0, 4)
            }
            
            binding.shopPromotionsList.addView(promotionView)
        }
    }
    
    private fun setupImages(binding: ItemShopProductBinding, images: List<String>) {
        binding.shopImagesContainer.removeAllViews()
        
        images.take(5).forEach { imageUrl ->
            val imageView = ImageView(context).apply {
                layoutParams = ViewGroup.LayoutParams(200, 200)
                scaleType = ImageView.ScaleType.CENTER_CROP
                setPadding(8, 0, 8, 0)
                
                // Use the existing extension to load images
                setImageFromWeb(imageUrl)
                
                setOnClickListener {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(imageUrl))
                    context?.startActivity(intent)
                }
            }
            
            binding.shopImagesContainer.addView(imageView)
        }
        
        if (images.size > 5) {
            val moreText = TextView(context).apply {
                text = "+${images.size - 5} more"
                textSize = 10f
                setTextColor(context?.getColor(android.R.color.darker_gray) ?: 0)
                setPadding(16, 0, 16, 0)
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
            binding.shopImagesContainer.addView(moreText)
        }
    }

    private fun formatPrice(price: Double, currency: String): String {
        return when (currency.uppercase()) {
            "GBP" -> "£%.2f".format(price)
            "USD" -> "$%.2f".format(price)
            "EUR" -> "€%.2f".format(price)
            else -> "%.2f %s".format(price, currency)
        }
    }

    companion object {
        fun newInstance(barcodeAnalysis: BarcodeAnalysis) = ShopAnalysisFragment().apply {
            arguments = get<Bundle>().apply {
                putSerializable(BARCODE_ANALYSIS_KEY, barcodeAnalysis)
            }
        }
    }
}