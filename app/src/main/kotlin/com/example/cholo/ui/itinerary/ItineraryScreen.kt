package com.example.cholo.ui.itinerary

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Backpack
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ViewTimeline
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cholo.core.i18n.CholoStrings
import com.example.cholo.data.local.ActivityItemEntity
import com.example.cholo.data.remote.BangladeshCoordinates
import com.example.cholo.ui.common.CholoNetworkImage
import com.example.cholo.ui.common.DestinationImageCatalog
import com.example.cholo.ui.common.MapPin
import com.example.cholo.ui.common.OsmMapView
import com.example.cholo.ui.theme.CholoAmberBorder
import com.example.cholo.ui.theme.CholoCardSurface
import com.example.cholo.ui.theme.CholoMintSurface
import com.example.cholo.ui.theme.CholoOnPrimary
import com.example.cholo.ui.theme.CholoOnSecondaryContainer
import com.example.cholo.ui.theme.CholoOnSurface
import com.example.cholo.ui.theme.CholoOnSurfaceVariant
import com.example.cholo.ui.theme.CholoOnTertiaryContainer
import com.example.cholo.ui.theme.CholoOutlineVariant
import com.example.cholo.ui.theme.CholoPrayerTint
import com.example.cholo.ui.theme.CholoPrimary
import com.example.cholo.ui.theme.CholoPrimaryDark
import com.example.cholo.ui.theme.CholoPrimaryLight
import com.example.cholo.ui.theme.CholoSurface
import com.example.cholo.ui.theme.CholoSurfaceContainer
import com.example.cholo.ui.theme.CholoTertiary
import com.example.cholo.ui.theme.CholoTertiaryContainer
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItineraryScreen(
    viewModel: ItineraryViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lang = uiState.language
    var showPackingSheet by remember { mutableStateOf(false) }
    var showAiSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val context = LocalContext.current

    val dayActivities = remember(uiState.activities, uiState.selectedDay) {
        uiState.activities.filter { it.dayNumber == uiState.selectedDay }
    }

    LaunchedEffect(uiState.aiStatusMessage) {
        val msg = uiState.aiStatusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearAiStatusMessage()
        }
    }

    val submitRefine: (String) -> Unit = { prompt ->
        if (prompt.isNotBlank()) {
            keyboardController?.hide()
            showAiSheet = false
            viewModel.refineDayWithPrompt(uiState.selectedDay, prompt)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAiSheet = true },
                containerColor = CholoPrimary,
                contentColor = CholoOnPrimary,
                shape = CircleShape,
            ) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = CholoStrings.askAiPlaceholder(lang, uiState.selectedDay),
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Stitch Gradient Trip Summary Header Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.Transparent,
                shadowElevation = 2.dp,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(CholoPrimaryDark, CholoPrimary, CholoPrimaryLight),
                            ),
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = uiState.trip?.title ?: "Sylhet 4-Day Escape",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = CholoOnPrimary,
                                    maxLines = 1,
                                )
                                Text(
                                    text = "৳${uiState.estimatedCostBdt} est. / ৳${uiState.budgetBdt} budget",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CholoOnPrimary.copy(alpha = 0.88f),
                                )
                            }

                            IconButton(
                                onClick = {
                                    val tripTitle = uiState.trip?.title ?: "Cholo Trip"
                                    val dest = uiState.trip?.destination ?: "Bangladesh"
                                    val body = buildString {
                                        appendLine("$tripTitle ($dest)")
                                        appendLine("${uiState.totalDays} Days • Est. ৳${uiState.estimatedCostBdt}")
                                        appendLine()
                                        for (d in 1..uiState.totalDays) {
                                            val acts = uiState.activities.filter { it.dayNumber == d }
                                            if (acts.isNotEmpty()) {
                                                appendLine("Day $d:")
                                                acts.forEach { act ->
                                                    val startH = act.startMinuteOfDay / 60
                                                    val startM = act.startMinuteOfDay % 60
                                                    appendLine("  • %02d:%02d - %s (%s)".format(startH, startM, act.title, act.locationName))
                                                }
                                            }
                                        }
                                    }.trim()
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, tripTitle)
                                        putExtra(Intent.EXTRA_TEXT, body)
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Share Itinerary"))
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = "Share Itinerary",
                                    tint = CholoOnPrimary,
                                )
                            }

                            Surface(
                                modifier = Modifier.clickable { showPackingSheet = true },
                                shape = RoundedCornerShape(9999.dp),
                                color = CholoOnPrimary.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, CholoOnPrimary.copy(alpha = 0.3f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        Icons.Outlined.Backpack,
                                        contentDescription = "Packing",
                                        tint = CholoOnPrimary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = CholoStrings.packingBtn(lang),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CholoOnPrimary,
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusPill(
                                icon = Icons.Outlined.WbSunny,
                                text = uiState.weatherLabel,
                            )
                            StatusPill(
                                icon = Icons.Outlined.Mosque,
                                text = uiState.prayerConflictStatus,
                            )
                        }
                    }
                }
            }

            // Day 1..Day 7 Pill Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 4.dp),
            ) {
                items((1..uiState.totalDays).toList()) { day ->
                    val selected = uiState.selectedDay == day
                    Surface(
                        modifier = Modifier.clickable { viewModel.selectDay(day) },
                        shape = RoundedCornerShape(9999.dp),
                        color = if (selected) CholoPrimary else CholoCardSurface,
                        border = BorderStroke(1.dp, if (selected) CholoPrimary else CholoOutlineVariant),
                    ) {
                        Text(
                            text = CholoStrings.dayLabel(lang, day),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) CholoOnPrimary else CholoOnSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            // Segmented Toggle: Timeline | Map View
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CholoSurfaceContainer)
                    .padding(4.dp),
            ) {
                ViewModeTab(
                    label = CholoStrings.timelineTab(lang),
                    icon = Icons.Outlined.ViewTimeline,
                    selected = uiState.viewMode == ItineraryViewMode.TIMELINE,
                    onClick = { viewModel.setViewMode(ItineraryViewMode.TIMELINE) },
                    modifier = Modifier.weight(1f),
                )
                ViewModeTab(
                    label = CholoStrings.mapViewTab(lang),
                    icon = Icons.Outlined.Map,
                    selected = uiState.viewMode == ItineraryViewMode.MAP,
                    onClick = { viewModel.setViewMode(ItineraryViewMode.MAP) },
                    modifier = Modifier.weight(1f),
                )
            }

            if (uiState.viewMode == ItineraryViewMode.TIMELINE) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 12.dp),
                ) {
                    items(dayActivities, key = { it.id }) { item ->
                        TimelineRowWithConnector(isLast = false) {
                            ActivityCard(item = item)
                        }
                    }

                    // Amber Meal Break Card
                    item {
                        TimelineRowWithConnector(isLast = false) {
                            MealBreakCard(title = CholoStrings.mealBreakTitle(lang))
                        }
                    }

                    // Green-tinted Aladhan Prayer Blocks
                    item {
                        TimelineRowWithConnector(isLast = false) {
                            PrayerBlockCard(
                                prayerName = CholoStrings.dhuhrPrayerTitle(lang),
                                time = "12:08 PM • Aladhan Auto-Schedule",
                                duration = "25 min",
                            )
                        }
                    }
                    item {
                        TimelineRowWithConnector(isLast = true) {
                            PrayerBlockCard(
                                prayerName = CholoStrings.asrPrayerTitle(lang),
                                time = "04:15 PM • Aladhan Auto-Schedule",
                                duration = "20 min",
                            )
                        }
                    }
                }
            } else {
                SafeOsmdroidMapContainer(
                    destinationName = uiState.trip?.destination ?: "Sylhet",
                    activities = dayActivities,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            }
        }
    }

    if (showAiSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAiSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = CholoCardSurface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CholoStrings.quickSuggestions(lang)) { suggestion ->
                        AssistChip(
                            onClick = { submitRefine(suggestion) },
                            label = { Text(suggestion, style = MaterialTheme.typography.labelMedium) },
                            shape = RoundedCornerShape(9999.dp),
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = CholoMintSurface,
                                labelColor = CholoPrimary,
                            ),
                            border = BorderStroke(1.dp, CholoOutlineVariant),
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = uiState.aiPrompt,
                        onValueChange = viewModel::onAiPromptChange,
                        placeholder = { Text(CholoStrings.askAiPlaceholder(lang, uiState.selectedDay)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = { submitRefine(uiState.aiPrompt) },
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                    )
                    IconButton(
                        onClick = { submitRefine(uiState.aiPrompt) },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CholoPrimary),
                    ) {
                        Icon(Icons.Outlined.Send, contentDescription = "Send", tint = CholoOnPrimary)
                    }
                }
            }
        }
    }

    if (showPackingSheet) {
        var newItemName by remember { mutableStateOf("") }
        ModalBottomSheet(
            onDismissRequest = { showPackingSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = CholoCardSurface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = CholoStrings.packingChecklistTitle(lang),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = newItemName,
                        onValueChange = { newItemName = it },
                        placeholder = { Text(CholoStrings.addPackingPlaceholder(lang)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                    )
                    IconButton(
                        onClick = {
                            if (newItemName.isNotBlank()) {
                                viewModel.addPackingItem(newItemName)
                                newItemName = ""
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CholoPrimary),
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = "Add item", tint = CholoOnPrimary)
                    }
                }

                HorizontalDivider(color = CholoOutlineVariant)

                LazyColumn(
                    modifier = Modifier.height(280.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(uiState.packingItems, key = { it.id }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.togglePackingItem(item) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = item.isPacked,
                                onCheckedChange = { viewModel.togglePackingItem(item) },
                                colors = CheckboxDefaults.colors(checkedColor = CholoPrimary),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    textDecoration = if (item.isPacked) TextDecoration.LineThrough else TextDecoration.None,
                                )
                                Text(
                                    text = item.category,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CholoOnSurfaceVariant,
                                )
                            }
                            IconButton(onClick = { viewModel.deletePackingItem(item) }) {
                                Icon(
                                    Icons.Outlined.DeleteOutline,
                                    contentDescription = "Delete",
                                    tint = CholoOnSurfaceVariant,
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun TimelineRowWithConnector(
    isLast: Boolean,
    content: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(
            modifier = Modifier
                .width(18.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(CholoPrimary),
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .weight(1f)
                        .background(CholoOutlineVariant),
                )
            }
        }
        Box(modifier = Modifier.weight(1f)) {
            content()
        }
    }
}

@Composable
private fun StatusPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
) {
    Surface(
        shape = RoundedCornerShape(9999.dp),
        color = CholoOnPrimary.copy(alpha = 0.16f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(icon, contentDescription = null, tint = CholoOnPrimary, modifier = Modifier.size(14.dp))
            Text(text = text, style = MaterialTheme.typography.labelSmall, color = CholoOnPrimary)
        }
    }
}

@Composable
private fun ViewModeTab(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) CholoCardSurface else CholoSurfaceContainer)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) CholoPrimary else CholoOnSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) CholoPrimary else CholoOnSurfaceVariant,
        )
    }
}

@Composable
private fun ActivityCard(item: ActivityItemEntity) {
    val timeLabel = formatTime12h(item.startMinuteOfDay)
    val categoryTag = inferCategoryTag(item.title)
    val estCost = item.costBdt
    val imageUrl = DestinationImageCatalog.imageUrlForActivity(item.title, item.locationName)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CholoCardSurface,
        border = BorderStroke(1.dp, CholoOutlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CholoNetworkImage(
                url = imageUrl,
                contentDescription = item.title,
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(9999.dp),
                            color = CholoMintSurface,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(
                                    Icons.Outlined.Schedule,
                                    contentDescription = null,
                                    tint = CholoPrimary,
                                    modifier = Modifier.size(11.dp),
                                )
                                Text(
                                    text = timeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CholoPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(9999.dp),
                            color = CholoSurfaceContainer,
                        ) {
                            Text(
                                text = categoryTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = CholoOnSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(9999.dp),
                        color = CholoPrimary,
                    ) {
                        Text(
                            text = "৳$estCost est.",
                            style = MaterialTheme.typography.labelSmall,
                            color = CholoOnPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }

                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = CholoOnSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = CholoOnSurfaceVariant,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = item.locationName,
                        style = MaterialTheme.typography.bodySmall,
                        color = CholoOnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

private fun formatTime12h(minuteOfDay: Int): String {
    val hour24 = (minuteOfDay / 60).coerceIn(0, 23)
    val min = (minuteOfDay % 60).coerceIn(0, 59)
    val amPm = if (hour24 >= 12) "PM" else "AM"
    val hour12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }
    return "%02d:%02d %s".format(hour12, min, amPm)
}

private fun inferCategoryTag(title: String): String {
    val t = title.lowercase()
    return when {
        "food" in t || "lunch" in t || "dinner" in t || "kabab" in t || "ruti" in t || "doi" in t -> "Food"
        "tea" in t || "চা" in t -> "Tea"
        "fort" in t || "museum" in t || "mosque" in t || "heritage" in t || "lalon" in t -> "Heritage"
        "boat" in t || "river" in t || "lake" in t || "beach" in t -> "Scenic"
        else -> "Explore"
    }
}

private fun inferEstimatedCostBdt(title: String): Int {
    val t = title.lowercase()
    return when {
        "boat" in t || "cruise" in t || "safari" in t -> 950
        "tea" in t -> 300
        "food" in t || "lunch" in t || "dinner" in t || "kabab" in t -> 550
        "museum" in t || "fort" in t || "heritage" in t -> 450
        else -> 800
    }
}

@Composable
private fun MealBreakCard(title: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CholoTertiaryContainer,
        border = BorderStroke(1.dp, CholoAmberBorder),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CholoTertiary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Restaurant, contentDescription = null, tint = CholoTertiary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = CholoOnTertiaryContainer,
                )
                Text(
                    text = "01:15 PM • Est. ৳450",
                    style = MaterialTheme.typography.bodySmall,
                    color = CholoTertiary,
                )
            }
        }
    }
}

@Composable
private fun PrayerBlockCard(
    prayerName: String,
    time: String,
    duration: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CholoPrayerTint,
        border = BorderStroke(1.dp, CholoOutlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CholoPrimary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.Mosque, contentDescription = null, tint = CholoPrimary)
                }
                Column {
                    Text(
                        text = prayerName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = CholoOnSecondaryContainer,
                    )
                    Text(
                        text = time,
                        style = MaterialTheme.typography.bodySmall,
                        color = CholoOnSecondaryContainer.copy(alpha = 0.8f),
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(9999.dp),
                color = CholoCardSurface,
                border = BorderStroke(1.dp, CholoOutlineVariant),
            ) {
                Text(
                    text = duration,
                    style = MaterialTheme.typography.labelMedium,
                    color = CholoPrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun SafeOsmdroidMapContainer(
    destinationName: String,
    activities: List<ActivityItemEntity>,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val (baseLat, baseLon) = remember(destinationName) {
        BangladeshCoordinates.forDestination(destinationName)
    }

    val mapReady = remember(context) {
        runCatching {
            val baseDir = File(context.cacheDir, "osmdroid").apply { mkdirs() }
            val tileDir = File(baseDir, "tiles").apply { mkdirs() }
            Configuration.getInstance().apply {
                userAgentValue = "CholoBangladeshGhuri/1.0 (https://cholo.bd; nafis.shahriar.project@gmail.com)"
                osmdroidBasePath = baseDir
                osmdroidTileCache = tileDir
            }
            true
        }.getOrDefault(false)
    }

    Surface(
        modifier = modifier.clip(RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = CholoCardSurface,
        border = BorderStroke(1.dp, CholoOutlineVariant),
    ) {
        val pins = remember(activities, baseLat, baseLon) {
            activities.mapIndexed { idx, act ->
                val offsetLat = (idx % 3 - 1) * 0.012
                val offsetLon = ((idx + 1) % 3 - 1) * 0.014
                MapPin(
                    title = act.title,
                    snippet = act.locationName,
                    latitude = baseLat + offsetLat,
                    longitude = baseLon + offsetLon,
                )
            }
        }
        OsmMapView(
            pins = pins,
            centerLat = baseLat,
            centerLon = baseLon,
            emptyFallbackMessage = "Map preview unavailable for $destinationName",
            modifier = Modifier.fillMaxSize(),
        )
    }
}
