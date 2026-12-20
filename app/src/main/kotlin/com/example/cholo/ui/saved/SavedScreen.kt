package com.example.cholo.ui.saved

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DownloadDone
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.cholo.core.i18n.CholoStrings
import com.example.cholo.ui.common.CholoNetworkImage
import com.example.cholo.ui.common.DestinationImageCatalog
import com.example.cholo.ui.theme.CholoCardSurface
import com.example.cholo.ui.theme.CholoMintSurface
import com.example.cholo.ui.theme.CholoOnPrimary
import com.example.cholo.ui.theme.CholoOnSecondaryContainer
import com.example.cholo.ui.theme.CholoOnSurface
import com.example.cholo.ui.theme.CholoOnSurfaceVariant
import com.example.cholo.ui.theme.CholoOutlineVariant
import com.example.cholo.ui.theme.CholoPrimary
import com.example.cholo.ui.theme.CholoPrimaryDark
import com.example.cholo.ui.theme.CholoPrimaryLight
import com.example.cholo.ui.theme.CholoSurface
import com.example.cholo.ui.theme.CholoSurfaceContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedScreen(
    onOpenTrip: (Long) -> Unit,
    viewModel: SavedViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lang = uiState.language
    var showPosterSheet by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 4),
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.setPosterPhotos(uris)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Surface(
                color = CholoCardSurface,
                border = BorderStroke(1.dp, CholoOutlineVariant),
                shadowElevation = 4.dp,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Button(
                        onClick = { showPosterSheet = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CholoPrimary,
                            contentColor = CholoOnPrimary,
                        ),
                    ) {
                        Icon(Icons.Outlined.PhotoLibrary, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = CholoStrings.createPosterBtn(lang),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = CholoStrings.savedOfflineTitle(lang),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = CholoOnSurface,
            )

            // Segmented Toggle: Saved Trips | Bookmarked Places
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CholoSurfaceContainer)
                    .padding(4.dp),
            ) {
                SavedSegmentTab(
                    title = CholoStrings.savedTripsTab(lang),
                    selected = uiState.selectedTab == SavedTab.TRIPS,
                    onClick = { viewModel.selectTab(SavedTab.TRIPS) },
                    modifier = Modifier.weight(1f),
                )
                SavedSegmentTab(
                    title = CholoStrings.bookmarkedPlacesTab(lang),
                    selected = uiState.selectedTab == SavedTab.PLACES,
                    onClick = { viewModel.selectTab(SavedTab.PLACES) },
                    modifier = Modifier.weight(1f),
                )
            }

            if (uiState.selectedTab == SavedTab.TRIPS) {
                if (uiState.savedTrips.isEmpty()) {
                    EmptyStateCard(CholoStrings.emptyTripsMsg(lang))
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 12.dp),
                    ) {
                        items(uiState.savedTrips, key = { it.id }) { trip ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenTrip(trip.id) },
                                shape = RoundedCornerShape(18.dp),
                                color = CholoCardSurface,
                                border = BorderStroke(1.dp, CholoOutlineVariant),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    CholoNetworkImage(
                                        url = DestinationImageCatalog.imageUrlForDestination(trip.destination),
                                        contentDescription = trip.destination,
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(RoundedCornerShape(14.dp)),
                                    )

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = trip.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = CholoOnSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(9999.dp),
                                            color = CholoMintSurface,
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.OfflinePin,
                                                    contentDescription = null,
                                                    tint = CholoPrimary,
                                                    modifier = Modifier.size(13.dp),
                                                )
                                                Text(
                                                    text = "${trip.destination} • ${CholoStrings.offlineReadyBadge(lang)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CholoPrimary,
                                                    fontWeight = FontWeight.SemiBold,
                                                )
                                            }
                                        }
                                        if (trip.notes.isNotBlank()) {
                                            Text(
                                                text = trip.notes,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = CholoOnSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }

                                    IconButton(onClick = { viewModel.deleteTrip(trip) }) {
                                        Icon(
                                            Icons.Outlined.DeleteOutline,
                                            contentDescription = "Delete trip",
                                            tint = CholoOnSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 12.dp),
                ) {
                    items(uiState.bookmarkedPlaces, key = { it.id }) { place ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = CholoCardSurface,
                            border = BorderStroke(1.dp, CholoOutlineVariant),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                CholoNetworkImage(
                                    url = DestinationImageCatalog.imageUrlForDestination("${place.name} ${place.district}"),
                                    contentDescription = place.name,
                                    modifier = Modifier
                                        .size(66.dp)
                                        .clip(RoundedCornerShape(14.dp)),
                                )

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            Icons.Outlined.Bookmark,
                                            contentDescription = null,
                                            tint = CholoPrimary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = place.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = CholoOnSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Text(
                                        text = "${place.district} • ${place.category}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CholoOnSurfaceVariant,
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(9999.dp),
                                        color = CholoMintSurface,
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.CheckCircle,
                                                contentDescription = null,
                                                tint = CholoPrimary,
                                                modifier = Modifier.size(12.dp),
                                            )
                                            Text(
                                                text = CholoStrings.offlineReadyBadge(lang),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CholoPrimary,
                                            )
                                        }
                                    }
                                }

                                IconButton(onClick = { viewModel.deletePlace(place) }) {
                                    Icon(
                                        Icons.Outlined.DeleteOutline,
                                        contentDescription = "Remove place",
                                        tint = CholoOnSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPosterSheet) {
        var tripMenuExpanded by remember { mutableStateOf(false) }
        val activeTrip = uiState.selectedPosterTrip
        val tripDays = if (activeTrip != null) {
            (activeTrip.endDateEpochDay - activeTrip.startDateEpochDay + 1).toInt().coerceIn(1, 7)
        } else {
            4
        }
        val budgetLabel = viewModel.extractBudgetLabel(activeTrip)

        ModalBottomSheet(
            onDismissRequest = {
                showPosterSheet = false
                viewModel.clearPosterMessage()
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = CholoCardSurface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = CholoStrings.posterSheetTitle(lang),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )

                // Trip Selector Dropdown
                Box {
                    OutlinedButton(
                        onClick = { tripMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CholoOutlineVariant),
                    ) {
                        Text(
                            text = activeTrip?.title ?: CholoStrings.selectTripLabel(lang),
                            color = CholoOnSurface,
                        )
                    }
                    DropdownMenu(
                        expanded = tripMenuExpanded,
                        onDismissRequest = { tripMenuExpanded = false },
                    ) {
                        uiState.savedTrips.forEach { trip ->
                            DropdownMenuItem(
                                text = { Text(trip.title) },
                                onClick = {
                                    viewModel.selectPosterTrip(trip)
                                    tripMenuExpanded = false
                                },
                            )
                        }
                    }
                }

                // PickMultipleVisualMedia Photo Picker
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CholoOutlineVariant),
                ) {
                    Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(CholoStrings.pickPhotosLabel(lang, uiState.selectedPhotoUris.size))
                }

                // Live 3:4 Collage Preview with real Coil thumbnails
                Surface(
                    modifier = Modifier
                        .fillMaxWidth(0.70f)
                        .aspectRatio(3f / 4f)
                        .align(Alignment.CenterHorizontally),
                    shape = RoundedCornerShape(18.dp),
                    color = CholoSurface,
                    border = BorderStroke(1.dp, CholoOutlineVariant),
                    shadowElevation = 2.dp,
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(CholoPrimaryDark, CholoPrimary, CholoPrimaryLight),
                                    ),
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = "CHOLO • BANGLADESH GHURI",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = CholoOnPrimary,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(10.dp),
                        ) {
                            DynamicPosterCollagePreview(uris = uiState.selectedPhotoUris)
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = activeTrip?.title ?: "My Bangladesh Trip",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CholoOnSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${activeTrip?.destination ?: "Bangladesh"} • $tripDays Days • $budgetLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = CholoPrimary,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }

                if (uiState.posterSaveMessage != null) {
                    Text(
                        text = uiState.posterSaveMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = CholoPrimary,
                    )
                }

                Button(
                    onClick = viewModel::savePosterToGallery,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CholoPrimary,
                        contentColor = CholoOnPrimary,
                    ),
                ) {
                    Icon(Icons.Outlined.DownloadDone, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(CholoStrings.saveToGalleryBtn(lang))
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun DynamicPosterCollagePreview(uris: List<Uri>) {
    when (uris.size) {
        0 -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CholoMintSurface),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "3:4 Collage Preview",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CholoOnSecondaryContainer,
                )
            }
        }
        1 -> {
            PosterPhotoTile(
                uri = uris[0],
                modifier = Modifier.fillMaxSize(),
            )
        }
        2 -> {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PosterPhotoTile(
                    uri = uris[0],
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                PosterPhotoTile(
                    uri = uris[1],
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
        }
        3 -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PosterPhotoTile(
                    uri = uris[0],
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.56f),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.44f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PosterPhotoTile(
                        uri = uris[1],
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                    PosterPhotoTile(
                        uri = uris[2],
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            }
        }
        else -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PosterPhotoTile(
                        uri = uris[0],
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                    PosterPhotoTile(
                        uri = uris[1],
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PosterPhotoTile(
                        uri = uris[2],
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                    PosterPhotoTile(
                        uri = uris[3],
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            }
        }
    }
}

@Composable
private fun PosterPhotoTile(
    uri: Uri,
    modifier: Modifier = Modifier,
) {
    AsyncImage(
        model = uri,
        contentDescription = "Trip Photo",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(CholoMintSurface),
    )
}

@Composable
private fun SavedSegmentTab(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) CholoCardSurface else CholoSurfaceContainer)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) CholoPrimary else CholoOnSurfaceVariant,
        )
    }
}

@Composable
private fun EmptyStateCard(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CholoCardSurface,
        border = BorderStroke(1.dp, CholoOutlineVariant),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = CholoOnSurfaceVariant,
            )
        }
    }
}
