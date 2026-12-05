package com.cybite.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cybite.app.data.Product
import com.cybite.app.data.SampleData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class SearchViewModel : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _recent = MutableStateFlow(listOf("Hoodie", "Headphones", "Smart Watch"))
    val recent: StateFlow<List<String>> = _recent.asStateFlow()

    val popular = listOf("Hoodie", "Headphones", "Smart Watch", "Running Shoes", "Backpack", "Serum")

    /** Updates live as the query changes. */
    val results: StateFlow<List<Product>> = _query
        .map { q -> search(q) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private fun search(q: String): List<Product> {
        val text = q.trim()
        if (text.isEmpty()) return emptyList()
        return SampleData.products.filter { p ->
            p.name.contains(text, ignoreCase = true) ||
                    (SampleData.categoryById(p.categoryId)?.name?.contains(text, ignoreCase = true) == true)
        }
    }

    fun onQueryChange(value: String) {
        _query.value = value
    }

    /** Saves a search to the recent list (newest first, max 6, no duplicates). */
    fun commit(value: String) {
        val term = value.trim()
        if (term.isEmpty()) return
        _recent.update { (listOf(term) + it.filterNot { r -> r.equals(term, ignoreCase = true) }).take(6) }
    }

    fun removeRecent(value: String) {
        _recent.update { it - value }
    }

    fun clearRecent() {
        _recent.value = emptyList()
    }
}