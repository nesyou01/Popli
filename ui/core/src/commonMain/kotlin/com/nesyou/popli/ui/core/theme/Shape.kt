package com.nesyou.popli.ui.core.theme

//
// Created by Youness Lagmah on 10/12/26.
//

import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val PopliShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)


val BottomSheetShape =
    PopliShapes.extraLarge.copy(
        bottomEnd = CornerSize(0),
        bottomStart = CornerSize(0),
    )