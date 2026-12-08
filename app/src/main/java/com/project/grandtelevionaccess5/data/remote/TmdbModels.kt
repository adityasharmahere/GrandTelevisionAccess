package com.project.grandtelevionaccess5.data.remote

import com.google.gson.annotations.SerializedName

data class TmdbPageResponse<T>(
    @SerializedName("page") val page: Int = 1,
    @SerializedName("results") val results: List<T> = emptyList()
)

data class TmdbMediaDto(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("overview") val overview: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
    @SerializedName("vote_average") val voteAverage: Double = 0.0,
    @SerializedName("release_date") val releaseDate: String? = null,
    @SerializedName("first_air_date") val firstAirDate: String? = null,
    @SerializedName("media_type") val mediaType: String? = null,
    @SerializedName("genre_ids") val genreIds: List<Int>? = emptyList()
) {
    val displayTitle: String
        get() = title ?: name ?: "Untitled"

    val displayYear: String
        get() = (releaseDate ?: firstAirDate ?: "2025").take(4).ifEmpty { "2025" }

    val resolvedMediaType: String
        get() = when {
            !mediaType.isNullOrBlank() -> mediaType
            !name.isNullOrBlank() && title.isNullOrBlank() -> "tv"
            else -> "movie"
        }

    val fullPosterUrl: String
        get() = when {
            posterPath?.startsWith("http") == true -> posterPath
            !posterPath.isNullOrBlank() -> "https://image.tmdb.org/t/p/w500$posterPath"
            else -> "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=500&q=80"
        }

    val fullBackdropUrl: String
        get() = when {
            backdropPath?.startsWith("http") == true -> backdropPath
            !backdropPath.isNullOrBlank() -> "https://image.tmdb.org/t/p/w1280$backdropPath"
            else -> fullPosterUrl
        }
}

data class GenreListResponse(
    @SerializedName("genres") val genres: List<GenreDto> = emptyList()
)

data class GenreDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String
)

data class TmdbDetailsDto(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("overview") val overview: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
    @SerializedName("vote_average") val voteAverage: Double = 0.0,
    @SerializedName("release_date") val releaseDate: String? = null,
    @SerializedName("first_air_date") val firstAirDate: String? = null,
    @SerializedName("runtime") val runtime: Int? = null,
    @SerializedName("number_of_seasons") val numberOfSeasons: Int? = null,
    @SerializedName("genres") val genres: List<GenreDto>? = emptyList(),
    @SerializedName("seasons") val seasons: List<SeasonDto>? = emptyList(),
    @SerializedName("credits") val credits: CreditsDto? = null,
    @SerializedName("recommendations") val recommendations: TmdbPageResponse<TmdbMediaDto>? = null
) {
    val displayTitle: String get() = title ?: name ?: "Untitled"
    val displayDate: String get() = releaseDate ?: firstAirDate ?: "2025"
    val fullPosterUrl: String
        get() = when {
            posterPath?.startsWith("http") == true -> posterPath
            !posterPath.isNullOrBlank() -> "https://image.tmdb.org/t/p/w500$posterPath"
            else -> "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=500&q=80"
        }
    val fullBackdropUrl: String
        get() = when {
            backdropPath?.startsWith("http") == true -> backdropPath
            !backdropPath.isNullOrBlank() -> "https://image.tmdb.org/t/p/w1280$backdropPath"
            else -> fullPosterUrl
        }
}

data class SeasonDto(
    @SerializedName("id") val id: Int,
    @SerializedName("season_number") val seasonNumber: Int,
    @SerializedName("name") val name: String,
    @SerializedName("episode_count") val episodeCount: Int = 0,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("air_date") val airDate: String? = null
)

data class SeasonDetailsDto(
    @SerializedName("id") val id: Int,
    @SerializedName("season_number") val seasonNumber: Int,
    @SerializedName("name") val name: String,
    @SerializedName("episodes") val episodes: List<EpisodeDto> = emptyList()
)

data class EpisodeDto(
    @SerializedName("id") val id: Int,
    @SerializedName("episode_number") val episodeNumber: Int,
    @SerializedName("season_number") val seasonNumber: Int,
    @SerializedName("name") val name: String,
    @SerializedName("overview") val overview: String? = null,
    @SerializedName("still_path") val stillPath: String? = null,
    @SerializedName("vote_average") val voteAverage: Double = 0.0,
    @SerializedName("runtime") val runtime: Int? = 45
) {
    val fullStillUrl: String
        get() = when {
            stillPath?.startsWith("http") == true -> stillPath
            !stillPath.isNullOrBlank() -> "https://image.tmdb.org/t/p/w500$stillPath"
            else -> "https://images.unsplash.com/photo-1574375927938-d5a98e8ffe85?w=500&q=80"
        }
}

data class CreditsDto(
    @SerializedName("cast") val cast: List<CastDto> = emptyList()
)

data class CastDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("character") val character: String? = null,
    @SerializedName("profile_path") val profilePath: String? = null
) {
    val fullProfileUrl: String
        get() = when {
            profilePath?.startsWith("http") == true -> profilePath
            !profilePath.isNullOrBlank() -> "https://image.tmdb.org/t/p/w300$profilePath"
            else -> "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=300&q=80"
        }
}

object FallbackCatalog {
    val genres = listOf(
        GenreDto(28, "Action"),
        GenreDto(80, "Crime"),
        GenreDto(878, "Sci-Fi"),
        GenreDto(18, "Drama"),
        GenreDto(53, "Thriller"),
        GenreDto(35, "Comedy"),
        GenreDto(12, "Adventure"),
        GenreDto(9648, "Mystery")
    )

    val movies = listOf(
        TmdbMediaDto(
            id = 693134,
            title = "Dune: Part Two",
            overview = "Follow the mythic journey of Paul Atreides as he unites with Chani and the Fremen while on a path of revenge against the conspirators who destroyed his family.",
            posterPath = "/1pdfLvkbY9ohJlCjQH2CZjjYVvJ.jpg",
            backdropPath = "/xOMo8BRK7PfcJv9JCnx7s5hj0PX.jpg",
            voteAverage = 8.4,
            releaseDate = "2024-02-27",
            mediaType = "movie",
            genreIds = listOf(878, 12, 28)
        ),
        TmdbMediaDto(
            id = 872585,
            title = "Oppenheimer",
            overview = "The story of J. Robert Oppenheimer's role in the development of the atomic bomb during World War II.",
            posterPath = "/8Gxv8gSFCU0XGDykEGv7zR1n2ua.jpg",
            backdropPath = "/fm6KqXpk3M2HVveHwCrBSSBaO0V.jpg",
            voteAverage = 8.2,
            releaseDate = "2023-07-19",
            mediaType = "movie",
            genreIds = listOf(18)
        ),
        TmdbMediaDto(
            id = 414906,
            title = "The Batman",
            overview = "In his second year of fighting crime, Batman uncovers corruption in Gotham City that connects to his own family while facing a serial killer known as the Riddler.",
            posterPath = "/74xTEgt7R36Fpooo50r9T25onhq.jpg",
            backdropPath = "/b0PlSFdDwbyK0cf5RxwDpaOJQvQ.jpg",
            voteAverage = 7.8,
            releaseDate = "2022-03-01",
            mediaType = "movie",
            genreIds = listOf(80, 9648, 53)
        ),
        TmdbMediaDto(
            id = 157336,
            title = "Interstellar",
            overview = "The adventures of a group of explorers who make use of a newly discovered wormhole to surpass the limitations on human space travel.",
            posterPath = "/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg",
            backdropPath = "/xJHokMbljvjADYdit5fK5VQsXEG.jpg",
            voteAverage = 8.5,
            releaseDate = "2014-11-05",
            mediaType = "movie",
            genreIds = listOf(12, 18, 878)
        ),
        TmdbMediaDto(
            id = 27205,
            title = "Inception",
            overview = "Cobb, a skilled thief who commits corporate espionage by infiltrating the subconscious of his targets is offered a chance to regain his old life.",
            posterPath = "/oYuLEt3zVCKq57qu2F8dT7NIa6f.jpg",
            backdropPath = "/8ZTVqvKDQ8emSGUEMjsS4yHAwrp.jpg",
            voteAverage = 8.4,
            releaseDate = "2010-07-15",
            mediaType = "movie",
            genreIds = listOf(28, 878, 12)
        ),
        TmdbMediaDto(
            id = 155,
            title = "The Dark Knight",
            overview = "Batman raises the stakes in his war on crime with the help of Lt. Jim Gordon and District Attorney Harvey Dent.",
            posterPath = "/qJ2tW6WMUDux911r6m7haRef0WH.jpg",
            backdropPath = "/nMKdUUepR0i5zn0y1T4CsSB5chy.jpg",
            voteAverage = 8.5,
            releaseDate = "2008-07-16",
            mediaType = "movie",
            genreIds = listOf(18, 28, 80, 53)
        ),
        TmdbMediaDto(
            id = 533535,
            title = "Deadpool & Wolverine",
            overview = "A listless Wade Wilson toils away in civilian life with his days as the morally flexible mercenary, Deadpool, behind him.",
            posterPath = "/8cdWjvZQUExUUTzyp4t6EDMubfO.jpg",
            backdropPath = "/yDHYTfA3R0jFYba16jBB1ef8oIt.jpg",
            voteAverage = 7.7,
            releaseDate = "2024-07-24",
            mediaType = "movie",
            genreIds = listOf(28, 35, 878)
        )
    )

    val tvShows = listOf(
        TmdbMediaDto(
            id = 1396,
            name = "Breaking Bad",
            overview = "Walter White, a New Mexico chemistry teacher, is diagnosed with Stage III cancer and given a prognosis of only two years left to live.",
            posterPath = "/ztkUQFLlC19CCMYHW9o1zWhJRNq.jpg",
            backdropPath = "/gc8PfyTqzqltKPW3X0cIVUGmagz.jpg",
            voteAverage = 8.9,
            firstAirDate = "2008-01-20",
            mediaType = "tv",
            genreIds = listOf(18, 80)
        ),
        TmdbMediaDto(
            id = 66732,
            name = "Stranger Things",
            overview = "When a young boy vanishes, a small town uncovers a mystery involving secret experiments, terrifying supernatural forces, and one strange little girl.",
            posterPath = "/49WJfeN0moxb9IPfGn8AIqMGskD.jpg",
            backdropPath = "/56v2KjBlU4XaOv9rVYEQypROD7P.jpg",
            voteAverage = 8.6,
            firstAirDate = "2016-07-15",
            mediaType = "tv",
            genreIds = listOf(18, 878, 9648)
        ),
        TmdbMediaDto(
            id = 95396,
            name = "Severance",
            overview = "Mark leads a team of office workers whose memories have been surgically divided between their work and personal lives.",
            posterPath = "/pPHpeI2X1qEd1CS1SeyrdhZ4qnT.jpg",
            backdropPath = "/k7T9xRyzP41wBVNyNeLmh8Ch7gD.jpg",
            voteAverage = 8.4,
            firstAirDate = "2022-02-17",
            mediaType = "tv",
            genreIds = listOf(18, 9648, 878)
        ),
        TmdbMediaDto(
            id = 126308,
            name = "Shogun",
            overview = "In Japan in the year 1600, at the dawn of a century-defining civil war, Lord Yoshii Toranaga is fighting for his life as his enemies on the Council of Regents unite against him.",
            posterPath = "/7O4iVfOMQmdCSxhOg1WnzG1AgYT.jpg",
            backdropPath = "/5zmiBoMzeeVdQ62no55JOJMY498.jpg",
            voteAverage = 8.5,
            firstAirDate = "2024-02-27",
            mediaType = "tv",
            genreIds = listOf(18, 12)
        ),
        TmdbMediaDto(
            id = 76479,
            name = "The Boys",
            overview = "A group of vigilantes known informally as 'The Boys' set out to take down corrupt superheroes with no more than blue-collar grit and a willingness to fight dirty.",
            posterPath = "/2zmTngn1tYC1AvfnrFLhxeD82hz.jpg",
            backdropPath = "/mGVrXeIjyecj6TKmwPVpHlscEmw.jpg",
            voteAverage = 8.4,
            firstAirDate = "2019-07-25",
            mediaType = "tv",
            genreIds = listOf(878, 28)
        ),
        TmdbMediaDto(
            id = 100088,
            name = "The Last of Us",
            overview = "Twenty years after modern civilization has been destroyed, Joel, a hardened survivor, is hired to smuggle Ellie, a 14-year-old girl, out of an oppressive quarantine zone.",
            posterPath = "/uKvVjHNqB5VmOrdxqAt2F7J78ED.jpg",
            backdropPath = "/uDgy6hyPd82kOHh6I95FLtLnj6p.jpg",
            voteAverage = 8.6,
            firstAirDate = "2023-01-15",
            mediaType = "tv",
            genreIds = listOf(18, 28)
        )
    )

    fun buildFallbackDetails(id: Int, mediaType: String): TmdbDetailsDto {
        val all = movies + tvShows
        val found = all.find { it.id == id } ?: movies.first()
        val isTv = mediaType == "tv" || found.resolvedMediaType == "tv"
        return TmdbDetailsDto(
            id = found.id,
            title = found.title,
            name = found.name,
            overview = found.overview,
            posterPath = found.posterPath,
            backdropPath = found.backdropPath,
            voteAverage = found.voteAverage,
            releaseDate = found.releaseDate,
            firstAirDate = found.firstAirDate,
            runtime = if (isTv) 52 else 155,
            numberOfSeasons = if (isTv) 3 else null,
            genres = genres.filter { found.genreIds?.contains(it.id) == true }.ifEmpty { listOf(genres[0], genres[1]) },
            seasons = if (isTv) listOf(
                SeasonDto(101, 1, "Season 1", 8, found.posterPath, "2023-01-15"),
                SeasonDto(102, 2, "Season 2", 8, found.posterPath, "2024-03-10"),
                SeasonDto(103, 3, "Season 3", 6, found.posterPath, "2025-05-01")
            ) else emptyList(),
            credits = CreditsDto(
                cast = listOf(
                    CastDto(1, "Cillian Murphy", "Lead Protagonist", "/dm6V24NjjvjMiCtbMkc8Y2WPm2e.jpg"),
                    CastDto(2, "Zendaya", "Co-Star", "/3WdOloHpjtjL96uVOhFRRCcYSwq.jpg"),
                    CastDto(3, "Bryan Cranston", "Mastermind", "/7Jahy5LZX2Fo8fGJltMreAI49hC.jpg"),
                    CastDto(4, "Rebecca Ferguson", "Operative", "/lJloTOheuQSirSLXNA3JHsrMNfH.jpg"),
                    CastDto(5, "Pedro Pascal", "Commander", "/9VYK7oxcqhjd5LAH6ZFJ3XzOlID.jpg")
                )
            ),
            recommendations = TmdbPageResponse(results = all.filter { it.id != found.id }.shuffled())
        )
    }

    fun buildFallbackSeason(seasonNumber: Int): SeasonDetailsDto {
        return SeasonDetailsDto(
            id = 500 + seasonNumber,
            seasonNumber = seasonNumber,
            name = "Season $seasonNumber",
            episodes = (1..6).map { ep ->
                EpisodeDto(
                    id = seasonNumber * 100 + ep,
                    episodeNumber = ep,
                    seasonNumber = seasonNumber,
                    name = "Episode $ep: The Heist Protocol Part $ep",
                    overview = "Tensions rise in Season $seasonNumber Episode $ep as the crew prepares for the high-stakes operation across the city grid.",
                    stillPath = "/56v2KjBlU4XaOv9rVYEQypROD7P.jpg",
                    voteAverage = 8.3 + (ep * 0.1),
                    runtime = 48 + ep
                )
            }
        )
    }
}