package com.nesyou.popli.ui.home.sell

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.mutableStateMapOf
import com.nesyou.popli.domain.catalog.models.ProductCondition
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.home.models.CategoryAttribute
import com.nesyou.popli.domain.sell.models.SellingMethod
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.condition_required
import com.nesyou.popli.resources.field_required
import com.nesyou.popli.resources.invalid_dimensions
import com.nesyou.popli.resources.invalid_integer
import com.nesyou.popli.resources.invalid_price
import com.nesyou.popli.resources.selling_method_required
import com.nesyou.popli.ui.common.validation.ValidationResult
import com.nesyou.popli.ui.home.models.SellInput
import com.nesyou.popli.ui.home.utils.SellValidator
import com.nesyou.popli.ui.home.utils.toListing
import com.nesyou.popli.ui.navigation.SellScreen
import com.slack.circuit.test.FakeNavigator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

class SellValidationControllerTest {
    private val now = Instant.fromEpochMilliseconds(1000)

    @Test
    fun sellingMethodMustBeSelectedBeforeContinuing() {
        val state = SellState(step = 2, eventSink = {})
        assertNull(state.sellingMethod)
        assertFalse(state.validation.validateStep(state = state, now = now))
        assertEquals(Res.string.selling_method_required, state.validation.result(SellInput.SellingMethod)?.errorMsgId)
        SellingMethod.entries.forEach { method ->
            assertTrue(state.validation.validateStep(state = state.copy(sellingMethod = method), now = now))
        }
        assertNull(validDraft().copy(sellingMethod = null).toListing(now))
    }

    @Test
    fun selectingSellingMethodClearsErrorAndAllowsContinue() {
        val form = SellFormState()
        val navigator = FakeNavigator(SellScreen)
        form.step = 2
        fun send(event: SellEvent) = form.onEvent(
            event = event,
            navigator = navigator,
            onPublish = { error("Unexpected publication") },
            onShowCategories = {},
            onShowConditions = {},
        )
        assertNull(form.sellingMethod)
        send(SellEvent.Continue)
        assertEquals(2, form.step)
        assertEquals(Res.string.selling_method_required, form.validation.result(SellInput.SellingMethod)?.errorMsgId)
        send(SellEvent.SellingMethodChanged(SellingMethod.FixedPrice))
        assertNull(form.validation.result(SellInput.SellingMethod))
        send(SellEvent.Continue)
        assertEquals(3, form.step)
        send(SellEvent.Back)
        assertEquals(SellingMethod.FixedPrice, form.sellingMethod)
    }

    @Test
    fun aDraftWithoutAnExplicitConditionCannotBePublished() {
        val initial = SellState(eventSink = {})
        val draft = validDraft().copy(condition = initial.condition)
        assertNull(draft.toListing(now))
        assertFalse(draft.validation.validateStep(state = draft, now = now))
        assertEquals(
            ValidationResult.Invalid(Res.string.condition_required),
            draft.validation.result(SellInput.Condition),
        )
        assertTrue(draft.validation.validateStep(state = draft.copy(condition = ProductCondition.New), now = now))
    }

    @Test
    fun selectingAConditionClearsOnlyItsErrorAndDismissalPreservesIt() {
        val form = SellFormState()
        form.validation.validateStep(state = form.state(eventSink = {}), now = now)
        form.onConditionChanged(null)
        assertEquals(
            ValidationResult.Invalid(Res.string.condition_required),
            form.validation.result(SellInput.Condition),
        )
        form.onConditionChanged(ProductCondition.Good)
        assertNull(form.validation.result(SellInput.Condition))
        assertEquals(ProductCondition.Good, form.condition)
        assertEquals(
            ValidationResult.Invalid(Res.string.field_required),
            form.validation.result(SellInput.Title),
        )
    }

    @Test
    fun editingInputsBeforeContinueDoesNotValidate() {
        val state = SellState(eventSink = {})
        state.textFields.title.setTextAndPlaceCursorAtEnd("Shoes")
        assertNull(state.validation.result(field = SellInput.Title))
        state.textFields.title.setTextAndPlaceCursorAtEnd(" ")
        assertNull(state.validation.result(field = SellInput.Title))
    }

    @Test
    fun editingAnInputClearsOnlyItsResultWithoutValidatingAgain() {
        val state = SellState(eventSink = {})
        val controller = state.validation
        assertFalse(controller.validateStep(state = state, now = now))
        controller.onTextChanged(field = SellInput.Title, text = " ")
        assertNull(controller.result(field = SellInput.Title))
        assertEquals(ValidationResult.Invalid(Res.string.field_required), controller.result(field = SellInput.Description))
        controller.onTextChanged(field = SellInput.Title, text = "")
        assertNull(controller.result(field = SellInput.Title))
        assertFalse(controller.validateStep(state = state, now = now))
        assertEquals(ValidationResult.Invalid(Res.string.field_required), controller.result(field = SellInput.Title))
    }

    @Test
    fun pendingTextNotificationDoesNotClearANewValidationOfTheSameText() {
        val state = SellState(eventSink = {})
        state.textFields.title.setTextAndPlaceCursorAtEnd(" ")
        assertFalse(state.validation.validateStep(state = state, now = now))
        state.validation.onTextChanged(field = SellInput.Title, text = " ")
        assertEquals(ValidationResult.Invalid(Res.string.field_required), state.validation.result(field = SellInput.Title))
    }

    @Test
    fun continueRevealsOnlyTheCurrentStepAndAllowsCorrection() {
        val state = validDraft().copy(textFields = validDraft().textFields.copy(title = TextFieldState()))
        assertFalse(state.validation.validateStep(state = state, now = now))
        assertEquals(Res.string.field_required, state.validation.result(field = SellInput.Title)?.errorMsgId)
        assertNull(state.validation.result(field = SellInput.Weight)?.errorMsgId)
        state.textFields.title.setTextAndPlaceCursorAtEnd("Shoes")
        assertTrue(state.validation.validateStep(state = state, now = now))
    }

    @Test
    fun shippingErrorsAreSuppressedForLocalPickup() {
        val state = validDraft().copy(
            step = 3,
            textFields = validDraft().textFields.copy(weight = TextFieldState(), dimensions = TextFieldState("1 x 2")),
        )
        assertFalse(state.validation.validateStep(state = state, now = now))
        assertEquals(Res.string.field_required, state.validation.result(field = SellInput.Weight)?.errorMsgId)
        assertEquals(Res.string.invalid_dimensions, state.validation.result(field = SellInput.Dimensions)?.errorMsgId)
        val pickup = state.copy(shipping = false)
        assertTrue(pickup.validation.validateStep(state = pickup, now = now))
        assertNull(pickup.validation.result(field = SellInput.Dimensions)?.errorMsgId)
    }

    @Test
    fun fixedPriceDoesNotRequireAuctionInputs() {
        val state = validDraft().copy(
            step = 4,
            sellingMethod = SellingMethod.FixedPrice,
            start = 0,
            end = 0,
            textFields = validDraft().textFields.copy(price = TextFieldState("1.001"), increment = TextFieldState()),
        )
        assertFalse(state.validation.validateStep(state = state, now = now))
        assertEquals(Res.string.invalid_price, state.validation.result(field = SellInput.Price)?.errorMsgId)
        assertNull(state.validation.result(field = SellInput.Increment)?.errorMsgId)
        assertNull(state.validation.result(field = SellInput.Start)?.errorMsgId)
        state.textFields.price.setTextAndPlaceCursorAtEnd("12,50")
        assertTrue(state.validation.validateStep(state = state, now = now))
    }

    @Test
    fun categoryAttributesUseTheirDeclaredRulesAndClearAfterCorrection() {
        val definition = CategoryAttribute("size", "Size", "integer", emptyList(), true)
        val state = validDraft().copy(
            selectedCategory = Category(9, "Shoes", "shoes", "", "", listOf(definition)),
            textFields = validDraft().textFields.copy(attributes = mutableStateMapOf("size" to TextFieldState("1.5"))),
        )
        assertFalse(state.validation.validateStep(state = state, now = now))
        assertEquals(Res.string.invalid_integer, state.validation.result(field = SellInput.Attribute("size"))?.errorMsgId)
        state.textFields.attributes.getValue("size").setTextAndPlaceCursorAtEnd("42")
        assertTrue(state.validation.validateStep(state = state, now = now))
        assertNull(state.validation.result(field = SellInput.Attribute("size"))?.errorMsgId)
    }

    @Test
    fun reviewValidatesEveryStepAndRejectsInvalidDates() {
        val state = validDraft().copy(step = 5, start = 1000, end = 1000)
        assertFalse(state.validation.validateStep(state = state, now = now))
        assertFalse(SellValidator.validate(state = state, now = now).start.isValid)
        assertFalse(SellValidator.validate(state = state, now = now).end.isValid)
        assertNull(state.toListing(now))
        val corrected = state.copy(start = 2000, end = 3000)
        assertTrue(corrected.validation.validateStep(state = corrected, now = now))
    }
}
