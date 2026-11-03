package com.nesyou.popli.data.home

import com.nesyou.popli.data.home.mappers.toDomain
import com.nesyou.popli.data.home.responses.CategoryResponse
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CategoryMappingTest {
    @Test
    fun decodesAndOrdersRequiredAttributeDefinitions() {
        val response = Json.decodeFromString<CategoryResponse>("""
            {"id":9,"name":"Shoes","slug":"shoes","icon":"shoe","icon_url":"",
            "attributes":[
                {"key":"size","label":"Size","type":"select","options":["40","41"],"is_required":true,"sort_order":2},
                {"key":"brand","label":"Brand","type":"text","options":[],"is_required":false,"sort_order":1}
            ]}
        """.trimIndent())
        val category = response.toDomain()
        assertEquals(listOf("brand", "size"), category.attributes.map { it.key })
        assertTrue(category.attributes.last().isRequired)
        assertEquals(listOf("40", "41"), category.attributes.last().options)
    }

    @Test
    fun categoriesWithoutAttributeDefinitionsRemainCompatible() {
        val response = Json.decodeFromString<CategoryResponse>("""{"id":9,"name":"Shoes","slug":"shoes","icon":"shoe","icon_url":""}""")
        assertTrue(response.toDomain().attributes.isEmpty())
    }
}
