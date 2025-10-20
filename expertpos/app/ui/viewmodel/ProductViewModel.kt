package com.expertpos.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expertpos.app.data.entity.Product
import com.expertpos.app.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProductViewModel(private val repository: ProductRepository) : ViewModel() {
    
    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products
    
    private val _lowStockProducts = MutableStateFlow<List<Product>>(emptyList())
    val lowStockProducts: StateFlow<List<Product>> = _lowStockProducts
    
    fun loadProducts(sysNo: Int) {
        viewModelScope.launch {
            repository.getAllProducts(sysNo).collect {
                _products.value = it
            }
        }
    }
    
    fun loadLowStockProducts(sysNo: Int) {
        viewModelScope.launch {
            repository.getLowStockProducts(sysNo).collect {
                _lowStockProducts.value = it
            }
        }
    }
    
    fun addProduct(product: Product, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                repository.insertProduct(product)
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Failed to add product")
            }
        }
    }
    
    fun updateProduct(product: Product, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                repository.updateProduct(product)
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Failed to update product")
            }
        }
    }
}
