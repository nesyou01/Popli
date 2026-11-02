package com.nesyou.popli.ui.core.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import popli.ui.core.generated.resources.Res
import popli.ui.core.generated.resources.inter_bold
import popli.ui.core.generated.resources.inter_medium
import popli.ui.core.generated.resources.inter_normal
import popli.ui.core.generated.resources.inter_semi_bold


private val InterFontFamily
    @Composable
    get() =
        FontFamily(
            Font(Res.font.inter_normal, FontWeight.Normal),
            Font(Res.font.inter_medium, FontWeight.Medium),
            Font(Res.font.inter_semi_bold, FontWeight.SemiBold),
            Font(Res.font.inter_bold, FontWeight.Bold),
        )

val Typography: Typography
    @Composable
    get() =
        Typography(
            fontFamily = InterFontFamily
        ).run {
            copy(
                bodyMedium = bodyMedium.copy(
                    fontSize = 13.5.sp
                ),
                titleLarge = titleLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                labelLarge = labelLarge.copy(
                    fontSize = 16.5.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                labelMedium = labelMedium.copy(
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                labelSmall = labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                headlineMedium = headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                headlineSmall = headlineSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 27.sp
                ),
                titleMedium = titleMedium.copy(
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
