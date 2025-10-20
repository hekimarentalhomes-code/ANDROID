package com.expertpos.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expertpos.app.data.entity.Sale
import com.expertpos.app.data.repository.ProductRepository
import com.expertpos.app.data.repository.SaleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SaleViewModel(
    private val saleRepository: SaleRepository,
    private val productRepository: ProductRepository
) : ViewModel() {
    
    private val _sales = MutableStateFlow<List<Sale>>(emptyList())
    val sales: StateFlow<List<Sale>> = _sales
    
    private val _todaySales = MutableStateFlow(0.0)
    val todaySales: StateFlow<Double> = _todaySales
    
    fun loadSales(sysNo: Int) {
        viewModelScope.launch {
            saleRepository.getAllSales(sysNo).collect {
                _sales.value = it
            }
        }
    }
    
    fun loadTodaySales(sysNo: Int) {
        viewModelScope.launch {
            _todaySales.value = saleRepository.getSalesToday(sysNo)
        }
    }
    
    fun makeSale(sale: Sale, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val product = productRepository.getProductById(sale.productId)
                if (product == null) {
                    onError("Product not found")
                    return@launch
                }
                
                if (product.stock < sale.quantity) {
                    onError("Insufficient stock. Available: ${product.stock}")
                    return@launch
                }
                
                productRepository.reduceStock(sale.productId, sale.quantity)
                saleRepository.insertSale(sale)
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Failed to process sale")
            }
        }
    }
}
