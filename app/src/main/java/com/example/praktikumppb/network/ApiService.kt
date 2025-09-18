package com.example.praktikumppb.network

import com.example.praktikumppb.model.AnimeListResponse
import com.example.praktikumppb.model.AnimeResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface ApiService {
    // Top ranked anime
    @GET("top/anime")
    suspend fun getTopAnime(): AnimeListResponse

    // Trending/popular anime (by popularity)
    @GET("top/anime?filter=bypopularity")
    suspend fun getTrendingAnime(): AnimeListResponse

    // Anime detail by id
    @GET("anime/{id}")
    suspend fun getAnimeById(@Path("id") id: Int): AnimeResponse
}