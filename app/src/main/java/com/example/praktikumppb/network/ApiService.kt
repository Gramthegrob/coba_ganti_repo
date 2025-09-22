package com.example.praktikumppb.network

import com.example.praktikumppb.model.AnimeListResponse
import com.example.praktikumppb.model.AnimeResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    // Top ranked anime
    @GET("top/anime")
    suspend fun getTopAnime(): AnimeListResponse

    // Trending/popular anime (by popularity)
    @GET("top/anime?filter=bypopularity")
    suspend fun getTrendingAnime(): AnimeListResponse

    // Search anime by query, with optional sorting by title
    // Jikan docs: /v4/anime?q=naruto&order_by=title&sort=asc|desc
    @GET("anime")
    suspend fun searchAnime(
        @Query("q") query: String,
        @Query("order_by") orderBy: String? = null,
        @Query("sort") sort: String? = null
    ): AnimeListResponse

    // Anime detail by id
    @GET("anime/{id}")
    suspend fun getAnimeById(@Path("id") id: Int): AnimeResponse
}