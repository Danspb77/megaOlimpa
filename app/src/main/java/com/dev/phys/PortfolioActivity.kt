package com.dev.phys

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.dev.phys.di.AppViewModelFactory
import com.dev.phys.ui.navigation.AppNav
import com.dev.phys.ui.theme.InvestTheme

class PortfolioActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as InvestApp).container
        val factory = AppViewModelFactory(container)
        setContent {
            InvestTheme {
                AppNav(factory)
            }
        }
    }
}
