package com.example.quickbasket

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.quickbasket.data.BasketDatabase
import com.example.quickbasket.data.BasketRepository
import com.example.quickbasket.ui.QuickBasketApp
import com.example.quickbasket.ui.ShoppingViewModel
import com.example.quickbasket.ui.theme.QuickBasketTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = BasketRepository(BasketDatabase.get(applicationContext).basketDao())
        val viewModel = ViewModelProvider(this, ShoppingViewModel.Factory(repository))[ShoppingViewModel::class.java]
        setContent {
            QuickBasketTheme {
                QuickBasketApp(viewModel)
            }
        }
    }
}
