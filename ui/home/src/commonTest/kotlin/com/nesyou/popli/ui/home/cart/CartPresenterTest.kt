package com.nesyou.popli.ui.home.cart

import com.nesyou.popli.ui.navigation.CartScreen
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.test
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CartPresenterTest {
    @Test
    fun quantitiesUpdateTheTotalAndCannotGoBelowOne() = runTest {
        CartPresenter(FakeNavigator(CartScreen)).test {
            val initial = awaitItem()
            assertEquals(10760, initial.total)
            assertEquals(3, initial.itemCount)
            val id = initial.items.first().id
            initial.eventSink(CartEvent.Increase(id))
            val increased = awaitItem()
            assertEquals(11540, increased.total)
            assertEquals(4, increased.itemCount)
            increased.eventSink(CartEvent.Decrease(id))
            val decreased = awaitItem()
            assertEquals(10760, decreased.total)
            decreased.eventSink(CartEvent.Decrease(id))
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun favoritesAndRemovingEveryItemKeepTheCartConsistent() = runTest {
        CartPresenter(FakeNavigator(CartScreen)).test {
            val initial = awaitItem()
            val id = initial.items.first().id
            initial.eventSink(CartEvent.Favorite(id))
            val saved = awaitItem()
            assertTrue(saved.items.first().isFavorite)
            saved.eventSink(CartEvent.Favorite(id))
            assertFalse(awaitItem().items.first().isFavorite)
            initial.items.forEach { item ->
                initial.eventSink(CartEvent.Remove(item.id))
                val updated = awaitItem()
                assertFalse(updated.items.any { it.id == item.id })
                if (updated.items.isEmpty()) {
                    assertEquals(0, updated.total)
                    assertEquals(0, updated.itemCount)
                }
            }
            cancelAndIgnoreRemainingEvents()
        }
    }
}
