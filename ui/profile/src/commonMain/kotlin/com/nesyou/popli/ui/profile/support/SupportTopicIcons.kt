package com.nesyou.popli.ui.profile.support

import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ic_card
import com.nesyou.popli.resources.ic_info
import com.nesyou.popli.resources.ic_package
import com.nesyou.popli.resources.ic_shield_check
import com.nesyou.popli.resources.ic_tag
import org.jetbrains.compose.resources.DrawableResource

internal fun supportTopicIcon(key: String): DrawableResource = when (key) {
    "package" -> Res.drawable.ic_package
    "credit-card" -> Res.drawable.ic_card
    "shield-check" -> Res.drawable.ic_shield_check
    "tag" -> Res.drawable.ic_tag
    else -> Res.drawable.ic_info
}
