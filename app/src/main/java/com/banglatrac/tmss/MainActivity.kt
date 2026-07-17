package com.banglatrac.tmss

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.banglatrac.tmss.presentation.nav.TmssApp
import com.banglatrac.tmss.ui.theme.TMSSTheme

import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TMSSTheme {
                TmssApp()
            }
        }
    }
}
