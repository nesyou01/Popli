package com.nesyou.popli

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.nesyou.popli.di.AndroidActivityUiComponent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()

        super.onCreate(savedInstanceState)

        val component = AndroidActivityUiComponent.create(this)

        setContent {
            component.appContent()
        }
    }
}
