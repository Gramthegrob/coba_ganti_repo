package com.example.praktikumppb

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.praktikumppb.viewmodel.AnimeViewModel
import com.example.praktikumppb.viewmodel.FavoritesViewModel

@Composable
fun AnimeDetailScreen(
    animeId: Int,
    // Shared instance passed from GameApp
    favoritesViewModel: FavoritesViewModel,
    // Local per-screen AnimeViewModel is fine
    animeViewModel: AnimeViewModel = viewModel()
) {
    val anime by animeViewModel.selectedAnime.collectAsState()
    val isFavorite by favoritesViewModel
        .isFavoriteFlow(animeId)
        .collectAsState(initial = false)

    LaunchedEffect(animeId) {
        animeViewModel.fetchAnimeById(animeId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        anime?.let { a ->
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = rememberAsyncImagePainter(a.images.jpg.image_url),
                    contentDescription = a.title,
                    modifier = Modifier
                        .size(width = 240.dp, height = 320.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(a.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Type: ${a.type ?: "-"}")
                        Text("Episodes: ${a.episodes ?: 0}")
                        Text("Score: ${a.score ?: "N/A"}")
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Button(onClick = { favoritesViewModel.toggleFavorite(a) }) {
                    Text(if (isFavorite) "Remove from Favorites" else "Add to Favorites")
                }
            }
        } ?: run {
            Text("Loading details...")
        }
    }
}