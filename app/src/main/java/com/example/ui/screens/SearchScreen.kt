package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.RssFeed
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ArticleWithFeed
import com.example.data.local.FeedWithCount
import com.example.data.model.FeedLayoutMode
import com.example.data.model.SearchStatusFilter
import com.example.data.model.SearchTimeFilter
import com.example.ui.components.AdaptiveArticlesStream
import com.example.ui.components.FeedAvatarIcon
import com.example.ui.components.SeamlessSearchTopBar
import com.example.ui.viewmodel.SearchFilterState

@Composable
fun SearchScreen(
    searchState: SearchFilterState,
    results: List<ArticleWithFeed>,
    feeds: List<FeedWithCount> = emptyList(),
    lists: List<String> = emptyList(),
    layoutMode: FeedLayoutMode,
    translatingIds: Set<Long>,
    showTranslateButton: Boolean = true,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onResetFilters: () -> Unit,
    onStatusFilterChanged: (SearchStatusFilter) -> Unit,
    onTimeFilterChanged: (SearchTimeFilter) -> Unit,
    onListFilterChanged: (String?) -> Unit = {},
    onToggleFeedSelection: (Long) -> Unit = {},
    onToggleFeedExclusion: (Long) -> Unit = {},
    onClearFeedFilters: () -> Unit = {},
    onOpenArticle: (Long) -> Unit,
    onTranslateTitle: (ArticleWithFeed) -> Unit,
    onToggleRead: (ArticleWithFeed) -> Unit,
    onToggleSave: (ArticleWithFeed) -> Unit,
    onShare: (ArticleWithFeed) -> Unit
) {
    BackHandler(onBack = onBack)

    var showFilterSheet by remember { mutableStateOf(false) }
    val activeFilterCount = remember(searchState) { searchState.activeFilterCount() }

    Column(modifier = Modifier.fillMaxSize()) {
        SeamlessSearchTopBar(
            query = searchState.query,
            onQueryChange = onQueryChange,
            onClose = onBack,
            inputTestTag = "input_search_query",
            backButtonTestTag = "btn_search_back",
            clearButtonTestTag = "btn_clear_search",
            onOpenFilters = { showFilterSheet = true },
            activeFilterCount = activeFilterCount
        )

        if (results.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.empty_search_results),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            AdaptiveArticlesStream(
                articles = results,
                layoutMode = layoutMode,
                translatingIds = translatingIds,
                onOpenArticle = onOpenArticle,
                onTranslateTitle = onTranslateTitle,
                onToggleRead = onToggleRead,
                onSearchRelated = { post ->
                    val seed = post.article.title.split(" ")
                        .firstOrNull { w -> w.length > 4 }
                        .orEmpty()
                    if (seed.isNotEmpty()) onQueryChange(seed)
                },
                onToggleSave = onToggleSave,
                onShare = onShare,
                showTranslateButton = showTranslateButton,
                bottomContentPadding = 24.dp
            )
        }
    }

    if (showFilterSheet) {
        SearchFilterSheet(
            searchState = searchState,
            feeds = feeds,
            lists = lists,
            onDismiss = { showFilterSheet = false },
            onResetFilters = onResetFilters,
            onStatusFilterChanged = onStatusFilterChanged,
            onTimeFilterChanged = onTimeFilterChanged,
            onListFilterChanged = onListFilterChanged,
            onToggleFeedSelection = onToggleFeedSelection,
            onToggleFeedExclusion = onToggleFeedExclusion,
            onClearFeedFilters = onClearFeedFilters
        )
    }
}

internal fun SearchFilterState.activeFilterCount(): Int {
    var count = 0
    if (filterUnread) count++
    if (filterRead) count++
    if (filterSaved) count++
    if (timeFilter != SearchTimeFilter.ANY) count++
    if (selectedListName != null) count++
    return count + selectedFeedIds.size + excludedFeedIds.size
}

internal fun List<ArticleWithFeed>.filterBySearchState(state: SearchFilterState): List<ArticleWithFeed> {
    if (state.isAllSelected) return this
    return filter { item ->
        val a = item.article
        val hasReadUnread = state.filterUnread || state.filterRead
        val matchesRead = when {
            !hasReadUnread -> true
            state.filterUnread && state.filterRead -> true
            state.filterUnread -> !a.isRead
            else -> a.isRead
        }
        if (!matchesRead) return@filter false
        if (state.filterSaved && !a.isSaved) return@filter false
        if (state.selectedFeedIds.isNotEmpty() && a.feedId !in state.selectedFeedIds) return@filter false
        if (state.excludedFeedIds.isNotEmpty() && a.feedId in state.excludedFeedIds) return@filter false
        if (state.selectedListName != null &&
            !item.feedGroupName.equals(state.selectedListName, ignoreCase = true)
        ) return@filter false
        if (!state.matchesTime(a.publishedAt)) return@filter false
        true
    }
}

private enum class FilterMenu { TYPE, FEEDS, LISTS, TIME }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SearchFilterSheet(
    searchState: SearchFilterState,
    feeds: List<FeedWithCount>,
    lists: List<String>,
    onDismiss: () -> Unit,
    onResetFilters: () -> Unit,
    onStatusFilterChanged: (SearchStatusFilter) -> Unit,
    onTimeFilterChanged: (SearchTimeFilter) -> Unit,
    onListFilterChanged: (String?) -> Unit,
    onToggleFeedSelection: (Long) -> Unit,
    onToggleFeedExclusion: (Long) -> Unit,
    onClearFeedFilters: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeMenu by remember { mutableStateOf<FilterMenu?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.search_filter_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                FilterCountBadge(count = searchState.activeFilterCount())
                TextButton(onClick = onResetFilters) {
                    Text(text = stringResource(R.string.search_filter_reset))
                }
            }

            HorizontalDivider()

            FilterEntryRow(
                icon = Icons.Outlined.Tune,
                title = stringResource(R.string.search_filter_type),
                summary = stringResource(
                    when (searchState.statusFilter) {
                        SearchStatusFilter.ALL -> R.string.filter_all
                        SearchStatusFilter.UNREAD -> R.string.filter_unread
                        SearchStatusFilter.READ -> R.string.filter_read
                        SearchStatusFilter.SAVED -> R.string.filter_saved
                    }
                ),
                count = if (searchState.statusFilter == SearchStatusFilter.ALL) 0 else 1,
                expanded = activeMenu == FilterMenu.TYPE,
                onClick = {
                    activeMenu = if (activeMenu == FilterMenu.TYPE) null else FilterMenu.TYPE
                },
                onDismiss = { activeMenu = null }
            ) {
                StatusMenuItem(
                    label = stringResource(R.string.filter_all),
                    selected = searchState.statusFilter == SearchStatusFilter.ALL,
                    onClick = { onStatusFilterChanged(SearchStatusFilter.ALL) }
                )
                StatusMenuItem(
                    label = stringResource(R.string.filter_unread),
                    selected = searchState.statusFilter == SearchStatusFilter.UNREAD,
                    onClick = { onStatusFilterChanged(SearchStatusFilter.UNREAD) }
                )
                StatusMenuItem(
                    label = stringResource(R.string.filter_read),
                    selected = searchState.statusFilter == SearchStatusFilter.READ,
                    onClick = { onStatusFilterChanged(SearchStatusFilter.READ) }
                )
                StatusMenuItem(
                    label = stringResource(R.string.filter_saved),
                    selected = searchState.statusFilter == SearchStatusFilter.SAVED,
                    onClick = { onStatusFilterChanged(SearchStatusFilter.SAVED) }
                )
            }

            HorizontalDivider()

            val feedSummary = when {
                searchState.selectedFeedIds.isNotEmpty() ->
                    stringResource(R.string.search_filter_selected_count, searchState.selectedFeedIds.size)
                searchState.excludedFeedIds.isNotEmpty() ->
                    stringResource(R.string.search_filter_selected_count, searchState.excludedFeedIds.size)
                else -> stringResource(R.string.search_filter_all_feeds)
            }
            FilterEntryRow(
                icon = Icons.Outlined.RssFeed,
                title = stringResource(R.string.search_filter_feeds),
                summary = feedSummary,
                count = searchState.selectedFeedIds.size + searchState.excludedFeedIds.size,
                expanded = activeMenu == FilterMenu.FEEDS,
                onClick = {
                    activeMenu = if (activeMenu == FilterMenu.FEEDS) null else FilterMenu.FEEDS
                },
                onDismiss = { activeMenu = null }
            ) {
                if (feeds.isEmpty()) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.empty_feed_filters),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        onClick = {}
                    )
                } else {
                    feeds.forEach { feedWithCount ->
                        val feed = feedWithCount.feed
                        val isSelected = feed.id in searchState.selectedFeedIds
                        val isExcluded = feed.id in searchState.excludedFeedIds
                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    FeedAvatarIcon(
                                        iconUrl = feed.iconUrl,
                                        feedTitle = feed.title,
                                        size = 22.dp
                                    )
                                    Text(
                                        text = feed.title,
                                        maxLines = 1,
                                        color = if (isExcluded) MaterialTheme.colorScheme.error
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            },
                            trailingIcon = when {
                                isExcluded -> {
                                    {
                                        Icon(
                                            imageVector = Icons.Outlined.Block,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                                isSelected -> {
                                    {
                                        Icon(
                                            imageVector = Icons.Outlined.CheckCircle,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                else -> null
                            },
                            onClick = {
                                when {
                                    isSelected -> onToggleFeedExclusion(feed.id)
                                    isExcluded -> onToggleFeedExclusion(feed.id)
                                    else -> onToggleFeedSelection(feed.id)
                                }
                            },
                            modifier = Modifier.testTag("search_feed_filter_${feed.id}")
                        )
                    }
                }
            }

            HorizontalDivider()

            FilterEntryRow(
                icon = Icons.Outlined.Folder,
                title = stringResource(R.string.search_filter_lists),
                summary = searchState.selectedListName
                    ?: stringResource(R.string.search_filter_all_lists),
                count = if (searchState.selectedListName != null) 1 else 0,
                expanded = activeMenu == FilterMenu.LISTS,
                onClick = {
                    activeMenu = if (activeMenu == FilterMenu.LISTS) null else FilterMenu.LISTS
                },
                onDismiss = { activeMenu = null }
            ) {
                StatusMenuItem(
                    label = stringResource(R.string.search_filter_all_lists),
                    selected = searchState.selectedListName == null,
                    onClick = { onListFilterChanged(null) }
                )
                lists.forEach { listName ->
                    StatusMenuItem(
                        label = listName,
                        selected = searchState.selectedListName == listName,
                        onClick = { onListFilterChanged(listName) }
                    )
                }
            }

            HorizontalDivider()

            FilterEntryRow(
                icon = Icons.Outlined.Schedule,
                title = stringResource(R.string.search_filter_time),
                summary = stringResource(
                    when (searchState.timeFilter) {
                        SearchTimeFilter.ANY -> R.string.search_time_any
                        SearchTimeFilter.PAST_HOUR -> R.string.search_time_past_hour
                        SearchTimeFilter.TODAY -> R.string.search_time_today
                        SearchTimeFilter.THIS_WEEK -> R.string.search_time_this_week
                        SearchTimeFilter.THIS_MONTH -> R.string.search_time_this_month
                    }
                ),
                count = if (searchState.timeFilter == SearchTimeFilter.ANY) 0 else 1,
                expanded = activeMenu == FilterMenu.TIME,
                onClick = {
                    activeMenu = if (activeMenu == FilterMenu.TIME) null else FilterMenu.TIME
                },
                onDismiss = { activeMenu = null }
            ) {
                StatusMenuItem(
                    label = stringResource(R.string.search_time_any),
                    selected = searchState.timeFilter == SearchTimeFilter.ANY,
                    onClick = { onTimeFilterChanged(SearchTimeFilter.ANY) }
                )
                StatusMenuItem(
                    label = stringResource(R.string.search_time_past_hour),
                    selected = searchState.timeFilter == SearchTimeFilter.PAST_HOUR,
                    onClick = { onTimeFilterChanged(SearchTimeFilter.PAST_HOUR) }
                )
                StatusMenuItem(
                    label = stringResource(R.string.search_time_today),
                    selected = searchState.timeFilter == SearchTimeFilter.TODAY,
                    onClick = { onTimeFilterChanged(SearchTimeFilter.TODAY) }
                )
                StatusMenuItem(
                    label = stringResource(R.string.search_time_this_week),
                    selected = searchState.timeFilter == SearchTimeFilter.THIS_WEEK,
                    onClick = { onTimeFilterChanged(SearchTimeFilter.THIS_WEEK) }
                )
                StatusMenuItem(
                    label = stringResource(R.string.search_time_this_month),
                    selected = searchState.timeFilter == SearchTimeFilter.THIS_MONTH,
                    onClick = { onTimeFilterChanged(SearchTimeFilter.THIS_MONTH) }
                )
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Text(text = stringResource(R.string.search_filter_done))
            }
        }
    }
}

@Composable
private fun FilterEntryRow(
    icon: ImageVector,
    title: String,
    summary: String,
    count: Int,
    expanded: Boolean,
    onClick: () -> Unit,
    onDismiss: () -> Unit,
    menuContent: @Composable ColumnScope.() -> Unit
) {
    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            FilterCountBadge(count = count)
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = onDismiss,
            modifier = Modifier.widthIn(min = 240.dp, max = 340.dp)
        ) {
            menuContent()
        }
    }
}

@Composable
private fun FilterCountBadge(count: Int) {
    if (count <= 0) return
    Box(
        modifier = Modifier
            .padding(horizontal = 6.dp)
            .size(22.dp)
            .background(MaterialTheme.colorScheme.error, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onError
        )
    }
}

@Composable
private fun StatusMenuItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        text = {
            Text(
                text = label,
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            )
        },
        trailingIcon = if (selected) {
            {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        } else null,
        onClick = onClick
    )
}
