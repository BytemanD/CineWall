package com.cinewall.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.cinewall.app.model.MediaItem
import com.cinewall.app.model.MediaType
import com.cinewall.app.model.PlaybackProgress
import com.cinewall.app.repository.ConfigRepository
import com.cinewall.app.repository.MediaRepository
import com.cinewall.app.scanner.TvShowMatcher
import com.cinewall.app.ui.components.EmptyLibraryState
import com.cinewall.app.ui.components.HeroCarousel
import com.cinewall.app.ui.components.MediaShelf
import com.cinewall.app.ui.components.TitleText
import com.cinewall.app.ui.viewmodels.HomeViewModel
import com.cinewall.app.utils.aggregateForDisplay
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    repository: MediaRepository,
    configRepository: ConfigRepository,
    onOpenDetail: (MediaItem) -> Unit,
    onPlay: (MediaItem) -> Unit,
    onNavigateToSetting: () -> Unit,
    onNavigateToLibrary: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = HomeViewModel(configRepository),
) {
    val autoScrollDelay by viewModel.autoScrollDelay.collectAsStateWithLifecycle(5000)

    val scope = rememberCoroutineScope()
    var scanning by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }

    val allItems by repository.getAllMedia().collectAsState(initial = emptyList())
    val movieItems by repository.getMediaByType(MediaType.MOVIE).collectAsState(initial = emptyList())
    val showItems by repository.getMediaByType(MediaType.TV_SHOW).collectAsState(initial = emptyList())
    // 剧集按剧名聚合成单张卡片，每一集不再各占一个位置
    val all = remember(allItems) { allItems.aggregateForDisplay() }
    val movies = remember(movieItems) { movieItems.aggregateForDisplay() }
    val shows = remember(showItems) { showItems.aggregateForDisplay() }
    val folders by remember { mutableStateOf(repository.loadScanFolders()) }

    // 播放进度变化时刷新“最近播放”
    val playbackTick by repository.observePlaybackChanges().collectAsState(initial = 0L)
    // 展示卡片 id -> 播放进度；剧集进度取该剧所有子集的平均值
    val recentPlayback: Map<String, PlaybackProgress> =
        remember(all, allItems, playbackTick) {
            val progressByCard = mutableMapOf<String, PlaybackProgress>()

            // 电影：卡片 id 就是媒体 id
            all.filter { it.mediaType == MediaType.MOVIE }.forEach { movie ->
                val progress = repository.loadPlaybackProgress(movie.id)
                if (progress.hasPlayed) progressByCard[movie.id] = progress
            }

            // 剧集：数据库里一集一条，卡片 id 来自真实首集，用首集的剧名做 key；
            // 不能再用 showTitle(card.fileName)，它会对已去掉季集标记的剧名再截断一次。
            val episodeTitleById =
                allItems.filter { it.mediaType == MediaType.TV_SHOW }
                    .associate { it.id to TvShowMatcher.showTitle(it.fileName) }
            val showCardByTitle =
                all.filter { it.mediaType == MediaType.TV_SHOW }
                    .mapNotNull { card ->
                        val title = episodeTitleById[card.id] ?: return@mapNotNull null
                        title to card
                    }
                    .toMap()
            // 剧集：整部剧的进度按所有子集平均计算，而不是只用最后播放的那一集。
            val episodesByTitle =
                allItems.filter { it.mediaType == MediaType.TV_SHOW }
                    .groupBy { TvShowMatcher.showTitle(it.fileName) }
            episodesByTitle.forEach { (title, episodes) ->
                val card = showCardByTitle[title] ?: return@forEach
                val progresses = episodes.map { repository.loadPlaybackProgress(it.id) }
                if (progresses.none { it.hasPlayed }) return@forEach
                val totalFraction =
                    progresses.sumOf { progress ->
                        when {
                            progress.completed -> 1.0
                            progress.durationMs > 0L -> progress.fraction.toDouble()
                            else -> 0.0
                        }
                    }.toFloat()
                progressByCard[card.id] =
                    PlaybackProgress(
                        lastPlayedAt = progresses.maxOf { it.lastPlayedAt },
                        completed = progresses.all { it.completed },
                        aggregateFraction = (totalFraction / episodes.size).coerceIn(0f, 1f),
                    )
            }
            progressByCard
        }

    val recentlyPlayed =
        remember(all, recentPlayback) {
            val byId = all.associateBy { it.id }
            recentPlayback.entries
                .sortedByDescending { it.value.lastPlayedAt }
                .mapNotNull { byId[it.key] }
        }

    Box(
        modifier =
            modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(
                horizontal = 24.dp,
            ),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (all.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyLibraryState(
                        hasFolders = folders.isNotEmpty(),
                        onAddFolder = onNavigateToSetting,
                        onScan = {
                            scanning = true
                            scope.launch {
                                val result = repository.scanFolders()
                                status = "扫描完成：${result.totalFound} 部"
                                scanning = false
                            }
                        },
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                ) {
                    val hero =
                        (
                            all.filter { it.backdropPath.isNotBlank() || it.posterPath.isNotBlank() }
                                .ifEmpty { all }
                        ).take(8)
                    HeroCarousel(
                        items = hero,
                        onPlay = onPlay,
                        onDetails = onOpenDetail,
                        autoScrollDelay = autoScrollDelay,
                    )
                    Spacer(Modifier.height(28.dp))
                    MediaShelf(
                        title = "最近播放",
                        items = recentlyPlayed,
                        onOpen = onOpenDetail,
                        progressFor = { item -> recentPlayback[item.id] },
                    )
                    Spacer(Modifier.height(22.dp))
                    if (movies.isNotEmpty()) {
                        MediaShelf(
                            title = "电影",
                            items = movies.take(14),
                            onOpen = onOpenDetail,
                            onSeeAll = { onNavigateToLibrary("movies") },
                        )
                        Spacer(Modifier.height(22.dp))
                    }
                    if (shows.isNotEmpty()) {
                        MediaShelf(
                            title = "剧集",
                            items = shows.take(14),
                            onOpen = onOpenDetail,
                            onSeeAll = { onNavigateToLibrary("shows") },
                        )
                    }
                    Spacer(Modifier.height(48.dp))
                }
            }
        }

        if (status.isNotBlank()) {
            Text(
                text = status,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier =
                    Modifier.align(Alignment.BottomStart).padding(start = 48.dp, bottom = 8.dp)
                        .fillMaxWidth(),
            )
        }
    }
}
