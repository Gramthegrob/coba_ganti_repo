package com.example.praktikumppb.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.praktikumppb.model.Anime
import com.example.praktikumppb.model.AnimeListResponse
import com.example.praktikumppb.model.AnimeResponse
import com.example.praktikumppb.network.ApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SortOrder { ASC, DESC }

class AnimeViewModel : ViewModel() {
    // Top list
    private val _animeList = MutableStateFlow<List<Anime>>(emptyList())
    val animeList: StateFlow<List<Anime>> = _animeList

    // Trending list
    private val _trendingList = MutableStateFlow<List<Anime>>(emptyList())
    val trendingList: StateFlow<List<Anime>> = _trendingList

    // Selected (detail)
    private val _selectedAnime = MutableStateFlow<Anime?>(null)
    val selectedAnime: StateFlow<Anime?> = _selectedAnime

    // Search and sort
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    private val _sortOrder = MutableStateFlow(SortOrder.ASC)
    val sortOrder: StateFlow<SortOrder> = _sortOrder

    private val _searchResults = MutableStateFlow<List<Anime>>(emptyList())
    val searchResults: StateFlow<List<Anime>> = _searchResults

    // Combined list presented to the UI: if query is blank -> top list; else -> search results
    val uiList: StateFlow<List<Anime>> =
        combine(animeList, searchResults, query, sortOrder) { top, search, q, order ->
            val base = if (q.isBlank()) top else search
            when (order) {
                SortOrder.ASC -> base.sortedBy { it.title.lowercase() }
                SortOrder.DESC -> base.sortedByDescending { it.title.lowercase() }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        // Debounce search input, re-search when query or sort changes
        viewModelScope.launch {
            _query
                .debounce(400)
                .distinctUntilChanged()
                .combine(_sortOrder) { q, order -> q to order }
                .collectLatest { (q, order) ->
                    if (q.isNotBlank()) {
                        performSearch(q, order)
                    } else {
                        // Clear search results when input is cleared
                        _searchResults.value = emptyList()
                    }
                }
        }
    }

    fun setQuery(value: String) {
        _query.value = value
    }

    fun setSort(order: SortOrder) {
        _sortOrder.value = order
        // If user is searching, re-run search with the new sort immediately
        val currentQuery = _query.value
        if (currentQuery.isNotBlank()) {
            viewModelScope.launch { performSearch(currentQuery, order) }
        }
    }

    private suspend fun performSearch(q: String, order: SortOrder) {
        try {
            val response: AnimeListResponse = ApiClient.service.searchAnime(
                query = q,
                orderBy = "title",
                sort = if (order == SortOrder.ASC) "asc" else "desc"
            )
            _searchResults.value = response.data
        } catch (e: Exception) {
            e.printStackTrace()
            _searchResults.value = emptyList()
        }
    }

    fun fetchTopAnime() {
        viewModelScope.launch {
            try {
                val response: AnimeListResponse = ApiClient.service.getTopAnime()
                _animeList.value = response.data
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun fetchTrendingAnime() {
        viewModelScope.launch {
            try {
                val response: AnimeListResponse = ApiClient.service.getTrendingAnime()
                _trendingList.value = response.data
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun fetchAnimeById(id: Int) {
        viewModelScope.launch {
            try {
                val response: AnimeResponse = ApiClient.service.getAnimeById(id)
                _selectedAnime.value = response.data
            } catch (e: Exception) {
                e.printStackTrace()
                _selectedAnime.value = null
            }
        }
    }
}