package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.PropertyDatabase
import com.example.data.PropertyRepository
import com.example.ui.PropertyApp
import com.example.ui.PropertyViewModel
import com.example.ui.theme.PropertyTheme

class MainActivity : ComponentActivity() {
    private val repository by lazy {
        val db = PropertyDatabase.getInstance(applicationContext)
        PropertyRepository(db.propertyDao())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PropertyTheme {
                val viewModel: PropertyViewModel = viewModel(
                    factory = PropertyViewModel.factory(repository)
                )
                PropertyApp(viewModel = viewModel)
            }
        }
    }
}
