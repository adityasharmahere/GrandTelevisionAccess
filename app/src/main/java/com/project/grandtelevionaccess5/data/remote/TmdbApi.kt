package com.project.grandtelevionaccess5.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

// TODO (Member 1): Expand this interface with TMDB endpoints (Trending, Popular, Details, Cast, Search)
interface TmdbApi {
    @GET("trending/movie/week")
    suspend fun getTrendingMovies(@Query("api_key") apiKey: String): Any

    companion object {
        const val BASE_URL = "https://api.themoviedb.org/3/"
        const val IMAGE_BASE_URL = "https://image.tmdb.org/t/p/w500"
    }
}
