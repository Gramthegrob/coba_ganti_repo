package com.example.praktikumppb.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import com.example.praktikumppb.model.Anime

/**
 * Simple in-memory favorites. Persists while the app process lives.
 * (No external dependencies. Can be swapped to DataStore/Room later.)
 */
class FavoritesViewModel : ViewModel() {
    private val _favoriteIds = MutableStateFlow<Set<Int>>(emptySet())
    val favoriteIds: StateFlow<Set<Int>> = _favoriteIds

    private val _favoriteAnimes = MutableStateFlow<List<Anime>>(emptyList())
    val favoriteAnimes: StateFlow<List<Anime>> = _favoriteAnimes

    fun isFavoriteFlow(id: Int) = favoriteIds.map { it.contains(id) }

    fun addFavorite(anime: Anime) {
        if (_favoriteIds.value.contains(anime.mal_id)) return
        _favoriteIds.value = _favoriteIds.value + anime.mal_id
        _favoriteAnimes.value = _favoriteAnimes.value + anime
    }

    fun removeFavorite(id: Int) {
        if (!_favoriteIds.value.contains(id)) return
        _favoriteIds.value = _favoriteIds.value - id
        _favoriteAnimes.value = _favoriteAnimes.value.filterNot { it.mal_id == id }
    }

    fun toggleFavorite(anime: Anime) {
        if (_favoriteIds.value.contains(anime.mal_id)) {
            removeFavorite(anime.mal_id)
        } else {
            addFavorite(anime)
        }
    }
}