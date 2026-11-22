package com.nesyou.popli.data.home

import com.nesyou.popli.data.home.sources.CategoryDataSource
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.Url
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CategoryDataSourceTest {
    @Test
    fun requestsAndDecodesNestCategoryPages() = runTest {
        client { url ->
            assertEquals(setOf("page", "perPage"), url.parameters.names())
            assertEquals("2", url.parameters["page"])
            assertEquals("1", url.parameters["perPage"])
            """
                {
                    "success": true,
                    "data": [
                        {
                            "id": "01ARZ3NDEKTSV4RRFFQ69G5FAV",
                            "name": "Watches",
                            "slug": "watches",
                            "icon_url": "https://example.test/icons/lucide/watch.svg"
                        }
                    ],
                    "meta": {"page": 2, "perPage": 1, "total": 3}
                }
            """.trimIndent()
        }.use { httpClient ->
            val response = CategoryDataSource(httpClient).getPage(page = 2, perPage = 1)
            val category = response.data.single()
            assertEquals("01ARZ3NDEKTSV4RRFFQ69G5FAV", category.id)
            assertEquals("Watches", category.name)
            assertEquals("watches", category.slug)
            assertEquals("https://example.test/icons/lucide/watch.svg", category.iconUrl)
            assertEquals(2, response.currentPage)
            assertEquals(3, response.lastPage)
            assertEquals(1, response.perPage)
            assertEquals(3L, response.total)
            assertTrue(response.hasNextPage)
        }
    }

    @Test
    fun collectsEveryPageAndStopsAtTheLastPage() = runTest {
        val requestedPages = mutableListOf<Int>()
        client { url ->
            val page = checkNotNull(url.parameters["page"]).toInt()
            requestedPages += page
            check(page in 1..2)
            assertEquals("8", url.parameters["perPage"])
            val items = (if (page == 1) 1..8 else 9..9).joinToString(",") { index ->
                """{"id":"01ARZ3NDEKTSV4RRFFQ69G5FA$index","name":"Category $index","slug":"category-$index","icon_url":"https://example.test/icon.svg"}"""
            }
            """{"success":true,"data":[$items],"meta":{"page":$page,"perPage":8,"total":9}}"""
        }.use { httpClient ->
            val categories = CategoryDataSource(httpClient).getAll()
            assertEquals((1..9).map { "category-$it" }, categories.map { it.slug })
            assertEquals(listOf(1, 2), requestedPages)
        }
    }

    @Test
    fun emptyCatalogHasNoNextPage() = runTest {
        client {
            """{"success":true,"data":[],"meta":{"page":1,"perPage":8,"total":0}}"""
        }.use { httpClient ->
            val result = CategoryDataSource(httpClient).getPage(page = 1)
            assertTrue(result.data.isEmpty())
            assertFalse(result.hasNextPage)
        }
    }

    private fun client(body: (Url) -> String): HttpClient = HttpClient(MockEngine { request ->
        assertEquals(HttpMethod.Get, request.method)
        assertEquals("/api/v1/categories", request.url.encodedPath)
        respond(
            content = body(request.url),
            headers = headersOf(HttpHeaders.ContentType, "application/json"),
        )
    }) {
        defaultRequest { url("https://example.test/api/v1/") }
        install(ContentNegotiation) { json() }
    }
}
