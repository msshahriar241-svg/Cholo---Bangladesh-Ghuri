package com.example.cholo.ui.explore

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cholo.core.i18n.CholoStrings
import com.example.cholo.ui.auth.LanguageTogglePill
import com.example.cholo.ui.common.CholoNetworkImage
import com.example.cholo.ui.theme.CholoCardSurface
import com.example.cholo.ui.theme.CholoError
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

private val travelStyles = listOf("Nature", "Culture", "Foodie", "Adventure", "Relaxed", "Family")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExploreScreen(
    onTripGenerated: (Long) -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: ExploreViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lang = uiState.language
    var showProfileSheet by remember { mutableStateOf(false) }

    LaunchedEffect(showProfileSheet) {
        if (showProfileSheet) {
            viewModel.refreshProfileAndCache()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CholoSurface)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Stitch Hero Banner with Deep Forest Sage Gradient + User Avatar + Search
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(CholoPrimaryDark, CholoPrimary, CholoPrimaryLight),
                    ),
                )
                .padding(horizontal = 16.dp, vertical = 18.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Surface(
                            shape = RoundedCornerShape(9999.dp),
                            color = CholoOnPrimary.copy(alpha = 0.16f),
                        ) {
                            Text(
                                text = CholoStrings.exploreHeroBadge(lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = CholoOnPrimary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = CholoStrings.exploreGreeting(lang),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = CholoOnPrimary,
                        )
                        Text(
                            text = CholoStrings.exploreSubtitle(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = CholoOnPrimary.copy(alpha = 0.86f),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(CholoCardSurface)
                            .clickable { showProfileSheet = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = uiState.userInitials,
                            style = MaterialTheme.typography.labelLarge,
                            color = CholoPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                // Destination Search inside Hero
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = CholoStrings.searchPlaceholder(lang),
                            color = CholoOnSurfaceVariant,
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Outlined.Search, contentDescription = null, tint = CholoPrimary)
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CholoCardSurface,
                        unfocusedContainerColor = CholoCardSurface,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                    ),
                )
            }
        }

        // Popular Bangladesh Destinations with Scenic Photo Headers
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = CholoStrings.popularInBd(lang),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = CholoOnSurface,
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(end = 4.dp),
            ) {
                items(uiState.popularDestinations, key = { it.id }) { dest ->
                    val isSelected = uiState.selectedDestination.equals(dest.name, ignoreCase = true)
                    Surface(
                        modifier = Modifier
                            .width(204.dp)
                            .clickable { viewModel.selectDestination(dest.name) },
                        shape = RoundedCornerShape(18.dp),
                        color = CholoCardSurface,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) CholoPrimary else CholoOutlineVariant,
                        ),
                        shadowElevation = if (isSelected) 3.dp else 1.dp,
                    ) {
                        Column {
                            // Full-bleed scenic photo header with dark bottom gradient + badges
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(118.dp),
                            ) {
                                CholoNetworkImage(
                                    url = dest.imageUrl,
                                    contentDescription = dest.name,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.Black.copy(alpha = 0.08f),
                                                    Color.Black.copy(alpha = 0.65f),
                                                ),
                                            ),
                                        ),
                                )

                                // Top-right BDT Price Pill
                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp),
                                    shape = RoundedCornerShape(9999.dp),
                                    color = CholoPrimary.copy(alpha = 0.92f),
                                ) {
                                    Text(
                                        text = "৳${dest.estimatedBudgetBdt}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = CholoOnPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }

                                // Bottom-left Location Badge
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.LocationOn,
                                        contentDescription = null,
                                        tint = CholoOnPrimary,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = dest.district,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CholoOnPrimary,
                                        fontWeight = FontWeight.Medium,
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = dest.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = CholoOnSurface,
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(9999.dp),
                                        color = CholoMintSurface,
                                    ) {
                                        Text(
                                            text = dest.tag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CholoPrimary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = dest.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CholoOnSurfaceVariant,
                                    maxLines = 2,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Trip Parameters Card (Days Stepper + BDT Budget + Travel Style Chips)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp),
            color = CholoCardSurface,
            border = BorderStroke(1.dp, CholoOutlineVariant),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // 1-7 Day Stepper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = CholoStrings.tripDuration(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = CholoOnSurface,
                        )
                        Text(
                            text = CholoStrings.oneToSevenDays(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = CholoOnSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(9999.dp),
                        color = CholoMintSurface,
                        border = BorderStroke(1.dp, CholoOutlineVariant),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                        ) {
                            IconButton(
                                onClick = viewModel::decrementDays,
                                enabled = uiState.days > 1,
                                modifier = Modifier.size(34.dp),
                            ) {
                                Icon(
                                    Icons.Outlined.Remove,
                                    contentDescription = "Decrease days",
                                    tint = if (uiState.days > 1) CholoPrimary else CholoOnSurfaceVariant,
                                )
                            }
                            Text(
                                text = CholoStrings.daysSuffix(lang, uiState.days),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CholoPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp),
                            )
                            IconButton(
                                onClick = viewModel::incrementDays,
                                enabled = uiState.days < 7,
                                modifier = Modifier.size(34.dp),
                            ) {
                                Icon(
                                    Icons.Outlined.Add,
                                    contentDescription = "Increase days",
                                    tint = if (uiState.days < 7) CholoPrimary else CholoOnSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = CholoOutlineVariant)

                // BDT Budget Input
                OutlinedTextField(
                    value = uiState.budgetInput,
                    onValueChange = viewModel::onBudgetChange,
                    label = { Text(CholoStrings.tripBudgetLabel(lang)) },
                    prefix = {
                        Text(
                            text = "৳ ",
                            fontWeight = FontWeight.Bold,
                            color = CholoPrimary,
                        )
                    },
                    supportingText = { Text(CholoStrings.budgetSupporting(lang)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )

                // Travel Style Chips
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = CholoStrings.travelStyle(lang),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = CholoOnSurface,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        travelStyles.forEach { style ->
                            val selected = uiState.selectedStyles.contains(style)
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.toggleStyle(style) },
                                label = { Text(CholoStrings.styleLabel(lang, style)) },
                                shape = RoundedCornerShape(9999.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CholoPrimary,
                                    selectedLabelColor = CholoOnPrimary,
                                    containerColor = CholoMintSurface,
                                    labelColor = CholoOnSecondaryContainer,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = CholoOutlineVariant,
                                    selectedBorderColor = CholoPrimary,
                                ),
                            )
                        }
                    }
                }
            }
        }

        // Generate AI Itinerary CTA
        Button(
            onClick = { viewModel.generateItinerary(onTripGenerated) },
            enabled = !uiState.isGenerating,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CholoPrimary,
                contentColor = CholoOnPrimary,
            ),
        ) {
            Icon(Icons.Outlined.AutoAwesome, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (uiState.isGenerating) {
                    CholoStrings.generatingBtn(lang)
                } else {
                    CholoStrings.generateItineraryBtn(lang)
                },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
    }

    if (showProfileSheet) {
        ModalBottomSheet(
            onDismissRequest = { showProfileSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = CholoCardSurface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = CholoStrings.profileSettingsTitle(lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = CholoOnSurface,
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(CholoPrimary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = uiState.userInitials,
                            style = MaterialTheme.typography.titleMedium,
                            color = CholoOnPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Column {
                        Text(
                            text = uiState.userName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CholoOnSurface,
                        )
                        Text(
                            text = uiState.userEmail,
                            style = MaterialTheme.typography.bodySmall,
                            color = CholoOnSurfaceVariant,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CholoMintSurface,
                    border = BorderStroke(1.dp, CholoOutlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = CholoStrings.savedTripsLabel(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = CholoOnSecondaryContainer,
                        )
                        Text(
                            text = "${uiState.savedTripsCount}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = CholoPrimary,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = CholoStrings.languageLabel(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CholoOnSurface,
                    )
                    LanguageTogglePill(
                        selectedLanguage = lang,
                        onSelectLanguage = viewModel::setLanguage,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = CholoStrings.offlineCacheLabel(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = CholoOnSurface,
                        )
                        Text(
                            text = uiState.cacheSizeLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = CholoOnSurfaceVariant,
                        )
                    }
                    OutlinedButton(
                        onClick = viewModel::clearOfflineCache,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CholoOutlineVariant),
                    ) {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(CholoStrings.clearCacheBtn(lang))
                    }
                }

                HorizontalDivider(color = CholoOutlineVariant)

                OutlinedButton(
                    onClick = {
                        showProfileSheet = false
                        viewModel.logOut(onLoggedOut)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CholoError),
                ) {
                    Icon(Icons.Outlined.Logout, contentDescription = null, tint = CholoError)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(CholoStrings.logOutBtn(lang), color = CholoError)
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
