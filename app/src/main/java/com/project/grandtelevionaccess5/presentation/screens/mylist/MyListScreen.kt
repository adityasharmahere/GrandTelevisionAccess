package com.project.grandtelevionaccess5.presentation.screens.mylist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import com.project.grandtelevionaccess5.data.local.ProfileEntity
import com.project.grandtelevionaccess5.data.local.WatchlistEntity
import com.project.grandtelevionaccess5.data.remote.TmdbMediaDto
import com.project.grandtelevionaccess5.presentation.components.*
import com.project.grandtelevionaccess5.presentation.theme.*
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun MyListScreen(
    activeProfile: ProfileEntity?,
    watchlist: List<WatchlistEntity>,
    onMediaClick: (Int, String) -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateSearch: () -> Unit,
    onSwitchProfile: () -> Unit,
    showTopNav: Boolean = true,
    externalNavHazeState: HazeState? = null,
    externalNavFocusRequester: FocusRequester? = null,
    externalContentFocusRequester: FocusRequester? = null
) {
    val internalNavHazeState = rememberHazeState()
    val navHazeState = externalNavHazeState ?: internalNavHazeState
    val bgHazeState = rememberHazeState()
    val internalNavFocusRequester = remember { FocusRequester() }
    val navFocusRequester = externalNavFocusRequester ?: internalNavFocusRequester
    val internalContentFocus = remember { FocusRequester() }
    val contentFocus = externalContentFocusRequester ?: internalContentFocus

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GtaBlack)
    ) {
        AmbientAuroraBackdrop(
            modifier = Modifier.hazeSource(state = bgHazeState),
            primaryOrb = GtaGold,
            secondaryOrb = GtaViolet,
            tertiaryOrb = GtaCyan
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = navHazeState)
                .padding(top = 92.dp, start = 44.dp, end = 44.dp)
        ) {
            GlassSectionTitle(
                title = "${activeProfile?.name ?: "Your"}'s Personal Watchlist",
                subtitle = "Saved locally to this profile • ${watchlist.size} curated titles",
                badge = "VIP COLLECTION"
            )

            Spacer(modifier = Modifier.height(6.dp))

            if (watchlist.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .liquidGlassSurface(
                                hazeState = bgHazeState,
                                shape = RoundedCornerShape(28.dp),
                                accentColor = GtaGold,
                                cornerRadius = 28.dp
                            )
                            .padding(horizontal = 44.dp, vertical = 36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkAdd,
                            contentDescription = null,
                            tint = GtaGold,
                            modifier = Modifier.size(46.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Your Watchlist is Empty",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = GtaTextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Open any Movie or Series and select 'Watchlist'",
                            fontSize = 14.sp,
                            color = GtaTextSecondary
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                        LiquidGlassPillButton(
                            text = "Browse Home Catalog",
                            leadingIcon = Icons.Rounded.Explore,
                            hazeState = bgHazeState,
                            isPrimary = true,
                            modifier = Modifier
                                .focusRequester(contentFocus)
                                .focusProperties { up = navFocusRequester },
                            onClick = onNavigateHome
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 176.dp),
                    contentPadding = PaddingValues(bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(watchlist.size) { idx ->
                        val item = watchlist[idx]
                        TvMediaPosterCard(
                            media = TmdbMediaDto(
                                id = item.mediaId,
                                title = item.title,
                                posterPath = item.posterUrl,
                                backdropPath = item.backdropUrl,
                                voteAverage = item.voteAverage,
                                releaseDate = item.releaseYear,
                                mediaType = item.mediaType
                            ),
                            modifier = if (idx == 0) {
                                Modifier
                                    .focusRequester(contentFocus)
                                    .focusProperties { up = navFocusRequester }
                            } else Modifier,
                            onClick = { onMediaClick(item.mediaId, item.mediaType) }
                        )
                    }
                }
            }
        }

        if (showTopNav) {
            TvTopNavigationBar(
                activeTab = "mylist",
                activeProfile = activeProfile,
                hazeState = navHazeState,
                navFocusRequester = navFocusRequester,
                downFocusRequester = contentFocus,
                onNavigateHome = onNavigateHome,
                onNavigateSearch = onNavigateSearch,
                onNavigateMyList = {},
                onSwitchProfile = onSwitchProfile,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}
