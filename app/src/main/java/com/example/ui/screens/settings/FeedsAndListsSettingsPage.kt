package com.example.ui.screens.settings

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DragIndicator
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.RssFeed
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.local.CustomListEntity
import com.example.data.local.FeedEntity
import com.example.data.local.FeedWithCount
import com.example.data.model.ReaderAiMode
import com.example.ui.components.AddFeedDialog
import com.example.ui.components.CustomListDialog
import com.example.ui.components.DeleteCustomListDialog
import com.example.ui.components.EditFeedDialog
import com.example.ui.components.FeedAvatarIcon
import kotlinx.coroutines.launch
import java.util.Collections

enum class FeedsAndListsViewMode {
    FEEDS_ONLY,
    LISTS_ONLY,
    SETTINGS_TABS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedsAndListsSettingsPage(
    feeds: List<FeedWithCount>,
    customLists: List<CustomListEntity>,
    canSummarize: Boolean = false,
    viewMode: FeedsAndListsViewMode = FeedsAndListsViewMode.SETTINGS_TABS,
    initialViewingAllFeeds: Boolean = false,
    resetSignal: Int = 0,
    initialFeedSortMode: com.example.data.model.SortMode = com.example.data.model.SortMode.AZ,
    initialListSortMode: com.example.data.model.SortMode = com.example.data.model.SortMode.AZ,
    onFeedSortModeChanged: (com.example.data.model.SortMode) -> Unit = {},
    onListSortModeChanged: (com.example.data.model.SortMode) -> Unit = {},
    onCreateCustomList: (
        String,
        Boolean,
        Boolean,
        String,
        Boolean,
        Boolean,
        Boolean,
        List<Long>,
        Boolean,
        Boolean,
        (String) -> Unit
    ) -> Unit,
    onRenameCustomList: (CustomListEntity, String, Boolean, Boolean) -> Unit,
    onDeleteCustomList: (CustomListEntity, Boolean) -> Unit,
    onToggleCustomListPinned: (CustomListEntity) -> Unit = {},
    onToggleCustomListNotify: (CustomListEntity) -> Unit = {},
    onReorderCustomLists: (List<Long>) -> Unit = {},
    onEditFeed: (FeedEntity, String, String, Boolean, ReaderAiMode, Boolean, Boolean, Boolean) -> Unit,
    onToggleFeedPinned: (FeedEntity) -> Unit = {},
    onToggleFeedNotify: (FeedEntity) -> Unit = {},
    onReorderFeeds: (List<Long>) -> Unit = {},
    onDeleteFeed: (FeedEntity) -> Unit,
    onMoveFeedToList: (Long, String) -> Unit = { _, _ -> },
    useManualFeedOrder: Boolean = false,
    useManualListOrder: Boolean = false,
    onToggleManualFeedOrder: (Boolean) -> Unit = {},
    onToggleManualListOrder: (Boolean) -> Unit = {},
    onAddFeed: (
        url: String,
        listName: String,
        autoTranslate: Boolean,
        defaultReaderMode: ReaderAiMode,
        notifyEnabled: Boolean,
        includeKeywords: String,
        filterMatchTitle: Boolean,
        filterMatchContent: Boolean,
        onSuccess: () -> Unit
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    onEmitMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    var selectedListId by rememberSaveable { mutableStateOf<Long?>(null) }
    var expandedListIds by rememberSaveable { mutableStateOf<Set<Long>>(emptySet()) }
    var viewingUngrouped by rememberSaveable { mutableStateOf(false) }
    var selectedSettingsTab by rememberSaveable { mutableIntStateOf(if (initialViewingAllFeeds) 0 else 0) }
    var isFeedsSearchActive by rememberSaveable { mutableStateOf(false) }
    var feedsSearchQuery by rememberSaveable { mutableStateOf("") }
    var isListsSearchActive by rememberSaveable { mutableStateOf(false) }
    var listsSearchQuery by rememberSaveable { mutableStateOf("") }
    var showAddFeedDialog by remember { mutableStateOf(false) }

    LaunchedEffect(resetSignal) {
        if (resetSignal > 0) {
            selectedListId = null
            viewingUngrouped = false
            selectedSettingsTab = 0
            isFeedsSearchActive = false
            feedsSearchQuery = ""
            isListsSearchActive = false
            listsSearchQuery = ""
        }
    }

    var showCreateListDialog by remember { mutableStateOf(false) }
    var renamingList by remember { mutableStateOf<CustomListEntity?>(null) }
    var deletingList by remember { mutableStateOf<CustomListEntity?>(null) }
    var editingFeed by remember { mutableStateOf<FeedEntity?>(null) }
    var feedToDeleteConfirm by remember { mutableStateOf<FeedEntity?>(null) }

    val clipboardManager = LocalClipboardManager.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()
    val copiedMessage = stringResource(R.string.copied_feed_url)

    val activeList = remember(customLists, selectedListId) {
        selectedListId?.let { id -> customLists.find { it.id == id } }
    }

    if (selectedListId != null && activeList == null) {
        selectedListId = null
    }

    val ungroupedFeeds = remember(feeds) {
        feeds.filter { it.feed.groupName.isBlank() }
    }

    val isDetailView = selectedListId != null || viewingUngrouped

    val scaffoldTitle = when {
        viewingUngrouped -> stringResource(R.string.feeds_lists_ungrouped_title)
        activeList != null -> activeList.name
        viewMode == FeedsAndListsViewMode.FEEDS_ONLY -> stringResource(R.string.feeds_lists_all_title)
        viewMode == FeedsAndListsViewMode.LISTS_ONLY -> stringResource(R.string.feeds_lists_lists_title)
        else -> stringResource(R.string.settings_feeds_lists)
    }

    val handleBack = {
        if (isDetailView) {
            selectedListId = null
            viewingUngrouped = false
        } else {
            onBack()
        }
    }

    val isShowingFeeds = isDetailView ||
        viewMode == FeedsAndListsViewMode.FEEDS_ONLY ||
        (viewMode == FeedsAndListsViewMode.SETTINGS_TABS && selectedSettingsTab == 0)

    // Defect 10 fix: Hoisted lookups for list statistics (O(1) instead of O(n^2) per item)
    val feedCountByListName = remember(feeds) {
        feeds.groupingBy { it.feed.groupName.trim().lowercase() }.eachCount()
    }
    val hasNotificationByListName = remember(feeds) {
        feeds.filter { it.feed.notifyEnabled }
            .map { it.feed.groupName.trim().lowercase() }
            .toSet()
    }

    // Feeds data resolution
    val rawFeeds = remember(feeds, ungroupedFeeds, activeList, viewingUngrouped, isShowingFeeds) {
        when {
            viewingUngrouped -> ungroupedFeeds
            activeList != null -> {
                val targetName = activeList.name.trim()
                feeds.filter { it.feed.groupName.equals(targetName, ignoreCase = true) }
            }
            else -> feeds
        }
    }

    val displayedFeeds = remember(rawFeeds, feedsSearchQuery) {
        if (feedsSearchQuery.isBlank()) {
            rawFeeds
        } else {
            val q = feedsSearchQuery.trim()
            rawFeeds.filter {
                it.feed.title.contains(q, ignoreCase = true) ||
                    it.feed.url.contains(q, ignoreCase = true)
            }
        }
    }

    // Single source of truth for spacing (Defect 2 fix)
    val itemSpacingDp = 14.dp
    val itemSpacingPx = with(density) { itemSpacingDp.toPx() }
    val defaultFeedHeightPx = with(density) { 68.dp.toPx() }
    val defaultListHeightPx = with(density) { 68.dp.toPx() }

    // Feeds reordering state (Single state model - Defect 5 fix)
    var localReorderFeedIds by remember { mutableStateOf<List<Long>?>(null) }
    var draggedFeedId by remember { mutableStateOf<Long?>(null) }
    var feedDraggedOffsetY by remember { mutableFloatStateOf(0f) }
    var isFeedDraggingActive by remember { mutableStateOf(false) }
    var isFeedSettling by remember { mutableStateOf(false) }

    val currentFeeds = remember(displayedFeeds, localReorderFeedIds) {
        val reorderIds = localReorderFeedIds
        if (reorderIds == null) {
            displayedFeeds
        } else {
            val map = displayedFeeds.associateBy { it.feed.id }
            val ordered = reorderIds.mapNotNull { map[it] }
            val orderedIds = ordered.map { it.feed.id }.toSet()
            ordered + displayedFeeds.filter { it.feed.id !in orderedIds }
        }
    }

    // Keep local order active until Room emits matching order (Defect 5 fix: no snap back/flicker)
    LaunchedEffect(displayedFeeds, isFeedDraggingActive, isFeedSettling) {
        if (!isFeedDraggingActive && !isFeedSettling) {
            if (localReorderFeedIds != null && displayedFeeds.map { it.feed.id } == localReorderFeedIds) {
                localReorderFeedIds = null
            }
        }
    }

    // Reset cached reordering state when list identity changes (Defect 2 fix)
    LaunchedEffect(selectedSettingsTab, isShowingFeeds, activeList, viewingUngrouped, feedsSearchQuery) {
        localReorderFeedIds = null
        draggedFeedId = null
        isFeedDraggingActive = false
        isFeedSettling = false
        feedDraggedOffsetY = 0f
    }

    val feedsLazyListState = rememberLazyListState()

    // Helper to calculate real slot height from visibleItemsInfo + single itemSpacingPx
    fun getFeedSlotHeight(targetFeedId: Long): Float {
        val info = feedsLazyListState.layoutInfo.visibleItemsInfo.find { it.key == targetFeedId }
        val itemHeight = info?.size?.toFloat() ?: defaultFeedHeightPx
        return itemHeight + itemSpacingPx
    }

    // Commit reorder respecting visible IDs without corrupting unseen feeds (Defect 6 fix)
    fun commitFeedsReorder() {
        val reorderedVisibleIds = localReorderFeedIds ?: return
        val originalVisibleIds = displayedFeeds.map { it.feed.id }
        if (reorderedVisibleIds != originalVisibleIds) {
            val visibleSet = reorderedVisibleIds.toSet()
            val queue = ArrayDeque(reorderedVisibleIds)
            val mergedIds = feeds.map { existing ->
                if (existing.feed.id in visibleSet && queue.isNotEmpty()) {
                    queue.removeFirst()
                } else {
                    existing.feed.id
                }
            }
            onReorderFeeds(mergedIds)
        }
    }

    // Custom Lists reordering state
    val displayedCustomLists = remember(customLists, listsSearchQuery) {
        if (listsSearchQuery.isBlank()) {
            customLists
        } else {
            val q = listsSearchQuery.trim()
            customLists.filter { it.name.contains(q, ignoreCase = true) }
        }
    }

    var localReorderListIds by remember { mutableStateOf<List<Long>?>(null) }
    var draggedListId by remember { mutableStateOf<Long?>(null) }
    var listDraggedOffsetY by remember { mutableFloatStateOf(0f) }
    var isListDraggingActive by remember { mutableStateOf(false) }
    var isListSettling by remember { mutableStateOf(false) }

    val currentLists = remember(displayedCustomLists, localReorderListIds) {
        val reorderIds = localReorderListIds
        if (reorderIds == null) {
            displayedCustomLists
        } else {
            val map = displayedCustomLists.associateBy { it.id }
            val ordered = reorderIds.mapNotNull { map[it] }
            val orderedIds = ordered.map { it.id }.toSet()
            ordered + displayedCustomLists.filter { it.id !in orderedIds }
        }
    }

    LaunchedEffect(displayedCustomLists, isListDraggingActive, isListSettling) {
        if (!isListDraggingActive && !isListSettling) {
            if (localReorderListIds != null && displayedCustomLists.map { it.id } == localReorderListIds) {
                localReorderListIds = null
            }
        }
    }

    LaunchedEffect(selectedSettingsTab, isShowingFeeds, listsSearchQuery) {
        localReorderListIds = null
        draggedListId = null
        isListDraggingActive = false
        isListSettling = false
        listDraggedOffsetY = 0f
    }

    val listsLazyListState = rememberLazyListState()

    fun getListSlotHeight(targetListId: Long): Float {
        val info = listsLazyListState.layoutInfo.visibleItemsInfo.find { it.key == targetListId }
        val itemHeight = info?.size?.toFloat() ?: defaultListHeightPx
        return itemHeight + itemSpacingPx
    }

    fun commitListsReorder() {
        val reorderedVisibleIds = localReorderListIds ?: return
        val originalVisibleIds = displayedCustomLists.map { it.id }
        if (reorderedVisibleIds != originalVisibleIds) {
            val visibleSet = reorderedVisibleIds.toSet()
            val queue = ArrayDeque(reorderedVisibleIds)
            val mergedIds = customLists.map { existing ->
                if (existing.id in visibleSet && queue.isNotEmpty()) {
                    queue.removeFirst()
                } else {
                    existing.id
                }
            }
            onReorderCustomLists(mergedIds)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        val currentSearchActive = if (isShowingFeeds) isFeedsSearchActive else isListsSearchActive
        val currentSearchQuery = if (isShowingFeeds) feedsSearchQuery else listsSearchQuery
        val currentSearchPlaceholder = if (isShowingFeeds) {
            stringResource(R.string.search_feeds_placeholder)
        } else {
            stringResource(R.string.search_placeholder)
        }
        val currentSearchTag = if (isShowingFeeds) "input_feeds_search" else "input_lists_search"
        val handleCloseSearch = {
            if (isShowingFeeds) {
                isFeedsSearchActive = false
                feedsSearchQuery = ""
            } else {
                isListsSearchActive = false
                listsSearchQuery = ""
            }
        }

        // scrollable = false so the screen uses a single vertical scroll container (LazyColumn)
        SettingsSubPageScaffold(
            title = scaffoldTitle,
            onBack = handleBack,
            scrollable = false,
            isSearchActive = currentSearchActive,
            searchQuery = currentSearchQuery,
            onSearchQueryChange = { q ->
                if (isShowingFeeds) feedsSearchQuery = q else listsSearchQuery = q
            },
            searchPlaceholder = currentSearchPlaceholder,
            searchTestTag = currentSearchTag,
            onCloseSearch = handleCloseSearch,
            actions = {
                if (isDetailView) {
                    IconButton(
                        onClick = {
                            isFeedsSearchActive = !isFeedsSearchActive
                            if (!isFeedsSearchActive) feedsSearchQuery = ""
                        },
                        modifier = Modifier.testTag("btn_detail_search_feeds")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = stringResource(R.string.action_search),
                            tint = if (isFeedsSearchActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (activeList != null) {
                        IconButton(
                            onClick = { renamingList = activeList },
                            modifier = Modifier.testTag("btn_detail_rename_list")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = stringResource(R.string.list_action_rename)
                            )
                        }
                        IconButton(
                            onClick = { deletingList = activeList },
                            modifier = Modifier.testTag("btn_detail_delete_list")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = stringResource(R.string.list_action_delete),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                } else {
                    if (isShowingFeeds) {
                        IconButton(
                            onClick = {
                                isFeedsSearchActive = !isFeedsSearchActive
                                if (!isFeedsSearchActive) feedsSearchQuery = ""
                            },
                            modifier = Modifier.testTag("btn_feeds_search")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = stringResource(R.string.action_search),
                                tint = if (isFeedsSearchActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    } else {
                        IconButton(
                            onClick = {
                                isListsSearchActive = !isListsSearchActive
                                if (!isListsSearchActive) listsSearchQuery = ""
                            },
                            modifier = Modifier.testTag("btn_lists_search")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = stringResource(R.string.action_search),
                                tint = if (isListsSearchActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Show Tabs row when inside Settings Feeds & Lists overview
                if (!isDetailView && viewMode == FeedsAndListsViewMode.SETTINGS_TABS) {
                    val isFeedsTabSelected = selectedSettingsTab == 0
                    val isListsTabSelected = selectedSettingsTab == 1
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .testTag("tabs_settings_feeds_lists")
                    ) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .semantics { selected = isFeedsTabSelected }
                                    .clickable(role = Role.Tab) {
                                        selectedSettingsTab = 0
                                        isListsSearchActive = false
                                        listsSearchQuery = ""
                                    }
                                    .padding(top = 12.dp)
                                    .testTag("tab_settings_feeds")
                            ) {
                                Text(
                                    text = stringResource(R.string.nav_feeds),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (isFeedsTabSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isFeedsTabSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(3.dp)
                                        .background(
                                            color = if (isFeedsTabSelected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                Color.Transparent
                                            },
                                            shape = RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)
                                        )
                                        .testTag(
                                            if (isFeedsTabSelected) {
                                                "active_tab_indicator_feeds"
                                            } else {
                                                "inactive_tab_indicator_feeds"
                                            }
                                        )
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .semantics { selected = isListsTabSelected }
                                    .clickable(role = Role.Tab) {
                                        selectedSettingsTab = 1
                                        isFeedsSearchActive = false
                                        feedsSearchQuery = ""
                                    }
                                    .padding(top = 12.dp)
                                    .testTag("tab_settings_lists")
                            ) {
                                Text(
                                    text = stringResource(R.string.feeds_lists_lists_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (isListsTabSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isListsTabSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(3.dp)
                                        .background(
                                            color = if (isListsTabSelected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                Color.Transparent
                                            },
                                            shape = RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)
                                        )
                                        .testTag(
                                            if (isListsTabSelected) {
                                                "active_tab_indicator_lists"
                                            } else {
                                                "inactive_tab_indicator_lists"
                                            }
                                        )
                                )
                            }
                        }
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        )
                    }
                }

                AnimatedContent(
                    targetState = isShowingFeeds,
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(durationMillis = 150)) togetherWith
                            fadeOut(animationSpec = tween(durationMillis = 150)))
                            .using(SizeTransform(clip = false))
                    },
                    modifier = Modifier.fillMaxSize(),
                    label = "feeds_lists_view_transition"
                ) { showingFeeds ->
                    if (showingFeeds) {
                        LazyColumn(
                            state = feedsLazyListState,
                            modifier = Modifier
                                .fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(itemSpacingDp),
                            contentPadding = PaddingValues(bottom = 32.dp)
                        ) {
                            item(key = "header_feeds_bar") {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.RssFeed,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "${stringResource(R.string.nav_feeds)} (${displayedFeeds.size})",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        IconButton(
                                            onClick = { showAddFeedDialog = true },
                                            modifier = Modifier
                                                .size(32.dp)
                                                .testTag("btn_add_feed_in_bar")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Add,
                                                contentDescription = stringResource(R.string.dialog_add_feed_title),
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            if (currentFeeds.isEmpty()) {
                                item(key = "empty_feeds_state") {
                                    Surface(
                                        shape = MaterialTheme.shapes.large,
                                        color = MaterialTheme.colorScheme.surfaceContainer,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = stringResource(
                                                if (activeList != null) R.string.feeds_lists_empty_feeds_in_list else R.string.empty_feeds_title
                                            ),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(20.dp)
                                        )
                                    }
                                }
                            } else {
                                items(
                                    items = currentFeeds,
                                    key = { it.feed.id }
                                ) { feedItem ->
                                    val feed = feedItem.feed
                                    val isBeingDragged = draggedFeedId == feed.id

                                    // Defect 1 fix: Smooth animateItem placement for neighbouring items (220-240 ms spring)
                                    val placementAnimationSpec = if (isBeingDragged) null else spring<androidx.compose.ui.unit.IntOffset>(
                                        dampingRatio = 0.92f,
                                        stiffness = Spring.StiffnessMedium
                                    )

                                    FeedRowCard(
                                        feed = feed,
                                        isDragging = isBeingDragged,
                                        dragOffsetY = if (isBeingDragged) feedDraggedOffsetY else 0f,
                                        modifier = Modifier.animateItem(
                                            fadeInSpec = null,
                                            fadeOutSpec = null,
                                            placementSpec = placementAnimationSpec
                                        ),
                                        onRowClick = { editingFeed = feed },
                                        onDragStart = feedDragStart@ { pointerOffset ->
                                            if (!useManualFeedOrder) {
                                                localReorderFeedIds = currentFeeds.map { it.feed.id }
                                                onFeedSortModeChanged(com.example.data.model.SortMode.MANUAL)
                                            }
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            draggedFeedId = feed.id
                                            feedDraggedOffsetY = 0f
                                            isFeedDraggingActive = true
                                            isFeedSettling = false
                                            if (localReorderFeedIds == null) {
                                                localReorderFeedIds = currentFeeds.map { it.feed.id }
                                            }
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            feedDraggedOffsetY += dragAmount.y

                                            val ids = localReorderFeedIds ?: currentFeeds.map { it.feed.id }
                                            val currentIdx = ids.indexOf(feed.id)
                                            if (currentIdx != -1) {
                                                // Pinned-item constraint: pinned feeds stay above unpinned feeds
                                                val isPinned = feed.isPinned
                                                val lastPinnedIdx = ids.indexOfLast { id ->
                                                    currentFeeds.find { it.feed.id == id }?.feed?.isPinned == true
                                                }
                                                val minIdx = if (isPinned) 0 else if (lastPinnedIdx >= 0) lastPinnedIdx + 1 else 0
                                                val maxIdx = if (isPinned) (if (lastPinnedIdx >= 0) lastPinnedIdx else ids.lastIndex) else ids.lastIndex

                                                // Downwards swap with hysteresis: extra 12% beyond centre (0.62f threshold)
                                                if (currentIdx < maxIdx) {
                                                    val nextId = ids[currentIdx + 1]
                                                    val nextSlotHeight = getFeedSlotHeight(nextId)
                                                    val threshold = nextSlotHeight * 0.62f
                                                    if (feedDraggedOffsetY > threshold) {
                                                        val updated = ids.toMutableList()
                                                        Collections.swap(updated, currentIdx, currentIdx + 1)
                                                        localReorderFeedIds = updated
                                                        feedDraggedOffsetY -= nextSlotHeight
                                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    }
                                                }

                                                // Upwards swap with hysteresis: extra 12% beyond centre (-0.62f threshold)
                                                if (currentIdx > minIdx) {
                                                    val prevId = ids[currentIdx - 1]
                                                    val prevSlotHeight = getFeedSlotHeight(prevId)
                                                    val threshold = -prevSlotHeight * 0.62f
                                                    if (feedDraggedOffsetY < threshold) {
                                                        val updated = ids.toMutableList()
                                                        Collections.swap(updated, currentIdx, currentIdx - 1)
                                                        localReorderFeedIds = updated
                                                        feedDraggedOffsetY += prevSlotHeight
                                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    }
                                                }
                                            }
                                        },
                                        onDragEnd = {
                                            isFeedDraggingActive = false
                                            isFeedSettling = true
                                            // Commit immediately on drop so the new order is reflected without delay,
                                            // then play the short settle animation purely for visuals.
                                            commitFeedsReorder()
                                            coroutineScope.launch {
                                                val settleAnim = Animatable(feedDraggedOffsetY)
                                                settleAnim.animateTo(
                                                    targetValue = 0f,
                                                    animationSpec = tween(
                                                        durationMillis = 230,
                                                        easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)
                                                    )
                                                ) {
                                                    feedDraggedOffsetY = this.value
                                                }
                                                isFeedSettling = false
                                                draggedFeedId = null
                                                feedDraggedOffsetY = 0f
                                            }
                                        },
                                        onDragCancel = {
                                            isFeedDraggingActive = false
                                            isFeedSettling = true
                                            commitFeedsReorder()
                                            coroutineScope.launch {
                                                val settleAnim = Animatable(feedDraggedOffsetY)
                                                settleAnim.animateTo(
                                                    targetValue = 0f,
                                                    animationSpec = tween(
                                                        durationMillis = 230,
                                                        easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)
                                                    )
                                                ) {
                                                    feedDraggedOffsetY = this.value
                                                }
                                                isFeedSettling = false
                                                draggedFeedId = null
                                                feedDraggedOffsetY = 0f
                                            }
                                        },
                                        onTogglePin = {
                                            localReorderFeedIds = null
                                            draggedFeedId = null
                                            isFeedDraggingActive = false
                                            isFeedSettling = false
                                            feedDraggedOffsetY = 0f
                                            onToggleFeedPinned(feed)
                                        },
                                        onToggleNotify = { onToggleFeedNotify(feed) },
                                        onCopyUrl = {
                                            clipboardManager.setText(AnnotatedString(feed.url))
                                            onEmitMessage(copiedMessage)
                                        },
                                        onEdit = { editingFeed = feed },
                                        onDelete = { feedToDeleteConfirm = feed }
                                    )
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            state = listsLazyListState,
                            modifier = Modifier
                                .fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(itemSpacingDp),
                            contentPadding = PaddingValues(bottom = 32.dp)
                        ) {
                            item(key = "header_lists_bar") {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Folder,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "${stringResource(R.string.feeds_lists_lists_title)} (${displayedCustomLists.size})",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        IconButton(
                                            onClick = { showCreateListDialog = true },
                                            modifier = Modifier
                                                .size(32.dp)
                                                .testTag("btn_settings_create_list")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Add,
                                                contentDescription = stringResource(R.string.btn_create),
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            if (currentLists.isEmpty()) {
                                item(key = "empty_lists_state") {
                                    Surface(
                                        shape = MaterialTheme.shapes.large,
                                        color = MaterialTheme.colorScheme.surfaceContainer,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = stringResource(R.string.feeds_lists_empty_lists),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(20.dp)
                                        )
                                    }
                                }
                            } else {
                                items(
                                    items = currentLists,
                                    key = { it.id }
                                ) { customList ->
                                    val isBeingDragged = draggedListId == customList.id
                                    val countInList = feedCountByListName[customList.name.trim().lowercase()] ?: 0
                                    val isListNotified = customList.name.trim().lowercase() in hasNotificationByListName

                                    val placementAnimationSpec = if (isBeingDragged) null else spring<androidx.compose.ui.unit.IntOffset>(
                                        dampingRatio = 0.92f,
                                        stiffness = Spring.StiffnessMedium
                                    )

                                    val listFeedsForThisList = feeds.filter { it.feed.groupName.trim().lowercase() == customList.name.trim().lowercase() }
                                    ListRowCard(
                                        customList = customList,
                                        countInList = countInList,
                                        isNotified = isListNotified,
                                        isExpanded = expandedListIds.contains(customList.id),
                                        listFeeds = listFeedsForThisList,
                                        onEditFeed = { editingFeed = it },
                                        isDragging = isBeingDragged,
                                        dragOffsetY = if (isBeingDragged) listDraggedOffsetY else 0f,
                                        modifier = Modifier.animateItem(
                                            fadeInSpec = null,
                                            fadeOutSpec = null,
                                            placementSpec = placementAnimationSpec
                                        ),
                                        onClick = {
                                            expandedListIds = if (expandedListIds.contains(customList.id)) {
                                                expandedListIds - customList.id
                                            } else {
                                                expandedListIds + customList.id
                                            }
                                        },
                                        onDragStart = listDragStart@ { pointerOffset ->
                                            expandedListIds = emptySet()
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            draggedListId = customList.id
                                            listDraggedOffsetY = 0f
                                            isListDraggingActive = true
                                            isListSettling = false
                                            if (localReorderListIds == null) {
                                                localReorderListIds = currentLists.map { it.id }
                                            }
                                        },
                                        onDrag = listDrag@ { change, dragAmount ->
                                            change.consume()
                                            listDraggedOffsetY += dragAmount.y
                                            val ids = localReorderListIds ?: currentLists.map { it.id }
                                            val currentIdx = ids.indexOf(customList.id)
                                            if (currentIdx != -1) {
                                                val isPinned = customList.isPinned
                                                val lastPinnedIdx = ids.indexOfLast { id ->
                                                    currentLists.find { it.id == id }?.isPinned == true
                                                }
                                                val minIdx = if (isPinned) 0 else if (lastPinnedIdx >= 0) lastPinnedIdx + 1 else 0
                                                val maxIdx = if (isPinned) (if (lastPinnedIdx >= 0) lastPinnedIdx else ids.lastIndex) else ids.lastIndex

                                                if (currentIdx < maxIdx) {
                                                    val nextId = ids[currentIdx + 1]
                                                    val nextSlotHeight = getListSlotHeight(nextId)
                                                    val threshold = nextSlotHeight * 0.62f
                                                    if (listDraggedOffsetY > threshold) {
                                                        val updated = ids.toMutableList()
                                                        Collections.swap(updated, currentIdx, currentIdx + 1)
                                                        localReorderListIds = updated
                                                        listDraggedOffsetY -= nextSlotHeight
                                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    }
                                                }

                                                if (currentIdx > minIdx) {
                                                    val prevId = ids[currentIdx - 1]
                                                    val prevSlotHeight = getListSlotHeight(prevId)
                                                    val threshold = -prevSlotHeight * 0.62f
                                                    if (listDraggedOffsetY < threshold) {
                                                        val updated = ids.toMutableList()
                                                        Collections.swap(updated, currentIdx, currentIdx - 1)
                                                        localReorderListIds = updated
                                                        listDraggedOffsetY += prevSlotHeight
                                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    }
                                                }
                                            }
                                        },
                                        onDragEnd = {
                                            isListDraggingActive = false
                                            isListSettling = true
                                            // Commit immediately on drop so the new order is reflected without delay,
                                            // then play the short settle animation purely for visuals.
                                            if (useManualListOrder || customList.isPinned) {
                                                commitListsReorder()
                                            }
                                            coroutineScope.launch {
                                                val settleAnim = Animatable(listDraggedOffsetY)
                                                settleAnim.animateTo(
                                                    targetValue = 0f,
                                                    animationSpec = tween(
                                                        durationMillis = 230,
                                                        easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)
                                                    )
                                                ) {
                                                    listDraggedOffsetY = this.value
                                                }
                                                isListSettling = false
                                                draggedListId = null
                                                listDraggedOffsetY = 0f
                                            }
                                        },
                                        onDragCancel = {
                                            isListDraggingActive = false
                                            isListSettling = true
                                            commitListsReorder()
                                            coroutineScope.launch {
                                                val settleAnim = Animatable(listDraggedOffsetY)
                                                settleAnim.animateTo(
                                                    targetValue = 0f,
                                                    animationSpec = tween(
                                                        durationMillis = 230,
                                                        easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)
                                                    )
                                                ) {
                                                    listDraggedOffsetY = this.value
                                                }
                                                isListSettling = false
                                                draggedListId = null
                                                listDraggedOffsetY = 0f
                                            }
                                        },
                                        onTogglePin = {
                                            localReorderListIds = null
                                            draggedListId = null
                                            isListDraggingActive = false
                                            isListSettling = false
                                            listDraggedOffsetY = 0f
                                            onToggleCustomListPinned(customList)
                                        },
                                        onToggleNotify = { onToggleCustomListNotify(customList) },
                                        onEdit = { renamingList = customList },
                                        onDelete = { deletingList = customList },
                                        onToggleFeedPinned = { onToggleFeedPinned(it) },
                                        onToggleFeedNotify = { onToggleFeedNotify(it) },
                                        onCopyFeedUrl = { feed ->
                                            clipboardManager.setText(AnnotatedString(feed.url))
                                            onEmitMessage(copiedMessage)
                                        },
                                        onEditFeedItem = { editingFeed = it },
                                        onDeleteFeedItem = { feedToDeleteConfirm = it }
                                    )
                                }
                            }

                            if (ungroupedFeeds.isNotEmpty()) {
                                item(key = "card_ungrouped_feeds") {
                                    Card(
                                        onClick = { viewingUngrouped = true },
                                        shape = MaterialTheme.shapes.large,
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                                        ),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("card_settings_list_ungrouped")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.RssFeed,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = stringResource(R.string.feeds_lists_ungrouped_title),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(
                                                    text = formatFeedCount(ungroupedFeeds.size),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.secondaryContainer
                                            ) {
                                                Text(
                                                    text = ungroupedFeeds.size.toString(),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showAddFeedDialog) {
            AddFeedDialog(
                customLists = customLists,
                isAdding = false,
                canSummarize = canSummarize,
                availableFeeds = feeds.map { it.feed },
                onDismiss = { showAddFeedDialog = false },
                onAddFeed = { url, listName, autoTranslate, defaultReaderMode, notifyEnabled, keywords, matchTitle, matchContent ->
                    onAddFeed(
                        url,
                        listName,
                        autoTranslate,
                        defaultReaderMode,
                        notifyEnabled,
                        keywords,
                        matchTitle,
                        matchContent
                    ) {
                        showAddFeedDialog = false
                    }
                },
                onCreateCustomList = { name, showInAllLists, syncEnabled, keywords, matchTitle, matchContent, allFeeds, feedIds, autoTranslate, summarize, onCreated ->
                    onCreateCustomList(
                        name,
                        showInAllLists,
                        syncEnabled,
                        keywords,
                        matchTitle,
                        matchContent,
                        allFeeds,
                        feedIds,
                        autoTranslate,
                        summarize,
                        onCreated
                    )
                }
            )
        }

        if (showCreateListDialog) {
            CustomListDialog(
                initialName = "",
                isRename = false,
                availableFeeds = feeds.map { it.feed },
                canSummarize = canSummarize,
                onDismiss = { showCreateListDialog = false },
                onConfirm = { newName, showInAllLists, syncEnabled, keywords, matchTitle, matchContent, allFeeds, feedIds, autoTranslate, summarize ->
                    onCreateCustomList(
                        newName,
                        showInAllLists,
                        syncEnabled,
                        keywords,
                        matchTitle,
                        matchContent,
                        allFeeds,
                        feedIds,
                        autoTranslate,
                        summarize
                    ) {}
                    showCreateListDialog = false
                }
            )
        }

        renamingList?.let { targetList ->
            CustomListDialog(
                initialName = targetList.name,
                initialShowInAllLists = targetList.showInAllLists,
                initialSyncEnabled = targetList.syncEnabled,
                isRename = true,
                onDismiss = { renamingList = null },
                onConfirm = { newName, showInAllLists, syncEnabled, _, _, _, _, _, _, _ ->
                    onRenameCustomList(targetList, newName, showInAllLists, syncEnabled)
                    renamingList = null
                }
            )
        }

        deletingList?.let { targetList ->
            val feedCountInList = feedCountByListName[targetList.name.trim().lowercase()] ?: 0
            DeleteCustomListDialog(
                customList = targetList,
                feedCount = feedCountInList,
                onDismiss = { deletingList = null },
                onConfirmDelete = { deleteFeedsInside ->
                    onDeleteCustomList(targetList, deleteFeedsInside)
                    deletingList = null
                }
            )
        }

        editingFeed?.let { targetFeed ->
            EditFeedDialog(
                feed = targetFeed,
                customLists = customLists,
                canSummarize = canSummarize,
                onDismiss = { editingFeed = null },
                onCreateCustomList = onCreateCustomList,
                onConfirm = { newTitle, newListName, autoTrans, readerMode, showInFeeds, showInLists, syncEnabled ->
                    onEditFeed(
                        targetFeed,
                        newTitle,
                        newListName,
                        autoTrans,
                        readerMode,
                        showInFeeds,
                        showInLists,
                        syncEnabled
                    )
                    editingFeed = null
                }
            )
        }

        feedToDeleteConfirm?.let { feed ->
            AlertDialog(
                onDismissRequest = { feedToDeleteConfirm = null },
                title = { Text(stringResource(R.string.dialog_confirm_delete_feed_title)) },
                text = {
                    Text(
                        stringResource(
                            R.string.dialog_confirm_delete_feed_message,
                            feed.title
                        )
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onDeleteFeed(feed)
                            feedToDeleteConfirm = null
                        },
                        modifier = Modifier.testTag("btn_confirm_delete_feed_settings")
                    ) {
                        Text(
                            stringResource(R.string.btn_delete),
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { feedToDeleteConfirm = null },
                        modifier = Modifier.testTag("btn_cancel_delete_feed_settings")
                    ) {
                        Text(stringResource(R.string.btn_cancel))
                    }
                }
            )
        }
    }
}

@Composable
private fun ListRowCard(
    customList: CustomListEntity,
    countInList: Int,
    isNotified: Boolean,
    isExpanded: Boolean = false,
    listFeeds: List<FeedWithCount> = emptyList(),
    onEditFeed: (FeedEntity) -> Unit = {},
    isDragging: Boolean = false,
    dragOffsetY: Float = 0f,
    onClick: () -> Unit,
    onDragStart: (Offset) -> Unit,
    onDrag: (PointerInputChange, Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleNotify: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleFeedPinned: (FeedEntity) -> Unit = {},
    onToggleFeedNotify: (FeedEntity) -> Unit = {},
    onCopyFeedUrl: (FeedEntity) -> Unit = {},
    onEditFeedItem: (FeedEntity) -> Unit = {},
    onDeleteFeedItem: (FeedEntity) -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Defect 9 fix: Smoothly animated visual properties
    val animatedElevation by animateDpAsState(
        targetValue = if (isDragging) 8.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "list_elevation"
    )
    val animatedScale by animateFloatAsState(
        targetValue = if (isDragging) 1.03f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "list_scale"
    )
    val animatedContainerColor by animateColorAsState(
        targetValue = if (isDragging) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        animationSpec = tween(durationMillis = 200),
        label = "list_container_color"
    )

    // Keep gesture callbacks pointing at the latest composition so drags always use fresh
    // list order/pin state (avoids stale closures after a list is pinned/reordered).
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDrag by rememberUpdatedState(onDrag)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    val currentOnDragCancel by rememberUpdatedState(onDragCancel)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .zIndex(if (isDragging) 10f else 0f)
            .graphicsLayer {
                translationY = dragOffsetY
                scaleX = animatedScale
                scaleY = animatedScale
            }
    ) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = animatedContainerColor),
            elevation = CardDefaults.cardElevation(defaultElevation = animatedElevation),
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(customList.id) {
                    // Defect 8 fix: Long-press anywhere on the card to drag
                    detectDragGesturesAfterLongPress(
                        onDragStart = { currentOnDragStart(it) },
                        onDrag = { change, dragAmount -> currentOnDrag(change, dragAmount) },
                        onDragEnd = { currentOnDragEnd() },
                        onDragCancel = { currentOnDragCancel() }
                    )
                }
                .testTag("card_settings_list_${customList.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Drag indicator 6-dots icon
            Box(
                modifier = Modifier.size(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.DragIndicator,
                    contentDescription = "Reorder",
                    tint = if (isDragging) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(18.dp)
                )
            }

            // Clickable content area: short tap triggers onClick, while long-press triggers drag
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onClick)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Folder,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = customList.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (customList.isPinned) {
                            Icon(
                                imageVector = Icons.Filled.PushPin,
                                contentDescription = "Pinned",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                    Text(
                        text = formatFeedCount(countInList),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("text_settings_list_count_${customList.id}")
                    )
                }
            }

            // Trailing actions: Pin (تثبيت), Notifications (اشعارات), and More (⋮)
            // IconButtons handle clicks without starting a drag gesture
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onTogglePin,
                    modifier = Modifier.testTag("btn_list_pin_${customList.id}")
                ) {
                    Icon(
                        imageVector = if (customList.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                        contentDescription = stringResource(if (customList.isPinned) R.string.list_action_unpin else R.string.list_action_pin),
                        tint = if (customList.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = onToggleNotify,
                    modifier = Modifier.testTag("btn_list_notify_${customList.id}")
                ) {
                    Icon(
                        imageVector = if (isNotified) Icons.Filled.Notifications else Icons.Outlined.Notifications,
                        contentDescription = stringResource(R.string.title_notifications),
                        tint = if (isNotified) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(20.dp)
                    )
                }

                var showListMenu by remember { mutableStateOf(false) }
                Box {
                    IconButton(
                        onClick = { showListMenu = true },
                        modifier = Modifier.testTag("btn_list_more_${customList.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = "More",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = showListMenu,
                        onDismissRequest = { showListMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.menu_edit_list)) },
                            leadingIcon = {
                                Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            onClick = {
                                showListMenu = false
                                onEdit()
                            },
                            modifier = Modifier.testTag("menu_item_rename_list_${customList.id}")
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    stringResource(R.string.menu_delete_list),
                                    color = MaterialTheme.colorScheme.error
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.DeleteOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                showListMenu = false
                                onDelete()
                            },
                            modifier = Modifier.testTag("menu_item_delete_list_${customList.id}")
                        )
                    }
                }
            }
        }
    }
    if (isExpanded && listFeeds.isNotEmpty()) {
        Spacer(modifier = Modifier.height(14.dp))
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(expandFrom = Alignment.Top, animationSpec = tween(300)) + fadeIn(animationSpec = tween(300)),
            exit = shrinkVertically(animationSpec = tween(300)) + fadeOut(animationSpec = tween(300))
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                listFeeds.forEach { feedItem ->
                    val feed = feedItem.feed
                    FeedRowCard(
                        feed = feed,
                        isDragging = false,
                        dragOffsetY = 0f,
                        modifier = Modifier.fillMaxWidth(),
                        onRowClick = { onEditFeed(feed) },
                        onDragStart = {},
                        onDrag = { _, _ -> },
                        onDragEnd = {},
                        onDragCancel = {},
                        onTogglePin = { onToggleFeedPinned(feed) },
                        onToggleNotify = { onToggleFeedNotify(feed) },
                        onCopyUrl = { onCopyFeedUrl(feed) },
                        onEdit = { onEditFeedItem(feed) },
                        onDelete = { onDeleteFeedItem(feed) }
                    )
                }
            }
        }
    }
    }

}

@Composable
private fun FeedRowCard(
    feed: FeedEntity,
    isDragging: Boolean = false,
    dragOffsetY: Float = 0f,
    modifier: Modifier = Modifier,
    onRowClick: () -> Unit,
    onDragStart: (Offset) -> Unit,
    onDrag: (PointerInputChange, Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleNotify: () -> Unit,
    onCopyUrl: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    // Defect 9 fix: Smoothly animated visual properties
    val animatedElevation by animateDpAsState(
        targetValue = if (isDragging) 8.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "feed_elevation"
    )
    val animatedScale by animateFloatAsState(
        targetValue = if (isDragging) 1.03f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "feed_scale"
    )
    val animatedContainerColor by animateColorAsState(
        targetValue = if (isDragging) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        animationSpec = tween(durationMillis = 200),
        label = "feed_container_color"
    )

    // Keep gesture callbacks pointing at the latest composition so drags always use fresh
    // feed order/pin state (avoids stale closures after a feed is pinned/reordered).
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDrag by rememberUpdatedState(onDrag)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    val currentOnDragCancel by rememberUpdatedState(onDragCancel)

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = animatedContainerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = animatedElevation),
        modifier = modifier
            .fillMaxWidth()
            .zIndex(if (isDragging) 10f else 0f)
            .graphicsLayer {
                translationY = dragOffsetY
                scaleX = animatedScale
                scaleY = animatedScale
            }
            .pointerInput(feed.id) {
                // Defect 8 fix: Long-press anywhere on the card to drag
                detectDragGesturesAfterLongPress(
                    onDragStart = { currentOnDragStart(it) },
                    onDrag = { change, dragAmount -> currentOnDrag(change, dragAmount) },
                    onDragEnd = { currentOnDragEnd() },
                    onDragCancel = { currentOnDragCancel() }
                )
            }
            .testTag("card_list_feed_${feed.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Drag indicator 6-dots icon affordance
            Box(
                modifier = Modifier.size(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.DragIndicator,
                    contentDescription = "Reorder",
                    tint = if (isDragging) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(18.dp)
                )
            }

            // Clickable content area: short tap triggers onRowClick (onEdit), long-press starts drag
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onRowClick)
                .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FeedAvatarIcon(
                    iconUrl = feed.iconUrl,
                    feedTitle = feed.title,
                    size = 36.dp
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = feed.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (feed.isPinned) {
                            Icon(
                                imageVector = Icons.Filled.PushPin,
                                contentDescription = "Pinned",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                    Text(
                        text = feed.url,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Trailing actions: Pin (تثبيت), Notifications (اشعارات), and More (⋮)
            // IconButtons handle clicks without starting a drag gesture
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onTogglePin,
                    modifier = Modifier.testTag("btn_feed_pin_${feed.id}")
                ) {
                    Icon(
                        imageVector = if (feed.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                        contentDescription = stringResource(if (feed.isPinned) R.string.feed_action_unpin else R.string.feed_action_pin),
                        tint = if (feed.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = onToggleNotify,
                    modifier = Modifier.testTag("btn_feed_notify_${feed.id}")
                ) {
                    Icon(
                        imageVector = if (feed.notifyEnabled) Icons.Filled.Notifications else Icons.Outlined.Notifications,
                        contentDescription = stringResource(R.string.title_notifications),
                        tint = if (feed.notifyEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(20.dp)
                    )
                }

                var showFeedMenu by remember { mutableStateOf(false) }
                Box {
                    IconButton(
                        onClick = { showFeedMenu = true },
                        modifier = Modifier.testTag("btn_feed_more_${feed.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = "More",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = showFeedMenu,
                        onDismissRequest = { showFeedMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.menu_edit_feed)) },
                            leadingIcon = {
                                Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            onClick = {
                                showFeedMenu = false
                                onEdit()
                            },
                            modifier = Modifier.testTag("menu_item_edit_feed_${feed.id}")
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.menu_copy_feed)) },
                            leadingIcon = {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            onClick = {
                                showFeedMenu = false
                                onCopyUrl()
                            },
                            modifier = Modifier.testTag("menu_item_copy_feed_${feed.id}")
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    stringResource(R.string.menu_delete_feed),
                                    color = MaterialTheme.colorScheme.error
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.DeleteOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                showFeedMenu = false
                                onDelete()
                            },
                            modifier = Modifier.testTag("menu_item_delete_feed_${feed.id}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun formatFeedCount(count: Int): String {
    return if (count == 1) {
        stringResource(R.string.feeds_lists_feed_count_single)
    } else {
        stringResource(R.string.feeds_lists_feed_count_plural, count)
    }
}
