package com.expertpos.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expertpos.app.data.entity.DashboardStats
import com.expertpos.app.data.repository.DashboardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class DashboardViewModel(private val repository: DashboardRepository) : ViewModel() {
    private val _stats = MutableStateFlow<DashboardStats?>(null)
    val stats: StateFlow<DashboardStats?> = _stats

    fun load(sysNo: Long) {
        viewModelScope.launch {
            repository.getDashboardStats(sysNo)
                .catch { }
                .collectLatest { _stats.value = it }
        }
    }
}
