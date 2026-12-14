package com.apphud.sdk.internal.data.dto

import com.google.gson.annotations.SerializedName

internal data class ApphudProductDto(
    val id: String,
    val name: String,
    @SerializedName("product_id")
    val productId: String,
    val store: String,
    @SerializedName("base_plan_id")
    val basePlanId: String?,
    @SerializedName("item_id")
    val itemId: String,
    val properties: Map<String, Any>? = null,
    @SerializedName("product_type")
    val productType: String? = null,
) {
    companion object {
        fun consumable(productType: String?): Boolean? =
            when (productType) {
                "consumable" -> true
                "inapp", "subscription" -> false
                else -> null
            }
    }
}
