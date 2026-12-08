package com.project.grandtelevionaccess5.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.project.grandtelevionaccess5.data.local.*
import com.project.grandtelevionaccess5.data.remote.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class GtaViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = GtaDatabase.getInstance(application).gtaDao()
    private val repository = TmdbRepository()

    val profiles: StateFlow<List<ProfileEntity>> = dao.getAllProfiles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeProfile = MutableStateFlow<ProfileEntity?>(null)
    val activeProfile: StateFlow<ProfileEntity?> = _activeProfile.asStateFlow()

    val activeWatchlist: StateFlow<List<WatchlistEntity>> = _activeProfile
        .flatMapLatest { profile ->
            if (profile == null) flowOf(emptyList())
            else dao.getWatchlistForProfile(profile.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeContinueWatching: StateFlow<List<WatchProgressEntity>> = _activeProfile
        .flatMapLatest { profile ->
            if (profile == null) flowOf(emptyList())
            else dao.getContinueWatchingForProfile(profile.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _homeFeed = MutableStateFlow<HomeFeedData?>(null)
    val homeFeed: StateFlow<HomeFeedData?> = _homeFeed.asStateFlow()

    private val _isHomeLoading = MutableStateFlow(true)
    val isHomeLoading: StateFlow<Boolean> = _isHomeLoading.asStateFlow()

    // Discovery / Search State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedMediaType = MutableStateFlow("all")
    val selectedMediaType: StateFlow<String> = _selectedMediaType.asStateFlow()

    private val _selectedGenreId = MutableStateFlow<Int?>(null)
    val selectedGenreId: StateFlow<Int?> = _selectedGenreId.asStateFlow()

    private val _selectedMinRating = MutableStateFlow(0.0)
    val selectedMinRating: StateFlow<Double> = _selectedMinRating.asStateFlow()

    private val _selectedSortBy = MutableStateFlow("popularity.desc")
    val selectedSortBy: StateFlow<String> = _selectedSortBy.asStateFlow()

    private val _searchResults = MutableStateFlow<List<TmdbMediaDto>>(emptyList())
    val searchResults: StateFlow<List<TmdbMediaDto>> = _searchResults.asStateFlow()

    private val _isSearchLoading = MutableStateFlow(false)
    val isSearchLoading: StateFlow<Boolean> = _isSearchLoading.asStateFlow()

    // Details Screen State
    private val _currentDetails = MutableStateFlow<TmdbDetailsDto?>(null)
    val currentDetails: StateFlow<TmdbDetailsDto?> = _currentDetails.asStateFlow()

    private val _currentSeasonEpisodes = MutableStateFlow<List<EpisodeDto>>(emptyList())
    val currentSeasonEpisodes: StateFlow<List<EpisodeDto>> = _currentSeasonEpisodes.asStateFlow()

    private val _selectedSeasonNumber = MutableStateFlow(1)
    val selectedSeasonNumber: StateFlow<Int> = _selectedSeasonNumber.asStateFlow()

    private val _isDetailsLoading = MutableStateFlow(false)
    val isDetailsLoading: StateFlow<Boolean> = _isDetailsLoading.asStateFlow()

    init {
        seedDefaultProfilesIfNeeded()
        refreshHomeFeed()
        executeSearch()
    }

    private fun seedDefaultProfilesIfNeeded() {
        viewModelScope.launch {
            if (dao.getProfileCount() == 0) {
                dao.insertProfile(ProfileEntity(name = "Michael", avatarColorHex = "#3B82F6", tagline = "Cinema Connoisseur"))
                dao.insertProfile(ProfileEntity(name = "Franklin", avatarColorHex = "#4CAF50", tagline = "Action & Sci-Fi"))
                dao.insertProfile(ProfileEntity(name = "Trevor", avatarColorHex = "#F97316", tagline = "Chaos & Thrillers"))
            }
        }
    }

    fun selectProfile(profile: ProfileEntity) {
        _activeProfile.value = profile
    }

    fun createProfile(name: String, colorHex: String, tagline: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            dao.insertProfile(
                ProfileEntity(
                    name = name.trim(),
                    avatarColorHex = colorHex,
                    tagline = tagline.ifBlank { "VIP Viewer" }
                )
            )
        }
    }

    fun deleteProfile(profile: ProfileEntity) {
        viewModelScope.launch {
            if (profiles.value.size > 1) {
                dao.deleteProfile(profile)
                if (_activeProfile.value?.id == profile.id) {
                    _activeProfile.value = null
                }
            }
        }
    }

    fun refreshHomeFeed() {
        viewModelScope.launch {
            _isHomeLoading.value = true
            _homeFeed.value = repository.loadHomeFeed()
            _isHomeLoading.value = false
        }
    }

    fun loadDetails(mediaId: Int, mediaType: String) {
        viewModelScope.launch {
            _isDetailsLoading.value = true
            val details = repository.getMediaDetails(mediaId, mediaType)
            _currentDetails.value = details
            if (mediaType == "tv") {
                val firstSeason = details.seasons?.firstOrNull { it.seasonNumber > 0 }?.seasonNumber ?: 1
                loadSeasonEpisodes(mediaId, firstSeason)
            } else {
                _currentSeasonEpisodes.value = emptyList()
            }
            _isDetailsLoading.value = false
        }
    }

    fun loadSeasonEpisodes(tvId: Int, seasonNumber: Int) {
        viewModelScope.launch {
            _selectedSeasonNumber.value = seasonNumber
            val seasonDetails = repository.getSeasonEpisodes(tvId, seasonNumber)
            _currentSeasonEpisodes.value = seasonDetails.episodes
        }
    }

    fun toggleWatchlist(details: TmdbDetailsDto, mediaType: String) {
        val profile = _activeProfile.value ?: return
        viewModelScope.launch {
            val exists = activeWatchlist.value.any { it.mediaId == details.id && it.mediaType == mediaType }
            if (exists) {
                dao.removeFromWatchlist(profile.id, details.id, mediaType)
            } else {
                dao.addToWatchlist(
                    WatchlistEntity(
                        profileId = profile.id,
                        mediaId = details.id,
                        mediaType = mediaType,
                        title = details.displayTitle,
                        posterUrl = details.fullPosterUrl,
                        backdropUrl = details.fullBackdropUrl,
                        voteAverage = details.voteAverage,
                        releaseYear = details.displayDate.take(4)
                    )
                )
            }
        }
    }

    fun savePlaybackProgress(
        mediaId: Int,
        mediaType: String,
        title: String,
        subtitle: String,
        posterUrl: String,
        backdropUrl: String,
        positionMs: Long,
        durationMs: Long
    ) {
        val profile = _activeProfile.value ?: return
        if (durationMs <= 0L) return
        viewModelScope.launch {
            dao.saveWatchProgress(
                WatchProgressEntity(
                    profileId = profile.id,
                    mediaId = mediaId,
                    mediaType = mediaType,
                    title = title,
                    subtitle = subtitle,
                    posterUrl = posterUrl,
                    backdropUrl = backdropUrl,
                    positionMs = positionMs,
                    durationMs = durationMs
                )
            )
        }
    }

    fun updateSearchQuery(q: String) {
        _searchQuery.value = q
        executeSearch()
    }

    fun updateMediaTypeFilter(type: String) {
        _selectedMediaType.value = type
        executeSearch()
    }

    fun updateGenreFilter(genreId: Int?) {
        _selectedGenreId.value = genreId
        executeSearch()
    }

    fun updateMinRatingFilter(rating: Double) {
        _selectedMinRating.value = rating
        executeSearch()
    }

    fun updateSortBy(sort: String) {
        _selectedSortBy.value = sort
        executeSearch()
    }

    fun executeSearch() {
        viewModelScope.launch {
            _isSearchLoading.value = true
            _searchResults.value = repository.searchAndFilter(
                query = _searchQuery.value,
                mediaTypeFilter = _selectedMediaType.value,
                genreId = _selectedGenreId.value,
                minRating = _selectedMinRating.value,
                sortBy = _selectedSortBy.value
            )
            _isSearchLoading.value = false
        }
    }
}