package com.example.praktikumppb

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.praktikumppb.viewmodel.FavoritesViewModel
import androidx.compose.ui.Alignment

@Composable
fun FavoritesScreen(
    // Shared instance passed from GameApp
    favoritesViewModel: FavoritesViewModel,
    onAnimeClick: (Int) -> Unit = {}
) {
    val favorites by favoritesViewModel.favoriteAnimes.collectAsState()

    if (favorites.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No favorites yet")
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        items(favorites) { anime ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clickable { onAnimeClick(anime.mal_id) }
            ) {
                Row(modifier = Modifier.padding(16.dp)) {
                    Image(
                        painter = rememberAsyncImagePainter(anime.images.jpg.image_url),
                        contentDescription = anime.title,
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(anime.title)
                        Text("Type: ${anime.type ?: "-"}")
                        Text("Episodes: ${anime.episodes ?: 0}")
                        Text("Score: ${anime.score ?: "N/A"}")
                    }
                }
            }
        }
    }
}