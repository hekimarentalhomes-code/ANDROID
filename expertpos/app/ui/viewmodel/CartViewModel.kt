package com.expertpos.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expertpos.app.data.entity.CartItem
import com.expertpos.app.data.repository.CartRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CartViewModel(private val repo: CartRepository) : ViewModel() {
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems

    fun loadCart(sysNo: Long) {
        viewModelScope.launch {
            _cartItems.value = repo.getCartItems(sysNo)
        }
    }

    fun clearCart() = viewModelScope.launch { repo.clearCart() }
}
