package com.project.grandtelevionaccess5.data.remote

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApi {
    @GET("trending/all/day")
    suspend fun getTrendingToday(@Query("api_key") apiKey: String): TmdbPageResponse<TmdbMediaDto>

    @GET("trending/all/week")
    suspend fun getTrendingWeek(@Query("api_key") apiKey: String): TmdbPageResponse<TmdbMediaDto>

    @GET("movie/now_playing")
    suspend fun getLatestMovies(@Query("api_key") apiKey: String): TmdbPageResponse<TmdbMediaDto>

    @GET("movie/popular")
    suspend fun getPopularMovies(@Query("api_key") apiKey: String): TmdbPageResponse<TmdbMediaDto>

    @GET("tv/popular")
    suspend fun getPopularTvShows(@Query("api_key") apiKey: String): TmdbPageResponse<TmdbMediaDto>

    @GET("tv/on_the_air")
    suspend fun getOngoingShows(@Query("api_key") apiKey: String): TmdbPageResponse<TmdbMediaDto>

    @GET("tv/airing_today")
    suspend fun getAiringToday(@Query("api_key") apiKey: String): TmdbPageResponse<TmdbMediaDto>

    @GET("movie/upcoming")
    suspend fun getUpcomingMovies(@Query("api_key") apiKey: String): TmdbPageResponse<TmdbMediaDto>

    @GET("movie/top_rated")
    suspend fun getTopRated(@Query("api_key") apiKey: String): TmdbPageResponse<TmdbMediaDto>

    @GET("genre/movie/list")
    suspend fun getGenres(@Query("api_key") apiKey: String): GenreListResponse

    @GET("movie/{movie_id}")
    suspend fun getMovieDetails(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String,
        @Query("append_to_response") appendToResponse: String = "credits,recommendations"
    ): TmdbDetailsDto

    @GET("tv/{tv_id}")
    suspend fun getTvDetails(
        @Path("tv_id") tvId: Int,
        @Query("api_key") apiKey: String,
        @Query("append_to_response") appendToResponse: String = "credits,recommendations"
    ): TmdbDetailsDto

    @GET("tv/{tv_id}/season/{season_number}")
    suspend fun getTvSeasonDetails(
        @Path("tv_id") tvId: Int,
        @Path("season_number") seasonNumber: Int,
        @Query("api_key") apiKey: String
    ): SeasonDetailsDto

    @GET("search/multi")
    suspend fun searchMulti(
        @Query("api_key") apiKey: String,
        @Query("query") query: String
    ): TmdbPageResponse<TmdbMediaDto>

    @GET("discover/movie")
    suspend fun discoverMovies(
        @Query("api_key") apiKey: String,
        @Query("with_genres") genreId: Int? = null,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("vote_average.gte") minRating: Double? = null
    ): TmdbPageResponse<TmdbMediaDto>

    @GET("discover/tv")
    suspend fun discoverTv(
        @Query("api_key") apiKey: String,
        @Query("with_genres") genreId: Int? = null,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("vote_average.gte") minRating: Double? = null
    ): TmdbPageResponse<TmdbMediaDto>

    companion object {
        const val BASE_URL = "https://api.themoviedb.org/3/"
        // Developer TMDB v3 API Key configured here:
        const val API_KEY = "57b7e5d18aa41a39a3ac45ba0af57a0d"

        val instance: TmdbApi by lazy {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(TmdbApi::class.java)
        }
    }
}

data class HomeFeedData(
    val featuredBanner: TmdbMediaDto,
    val trendingToday: List<TmdbMediaDto>,
    val trendingWeek: List<TmdbMediaDto>,
    val latestMovies: List<TmdbMediaDto>,
    val popularMovies: List<TmdbMediaDto>,
    val popularTvShows: List<TmdbMediaDto>,
    val ongoingShows: List<TmdbMediaDto>,
    val airingToday: List<TmdbMediaDto>,
    val upcomingMovies: List<TmdbMediaDto>,
    val topRated: List<TmdbMediaDto>,
    val recommendations: List<TmdbMediaDto>,
    val genres: List<GenreDto>,
    val isLiveTmdb: Boolean,
    val statusMessage: String? = null
)

class TmdbRepository(private val api: TmdbApi = TmdbApi.instance) {

    private fun hasValidKey(): Boolean {
        return TmdbApi.API_KEY.isNotBlank() &&
               !TmdbApi.API_KEY.contains("PASTE_YOUR") &&
               TmdbApi.API_KEY.length > 10
    }

    suspend fun loadHomeFeed(): HomeFeedData = coroutineScope {
        if (!hasValidKey()) {
            return@coroutineScope buildFallbackHomeFeed("Demo Mode Active (Add your TMDB API key in TmdbApi.kt for live TMDB feed)")
        }
        try {
            val trendingDayDef = async { api.getTrendingToday(TmdbApi.API_KEY).results }
            val trendingWeekDef = async { api.getTrendingWeek(TmdbApi.API_KEY).results }
            val latestDef = async { api.getLatestMovies(TmdbApi.API_KEY).results }
            val popMoviesDef = async { api.getPopularMovies(TmdbApi.API_KEY).results }
            val popTvDef = async { api.getPopularTvShows(TmdbApi.API_KEY).results.map { it.copy(mediaType = "tv") } }
            val ongoingDef = async { api.getOngoingShows(TmdbApi.API_KEY).results.map { it.copy(mediaType = "tv") } }
            val airingDef = async { api.getAiringToday(TmdbApi.API_KEY).results.map { it.copy(mediaType = "tv") } }
            val upcomingDef = async { api.getUpcomingMovies(TmdbApi.API_KEY).results }
            val topRatedDef = async { api.getTopRated(TmdbApi.API_KEY).results }
            val genresDef = async { api.getGenres(TmdbApi.API_KEY).genres }

            val trendingDay = trendingDayDef.await().ifEmpty { FallbackCatalog.movies }
            val trendingWeek = trendingWeekDef.await().ifEmpty { FallbackCatalog.movies }
            val latest = latestDef.await().ifEmpty { FallbackCatalog.movies }
            val popMovies = popMoviesDef.await().ifEmpty { FallbackCatalog.movies }
            val popTv = popTvDef.await().ifEmpty { FallbackCatalog.tvShows }
            val ongoing = ongoingDef.await().ifEmpty { FallbackCatalog.tvShows }
            val airing = airingDef.await().ifEmpty { FallbackCatalog.tvShows }
            val upcoming = upcomingDef.await().ifEmpty { FallbackCatalog.movies }
            val topRated = topRatedDef.await().ifEmpty { FallbackCatalog.movies }
            val genres = genresDef.await().ifEmpty { FallbackCatalog.genres }

            HomeFeedData(
                featuredBanner = trendingDay.first(),
                trendingToday = trendingDay,
                trendingWeek = trendingWeek,
                latestMovies = latest,
                popularMovies = popMovies,
                popularTvShows = popTv,
                ongoingShows = ongoing,
                airingToday = airing,
                upcomingMovies = upcoming,
                topRated = topRated,
                recommendations = (trendingWeek.take(5) + popTv.take(5)).shuffled(),
                genres = genres,
                isLiveTmdb = true,
                statusMessage = null
            )
        } catch (e: Exception) {
            buildFallbackHomeFeed("TMDB Network Fallback Active: " + (e.localizedMessage ?: "Check connection or API key"))
        }
    }

    private fun buildFallbackHomeFeed(reason: String): HomeFeedData {
        val movies = FallbackCatalog.movies
        val tv = FallbackCatalog.tvShows
        val combined = movies + tv
        return HomeFeedData(
            featuredBanner = movies.first(),
            trendingToday = combined,
            trendingWeek = combined.reversed(),
            latestMovies = movies,
            popularMovies = movies.shuffled(),
            popularTvShows = tv,
            ongoingShows = tv.reversed(),
            airingToday = tv,
            upcomingMovies = movies.reversed(),
            topRated = combined.sortedByDescending { it.voteAverage },
            recommendations = combined.shuffled(),
            genres = FallbackCatalog.genres,
            isLiveTmdb = false,
            statusMessage = reason
        )
    }

    suspend fun getMediaDetails(id: Int, mediaType: String): TmdbDetailsDto {
        if (!hasValidKey()) return FallbackCatalog.buildFallbackDetails(id, mediaType)
        return try {
            if (mediaType == "tv") {
                api.getTvDetails(id, TmdbApi.API_KEY)
            } else {
                api.getMovieDetails(id, TmdbApi.API_KEY)
            }
        } catch (e: Exception) {
            FallbackCatalog.buildFallbackDetails(id, mediaType)
        }
    }

    suspend fun getSeasonEpisodes(tvId: Int, seasonNumber: Int): SeasonDetailsDto {
        if (!hasValidKey()) return FallbackCatalog.buildFallbackSeason(seasonNumber)
        return try {
            api.getTvSeasonDetails(tvId, seasonNumber, TmdbApi.API_KEY)
        } catch (e: Exception) {
            FallbackCatalog.buildFallbackSeason(seasonNumber)
        }
    }

    suspend fun searchAndFilter(
        query: String,
        mediaTypeFilter: String, // "all", "movie", "tv"
        genreId: Int?,
        minRating: Double,
        sortBy: String // "popularity.desc", "vote_average.desc", "primary_release_date.desc"
    ): List<TmdbMediaDto> {
        val rawList: List<TmdbMediaDto> = if (hasValidKey()) {
            try {
                if (query.isNotBlank()) {
                    api.searchMulti(TmdbApi.API_KEY, query).results
                        .filter { it.resolvedMediaType == "movie" || it.resolvedMediaType == "tv" }
                } else {
                    when (mediaTypeFilter) {
                        "tv" -> api.discoverTv(TmdbApi.API_KEY, genreId, sortBy, minRating.takeIf { it > 0 }).results.map { it.copy(mediaType = "tv") }
                        "movie" -> api.discoverMovies(TmdbApi.API_KEY, genreId, sortBy, minRating.takeIf { it > 0 }).results.map { it.copy(mediaType = "movie") }
                        else -> {
                            val m = api.discoverMovies(TmdbApi.API_KEY, genreId, sortBy, minRating.takeIf { it > 0 }).results.map { it.copy(mediaType = "movie") }
                            val t = api.discoverTv(TmdbApi.API_KEY, genreId, sortBy, minRating.takeIf { it > 0 }).results.map { it.copy(mediaType = "tv") }
                            (m + t)
                        }
                    }
                }
            } catch (e: Exception) {
                FallbackCatalog.movies + FallbackCatalog.tvShows
            }
        } else {
            FallbackCatalog.movies + FallbackCatalog.tvShows
        }


        return rawList
            .filter { item ->
                val matchesQuery = query.isBlank() ||
                    item.displayTitle.contains(query, ignoreCase = true) ||
                    (item.overview?.contains(query, ignoreCase = true) == true)
                val matchesType = mediaTypeFilter == "all" || item.resolvedMediaType == mediaTypeFilter
                val matchesGenre = genreId == null || (item.genreIds?.contains(genreId) == true)
                val matchesRating = item.voteAverage >= minRating
                matchesQuery && matchesType && matchesGenre && matchesRating
            }
            .let { filtered ->
                when (sortBy) {
                    "vote_average.desc" -> filtered.sortedByDescending { it.voteAverage }
                    "primary_release_date.desc" -> filtered.sortedByDescending { it.displayYear }
                    else -> filtered
                }
            }
    }
}