package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.ternakku.ui.theme.TernakkuTheme
import com.example.ternakku.uicontroller.HostNavigasi

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TernakkuTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    HostNavigasi(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}
