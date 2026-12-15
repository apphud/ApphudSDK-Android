package com.apphud.sdk.domain

import com.apphud.sdk.ApphudInternal
import com.apphud.sdk.GroupId

data class ApphudGroup(
    internal val id: GroupId,
    /**
     * Name of permission group configured in Apphud dashboard.
     */
    val name: String,

    /**
     * for internal use only, use productIds()
     */
    internal val products: List<ApphudProduct>?
) {

    /**
     * Product IDs that belong to this permission group.
     */
    fun productIds(): List<String> {
        return products?.map { it.productId } ?: listOf()
    }

    /**
     * The type of the product with this ID, as set for it in Apphud (`product_type`).
     * `null` when the product is not in this group or the server does not tell its type.
     */
    fun productType(productId: String): ApphudCatalogProductType? {
        return products?.firstOrNull { it.productId == productId && it.productType != null }?.productType
    }

    /**
     * Returns `true` if this permission group has active subscription.
     * Keep in mind, that this method doesn't take into account non-renewing purchases.
     */
    fun hasAccess(): Boolean {
        ApphudInternal.userRepository.getCurrentUser()?.subscriptions?.forEach {
            if (it.isActive() && it.groupId == id) {
                return true
            }
        }
        return false
    }
}
