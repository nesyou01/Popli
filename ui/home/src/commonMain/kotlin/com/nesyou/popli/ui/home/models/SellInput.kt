package com.nesyou.popli.ui.home.models

import androidx.compose.runtime.Immutable

@Immutable
sealed interface SellInput {
    val step: Int

    data object Title : SellInput { override val step: Int = 1 }
    data object Description : SellInput { override val step: Int = 1 }
    data object Condition : SellInput { override val step: Int = 1 }
    data object Category : SellInput { override val step: Int = 1 }
    data object Photos : SellInput { override val step: Int = 1 }
    data object SellingMethod : SellInput { override val step: Int = 2 }
    data object Price : SellInput { override val step: Int = 4 }
    data object Increment : SellInput { override val step: Int = 4 }
    data object Start : SellInput { override val step: Int = 4 }
    data object End : SellInput { override val step: Int = 4 }
    data object Weight : SellInput { override val step: Int = 3 }
    data object Dimensions : SellInput { override val step: Int = 3 }

    data class Attribute(val key: String) : SellInput {
        override val step: Int = 1
    }
}
