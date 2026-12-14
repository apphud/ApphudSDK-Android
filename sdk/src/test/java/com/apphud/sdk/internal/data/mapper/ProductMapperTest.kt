package com.apphud.sdk.internal.data.mapper

import com.apphud.sdk.domain.ApphudGroup
import com.apphud.sdk.internal.data.dto.ApphudGroupDto
import com.apphud.sdk.internal.data.dto.ApphudPaywallDto
import com.apphud.sdk.internal.data.dto.ApphudProductDto
import com.apphud.sdk.mappers.PaywallsMapperLegacy
import com.apphud.sdk.parser.GsonParser
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProductMapperTest {

    private val gson = Gson()

    @Test
    fun `GIVEN product_type in the products response EXPECT dto productType parsed`() {
        val json = """{"id":"b1","name":"Gems","product_id":"gems_100","store":"play_store","base_plan_id":null,"item_id":"i1","product_type":"consumable"}"""

        val dto = gson.fromJson(json, ApphudProductDto::class.java)

        assertEquals("consumable", dto.productType)
    }

    @Test
    fun `GIVEN products response without product_type EXPECT dto productType null`() {
        val json = """{"id":"b1","name":"Gems","product_id":"gems_100","store":"play_store","base_plan_id":null,"item_id":"i1"}"""

        val dto = gson.fromJson(json, ApphudProductDto::class.java)

        assertNull(dto.productType)
    }

    @Test
    fun `GIVEN each product_type EXPECT isConsumable on the group product`() {
        assertEquals(true, groupProductConsumable("consumable"))
        assertEquals(false, groupProductConsumable("inapp"))
        assertEquals(false, groupProductConsumable("subscription"))
        assertNull(groupProductConsumable(null))
        assertNull(groupProductConsumable("something_new"))
    }

    @Test
    fun `GIVEN group products EXPECT isConsumable by product id`() {
        val group = ProductMapper().map(
            listOf(
                ApphudGroupDto(
                    "g1",
                    "Gems",
                    null,
                    listOf(productDto("consumable"), productDto("inapp").copy(productId = "unlock"), productDto(null).copy(productId = "plain")),
                ),
            ),
        ).single()

        assertEquals(true, group.isConsumable("gems_100"))
        assertEquals(false, group.isConsumable("unlock"))
        assertNull(group.isConsumable("plain"))
        assertNull(group.isConsumable("missing"))
    }

    @Test
    fun `GIVEN consumable product_type EXPECT isConsumable on both paywall mappers`() {
        val paywall = paywallDto(productDto("consumable"))

        assertEquals(true, PaywallsMapper(gson).map(paywall).products?.single()?.isConsumable)
        assertEquals(true, PaywallsMapperLegacy(GsonParser(gson)).map(paywall).products?.single()?.isConsumable)
    }

    @Test
    fun `GIVEN group product with isConsumable EXPECT it survives the cache round-trip`() {
        val group = ProductMapper().map(listOf(ApphudGroupDto("g1", "Gems", null, listOf(productDto("consumable"))))).single()

        val restored = gson.fromJson(gson.toJson(group), ApphudGroup::class.java)

        assertEquals(true, restored.products?.single()?.isConsumable)
    }

    @Test
    fun `GIVEN cached group product without isConsumable EXPECT null`() {
        val group = ProductMapper().map(listOf(ApphudGroupDto("g1", "Gems", null, listOf(productDto(null))))).single()
        val cached = gson.toJson(group).replace(",\"isConsumable\":null", "")

        val restored = gson.fromJson(cached, ApphudGroup::class.java)

        assertNull(restored.products?.single()?.isConsumable)
    }

    private fun groupProductConsumable(productType: String?): Boolean? =
        ProductMapper()
            .map(listOf(ApphudGroupDto("g1", "Gems", null, listOf(productDto(productType)))))
            .single()
            .products
            ?.single()
            ?.isConsumable

    private fun productDto(productType: String?) =
        ApphudProductDto(
            id = "b1",
            name = "Gems",
            productId = "gems_100",
            store = "play_store",
            basePlanId = null,
            itemId = "i1",
            productType = productType,
        )

    private fun paywallDto(product: ApphudProductDto) =
        ApphudPaywallDto(
            id = "paywall-id",
            name = "Paywall name",
            identifier = "main",
            default = false,
            json = "{}",
            items = listOf(product),
            experimentName = null,
            variationName = null,
            variationIdentifier = null,
            fromPaywall = null,
            screen = null,
        )
}
