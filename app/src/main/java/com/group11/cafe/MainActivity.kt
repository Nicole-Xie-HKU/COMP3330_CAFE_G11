package com.group11.cafe

import androidx.compose.foundation.isSystemInDarkTheme
import com.group11.cafe.ui.theme.ThemeMode
import com.group11.cafe.utils.Prefs

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.group11.cafe.navigation.AppNavigation
import com.group11.cafe.ui.theme.CAFETheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        ThemeMode.mode = Prefs.themeMode(this)

        setContent {
            val dark = when (ThemeMode.mode) {
                "Light" -> false
                "Dark" -> true
                else -> isSystemInDarkTheme()
            }
            CAFETheme(darkTheme = dark) {
                AppNavigation()
            }
        }
    }
}