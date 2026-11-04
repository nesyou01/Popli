package com.nesyou.popli

import androidx.compose.ui.window.ComposeUIViewController
import com.nesyou.popli.ui.AppContent
import me.tatarka.inject.annotations.Inject

@Inject
class MainViewController(
    private val appContent: AppContent,
) : IOSContent {

    override fun controller() = ComposeUIViewController { appContent() }
}
