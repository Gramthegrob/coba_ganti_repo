package com.example.praktikumppb

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.Card
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.praktikumppb.viewmodel.AnimeViewModel
import com.example.praktikumppb.viewmodel.SortOrder

@Composable
fun AnimeListScreen(
    viewModel: AnimeViewModel = viewModel(),
    onAnimeClick: (Int) -> Unit = {}
) {
    val uiList by viewModel.uiList.collectAsState()
    val query by viewModel.query.collectAsState()
    val sort by viewModel.sortOrder.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchTopAnime()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { viewModel.setQuery(it) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            label = { Text("Search anime") },
            singleLine = true
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (sort == SortOrder.ASC) {
                Button(onClick = { viewModel.setSort(SortOrder.ASC) }) { Text("A–Z") }
                OutlinedButton(onClick = { viewModel.setSort(SortOrder.DESC) }) { Text("Z–A") }
            } else {
                OutlinedButton(onClick = { viewModel.setSort(SortOrder.ASC) }) { Text("A–Z") }
                Button(onClick = { viewModel.setSort(SortOrder.DESC) }) { Text("Z–A") }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
        ) {
            items(uiList) { anime ->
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
}

@Preview(showBackground = true)
@Composable
fun AnimeListScreenPreviw(){
    AboutScreen()
}