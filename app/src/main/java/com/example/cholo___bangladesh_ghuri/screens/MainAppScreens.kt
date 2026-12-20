package com.example.cholo___bangladesh_ghuri.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.ui.platform.LocalContext
import com.example.cholo___bangladesh_ghuri.data.local.TripEntity
import com.example.cholo___bangladesh_ghuri.ui.itinerary.ItineraryViewModel
import com.example.cholo___bangladesh_ghuri.ui.planner.PopularDestination
import com.example.cholo___bangladesh_ghuri.ui.planner.PopularDestinationsRow
import com.example.cholo___bangladesh_ghuri.ui.planner.TripPlannerViewModel
import com.example.cholo___bangladesh_ghuri.ui.planner.bleed
import com.example.cholo___bangladesh_ghuri.ui.saved.SavedTab
import com.example.cholo___bangladesh_ghuri.ui.saved.SavedViewModel
import com.example.cholo___bangladesh_ghuri.ui.theme.*
import com.example.cholo___bangladesh_ghuri.data.local.ActivityItemEntity
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.cholo___bangladesh_ghuri.ui.itinerary.ItineraryViewMode
import com.example.cholo___bangladesh_ghuri.data.remote.BangladeshCoordinates
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
// MAIN APP

@Composable
fun MainAppScreen(username: String, phone: String, onLogout: () -> Unit) {
    val plan: TripPlannerViewModel = viewModel()
    val iv: ItineraryViewModel = viewModel()
    val sv: SavedViewModel = viewModel()
    val ps by plan.s.collectAsStateWithLifecycle()
    val bn = LocalSettings.current.isBangla
    LaunchedEffect(bn) {
        iv.isBn = bn
        sv.isBn = bn
    }
    var selectedTab by remember { mutableStateOf("Home") }
    // Back from any tab returns to Home first
    BackHandler(enabled = selectedTab != "Home") { selectedTab = "Home" }

    Scaffold(
        containerColor = CholoColors.background,
        bottomBar = {
            NavigationBar(
                containerColor = CholoColors.card
            ) {
                val tabs = listOf(
                    "Home", "Plan", "Itinerary", "Saved", "Profile"
                )

                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = {
                            Text(
                                when (tab) {
                                    "Home" -> "H"
                                    "Plan" -> "+"
                                    "Itinerary" -> "T"
                                    "Saved" -> "S"
                                    else -> "P"
                                },
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        label = {
                            val tabLabel = when (tab) {
                                "Home" -> tr("Home", "হোম")
                                "Plan" -> tr("Plan", "পরিকল্পনা")
                                "Itinerary" -> tr("Itinerary", "সময়সূচি")
                                "Saved" -> tr("Saved", "সংরক্ষিত")
                                else -> tr("Profile", "প্রোফাইল")
                            }
                            Text(tabLabel, fontSize = 10.sp)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CholoColors.accent,
                            selectedTextColor = CholoColors.accent,
                            indicatorColor = CholoColors.soft,
                            unselectedIconColor = CholoColors.grey,
                            unselectedTextColor = CholoColors.grey
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (selectedTab) {
                "Home" -> HomeScreen(
                    items = ps.popular,
                    picked = ps.picked,
                    onPick = { plan.pick(it.name); selectedTab = "Plan" },
                    onPlan = { selectedTab = "Plan" },
                    onItinerary = { selectedTab = "Itinerary" }
                )
                "Plan" -> PlanScreen(
                    initial = ps.picked,
                    busy = ps.busy,
                    onGenerate = { dest, days, budget, styles ->
                        plan.generate(dest, days, budget, styles) { selectedTab = "Itinerary" }
                    }
                )
                "Itinerary" -> ItineraryScreen(iv) { selectedTab = "Plan" }
                "Saved" -> SavedScreen(sv) { trip -> iv.openTrip(trip); selectedTab = "Itinerary" }
                "Profile" -> ProfileScreen(username, phone, onLogout)
            }
        }
    }
}

// COMMON COMPONENTS

@Composable
fun AppHeader(
    subtitle: String,
    title: String = "Cholo"
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 27.sp,
                fontWeight = FontWeight.Normal,
                fontFamily = TitleFont,
                color = CholoColors.accent
            )
            Text(
                subtitle,
                fontSize = 11.sp,
                color = CholoColors.grey,
                letterSpacing = 1.sp
            )
        }
        Spacer(Modifier.width(12.dp))
        HeaderActions()
    }
}

@Composable
fun SectionTitle(title: String, action: String = "") {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            fontSize = 19.sp,
            fontWeight = FontWeight.SemiBold,
            color = CholoColors.text
        )
        if (action.isNotEmpty()) {
            Text(action, fontSize = 12.sp, color = CholoColors.accent)
        }
    }
}

@Composable
fun InfoCard(
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(CholoColors.card)
            .padding(16.dp)
    ) {
        Text(
            title,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = CholoColors.text
        )
        Spacer(Modifier.height(6.dp))
        Text(
            description,
            fontSize = 12.sp,
            color = CholoColors.grey,
            lineHeight = 18.sp
        )
    }
}

// HOME SCREEN

@Composable
fun HomeScreen(
    items: List<PopularDestination>,
    picked: String,
    onPick: (PopularDestination) -> Unit,
    onPlan: () -> Unit,
    onItinerary: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AppHeader(tr("BANGLADESH GHURI", "বাংলাদেশ ঘুরি"))

        Column(Modifier.padding(horizontal = 22.dp)) {
            Text(
                tr("Hello, Traveler!", "হ্যালো, ভ্রমণকারী!"),
                fontSize = 26.sp,
                fontFamily = FontFamily.Serif,
                color = CholoColors.text
            )
            Text(
                tr("Where would you like to explore today?", "আজ আপনি কোথায় ঘুরতে চান?"),
                fontSize = 13.sp,
                color = CholoColors.grey
            )

            Spacer(Modifier.height(20.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(23.dp))
                    .background(CholoColors.accent)
                    .clickable { onPlan() }
                    .padding(22.dp)
            ) {
                Text(
                    tr("YOUR NEXT ADVENTURE", "আপনার পরবর্তী অভিযান"),
                    fontSize = 10.sp,
                    color = CholoColors.card.copy(alpha = 0.8f),
                    letterSpacing = 1.5.sp
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    tr("Let's explore", "চলুন ঘুরে দেখি"),
                    fontSize = 29.sp,
                    fontFamily = FontFamily.Serif,
                    color = CholoColors.card,
                    lineHeight = 35.sp
                )
                Text(
                    tr("Bangladesh", "বাংলাদেশ।"),
                    fontSize = 29.sp,
                    fontFamily = TitleFont, fontWeight = FontWeight.Normal,
                    color = CholoColors.card,
                    lineHeight = 35.sp
                )
                Spacer(Modifier.height(18.dp))

                Button(
                    onClick = onPlan,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CholoColors.card,
                        contentColor = CholoColors.accent
                    )
                ) {
                    Text(tr("Plan a Trip", "ভ্রমণ পরিকল্পনা করুন"))
                }
            }

            Spacer(Modifier.height(26.dp))

            SectionTitle(tr("Popular Destinations", "জনপ্রিয় গন্তব্য"))

            PopularDestinationsRow(items, picked, onPick, Modifier.bleed(22.dp))

            Spacer(Modifier.height(12.dp))

            SectionTitle(tr("Quick Access", "দ্রুত অ্যাক্সেস"))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf(
                    tr("Plan a Trip", "ভ্রমণ পরিকল্পনা") to onPlan,
                    tr("My Itinerary", "আমার সময়সূচি") to onItinerary
                ).forEach { (label, go) ->
                    Box(
                        Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                            .background(CholoColors.card).clickable { go() }.padding(18.dp),
                        contentAlignment = Alignment.Center
                    ) { Text(label, color = CholoColors.accent, fontWeight = FontWeight.Bold) }
                }
            }

            Spacer(Modifier.height(25.dp))
        }
    }
}

// PLAN A TRIP SCREEN

@Composable
fun PlanScreen(
    initial: String,
    busy: Boolean,
    onGenerate: (String, Int, Int, Set<String>) -> Unit
) {
    var destination by remember(initial) { mutableStateOf(initial) }
    var days by remember { mutableStateOf("3 Days") }
    var budget by remember { mutableStateOf("5,000 - 10,000") }
    var style by remember { mutableStateOf("Relaxed") }
    var interests by remember { mutableStateOf("Nature") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AppHeader(tr("CREATE YOUR NEXT ADVENTURE", "আপনার পরবর্তী অভিযান তৈরি করুন"))

        Column(Modifier.padding(horizontal = 22.dp)) {
            Text(
                tr("Plan Your Trip", "আপনার ভ্রমণ পরিকল্পনা করুন"),
                fontSize = 27.sp,
                fontFamily = FontFamily.Serif,
                color = CholoColors.text
            )
            Text(
                tr("Tell us what your perfect trip looks like.", "আপনার পছন্দের ভ্রমণ কেমন হবে তা জানান।"),
                fontSize = 13.sp,
                color = CholoColors.grey
            )

            Spacer(Modifier.height(22.dp))

            FormLabel(tr("Destination", "গন্তব্য"))
            SimpleField(
                destination,
                { destination = it },
                tr("Where do you want to go?", "আপনি কোথায় যেতে চান?")
            )

            Spacer(Modifier.height(18.dp))
            FormLabel(tr("Trip Duration", "ভ্রমণের সময়কাল"))
            ChoiceRow(
                listOf("1 Day", "3 Days", "5 Days", "7 Days"),
                days,
                displayText = { option ->
                    when (option) {
                        "1 Day" -> tr("1 Day", "১ দিন")
                        "3 Days" -> tr("3 Days", "৩ দিন")
                        "5 Days" -> tr("5 Days", "৫ দিন")
                        else -> tr("7 Days", "৭ দিন")
                    }
                }
            ) { days = it }

            Spacer(Modifier.height(18.dp))
            FormLabel(tr("Estimated Budget", "আনুমানিক বাজেট"))
            ChoiceRow(
                listOf("Under 5,000", "5,000 - 10,000", "10,000+"),
                budget,
                displayText = { option ->
                    when (option) {
                        "Under 5,000" -> tr("Under 5,000", "৫,০০০-এর নিচে")
                        "5,000 - 10,000" -> tr("5,000 - 10,000", "৫,০০০ - ১০,০০০")
                        else -> tr("10,000+", "১০,০০০+")
                    }
                }
            ) { budget = it }

            Spacer(Modifier.height(18.dp))
            FormLabel(tr("Travel Style", "ভ্রমণের ধরন"))
            ChoiceRow(
                listOf("Relaxed", "Adventure", "Family"),
                style,
                displayText = { option ->
                    when (option) {
                        "Relaxed" -> tr("Relaxed", "আরামদায়ক")
                        "Adventure" -> tr("Adventure", "অভিযান")
                        else -> tr("Family", "পারিবারিক")
                    }
                }
            ) { style = it }

            Spacer(Modifier.height(18.dp))
            FormLabel(tr("Interests", "আগ্রহ"))
            ChoiceRow(
                listOf("Nature", "Food", "Culture", "History"),
                interests,
                displayText = { option ->
                    when (option) {
                        "Nature" -> tr("Nature", "প্রকৃতি")
                        "Food" -> tr("Food", "খাবার")
                        "Culture" -> tr("Culture", "সংস্কৃতি")
                        else -> tr("History", "ইতিহাস")
                    }
                }
            ) { interests = it }

            Spacer(Modifier.height(25.dp))

            Button(
                onClick = {
                    val n = days.takeWhile { it.isDigit() }.toIntOrNull() ?: 3
                    val b = when (budget) {
                        "Under 5,000" -> 5000
                        "5,000 - 10,000" -> 10000
                        else -> 15000
                    }
                    onGenerate(destination, n, b, setOf(style, interests))
                },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CholoColors.accent),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(if (busy) tr("Generating...", "তৈরি হচ্ছে...") else tr("Generate My Itinerary", "আমার সময়সূচি তৈরি করুন"))
            }

            Spacer(Modifier.height(25.dp))
        }
    }
}

@Composable
fun FormLabel(text: String) {
    Text(
        text,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = CholoColors.text
    )
    Spacer(Modifier.height(8.dp))
}

@Composable
fun SimpleField(
    value: String,
    onChange: (String) -> Unit,
    hint: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CholoColors.card)
            .padding(16.dp)
    ) {
        Box {
            if (value.isEmpty()) {
                Text(hint, color = CholoColors.grey, fontSize = 13.sp)
            }
            BasicTextField(
                value = value,
                onValueChange = onChange,
                textStyle = TextStyle(
                    color = CholoColors.text,
                    fontSize = 13.sp
                ),
                singleLine = true
            )
        }
    }
}

@Composable
fun ChoiceRow(
    options: List<String>,
    selected: String,
    displayText: @Composable (String) -> String = { it },
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.chunked(2).forEach { rowOptions ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowOptions.forEach { option ->
                    val active = option == selected
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) CholoColors.soft else CholoColors.card)
                            .border(
                                1.dp,
                                if (active) CholoColors.accent else Color.Transparent,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelect(option) }
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            displayText(option),
                            fontSize = 11.sp,
                            color = if (active) DarkSage else CholoColors.grey
                        )
                    }
                }
                if (rowOptions.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

// HELPERS

fun bnNum(n: Int) = n.toString().map { '০' + (it - '0') }.joinToString("")

@Composable
fun hm(m: Int): String {
    val s = "%02d:%02d".format(m / 60, m % 60)
    return if (LocalSettings.current.isBangla) s.map { if (it.isDigit()) '০' + (it - '0') else it }.joinToString("") else s
}

@Composable
fun TimelineRow(n: Int, time: String, title: String, place: String, last: Boolean) {
    Row(Modifier.padding(bottom = 14.dp), verticalAlignment = Alignment.Top) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(34.dp).clip(CircleShape).background(CholoColors.soft), contentAlignment = Alignment.Center) {
                Text("$n", color = CholoColors.accent, fontWeight = FontWeight.Bold)
            }
            if (!last) Box(Modifier.width(2.dp).height(45.dp).background(CholoColors.soft))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f).clip(RoundedCornerShape(15.dp)).background(CholoColors.card).padding(15.dp)) {
            Text(time, fontSize = 11.sp, color = CholoColors.accent, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text(title, fontSize = 14.sp, color = CholoColors.text)
            Text(place, fontSize = 11.sp, color = CholoColors.grey)
        }
    }
}

// ITINERARY SCREEN
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItineraryScreen(iv: ItineraryViewModel, onPlan: () -> Unit) {
    val st by iv.uiState.collectAsStateWithLifecycle()
    val trip = st.trip
    val ctx = LocalContext.current
    var chat by remember { mutableStateOf(false) }
    var pack by remember { mutableStateOf(false) }
    var newItem by remember { mutableStateOf("") }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            AppHeader(tr("YOUR TRAVEL SCHEDULE", "আপনার ভ্রমণের সময়সূচি"))
            Column(Modifier.padding(horizontal = 22.dp)) {
                if (trip == null) {
                    InfoCard(
                        tr("No itinerary yet", "এখনো কোনো সময়সূচি নেই"),
                        tr("Plan a trip and it will appear here.", "একটি ভ্রমণ পরিকল্পনা করুন, এখানে দেখা যাবে।"),
                        Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(onClick = onPlan, colors = ButtonDefaults.buttonColors(containerColor = CholoColors.accent)) {
                        Text(tr("Plan a Trip", "ভ্রমণ পরিকল্পনা করুন"))
                    }
                } else {
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                            .background(CholoColors.accent).padding(18.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                            Column(Modifier.weight(1f)) {
                                Text(trip.title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(
                                    tr("৳${st.estimatedCostBdt} est. / ৳${st.budgetBdt} budget", "৳${bnNum(st.estimatedCostBdt)} আনুমানিক / ৳${bnNum(st.budgetBdt)} বাজেট"),
                                    fontSize = 13.sp, color = Color.White
                                )
                                Text(st.weatherLabel + " · " + st.prayerConflictStatus, fontSize = 12.sp, color = Color.White)
                            }
                            ShareIconButton {
                                val body = buildString {
                                    append(trip.title).append("\n")
                                    st.activities.groupBy { it.dayNumber }.toSortedMap().forEach { (d, list) ->
                                        append("\nDay $d\n")
                                        list.sortedBy { it.startMinuteOfDay }.forEach {
                                            append("%02d:%02d".format(it.startMinuteOfDay / 60, it.startMinuteOfDay % 60)).append(" ").append(it.title).append("\n")
                                        }
                                    }
                                }
                                val i = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, body)
                                ctx.startActivity(Intent.createChooser(i, null))
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        HeaderChip(tr("Packing", "প্যাকিং")) { pack = true }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        (1..st.totalDays).forEach { d ->
                            val on = d == st.selectedDay
                            Box(
                                Modifier.clip(RoundedCornerShape(20.dp))
                                    .background(if (on) CholoColors.accent else CholoColors.card)
                                    .clickable { iv.selectDay(d) }
                                    .padding(horizontal = 18.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    tr("Day $d", "${bnNum(d)} দিন"),
                                    fontSize = 13.sp, color = if (on) Color.White else CholoColors.text
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    val acts = st.activities.filter { it.dayNumber == st.selectedDay }.sortedBy { it.startMinuteOfDay }
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(CholoColors.soft).padding(4.dp)
                    ) {
                        listOf(
                            ItineraryViewMode.TIMELINE to tr("Timeline", "সময়সূচি"),
                            ItineraryViewMode.MAP to tr("Map View", "মানচিত্র")
                        ).forEach { (mode, label) ->
                            val on = st.viewMode == mode
                            Box(
                                Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                                    .background(if (on) Color.White else Color.Transparent)
                                    .clickable { iv.setViewMode(mode) }.padding(vertical = 11.dp),
                                contentAlignment = Alignment.Center
                            ) { Text(label, fontSize = 14.sp, color = if (on) CholoColors.accent else CholoColors.grey) }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    if (st.viewMode == ItineraryViewMode.MAP) TripMap(acts, trip.destination)
                    else acts.forEachIndexed { i, a -> StopCard(i + 1, a, i == acts.lastIndex) }
                    Spacer(Modifier.height(90.dp))
                }
            }
        }
        if (trip != null) {
            FloatingActionButton(
                onClick = { chat = true },
                containerColor = CholoColors.accent,
                modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)
            ) { Text("AI", color = Color.White, fontWeight = FontWeight.Bold) }
        }
    }

    if (chat) {
        ModalBottomSheet(onDismissRequest = { chat = false }) {
            Column(Modifier.padding(horizontal = 22.dp).padding(bottom = 28.dp)) {
                Text(tr("Ask Cholo AI to refine Day ${st.selectedDay}", "দিন ${bnNum(st.selectedDay)} বদলাতে Cholo AI-কে বলুন"), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = CholoColors.text)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "Add local food" to "স্থানীয় খাবার",
                        "Swap to indoor" to "ইনডোরে বদলান",
                        "Add tea break" to "চায়ের বিরতি",
                        "Make today less busy" to "দিনটি হালকা করুন"
                    ).forEach { (en, bn) ->
                        HeaderChip(tr(en, bn), dark = true) { iv.askAi(st.selectedDay, en) }
                    }
                }
                Spacer(Modifier.height(12.dp))
                SimpleField(st.aiPrompt, { iv.onAiPromptChange(it) }, tr("Ask Cholo AI...", "Cholo AI-কে জিজ্ঞাসা করুন..."))
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { iv.askAi(st.selectedDay, st.aiPrompt) },
                    enabled = !st.chatBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = CholoColors.accent)
                ) { Text(if (st.chatBusy) tr("Thinking...", "ভাবছি...") else tr("Send", "পাঠান")) }
                st.aiStatusMessage?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, fontSize = 12.sp, color = CholoColors.accent)
                }
            }
        }
    }

    if (pack) {
        ModalBottomSheet(onDismissRequest = { pack = false }) {
            Column(Modifier.padding(horizontal = 22.dp).padding(bottom = 28.dp)) {
                Text(tr("Packing Checklist", "প্যাকিং তালিকা"), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = CholoColors.text)
                Spacer(Modifier.height(12.dp))
                SimpleField(newItem, { newItem = it }, tr("Add item (e.g. Umbrella)", "আইটেম যোগ করুন"))
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { iv.addPackingItem(newItem); newItem = "" },
                    colors = ButtonDefaults.buttonColors(containerColor = CholoColors.accent)
                ) { Text(tr("Add", "যোগ করুন")) }
                Spacer(Modifier.height(10.dp))
                Column(Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState())) {
                    st.packingItems.forEach { p ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(20.dp).clip(RoundedCornerShape(5.dp))
                                    .background(if (p.isPacked) CholoColors.accent else CholoColors.soft)
                                    .clickable { iv.togglePackingItem(p) }
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(p.name, fontSize = 14.sp, color = if (p.isPacked) CholoColors.grey else CholoColors.text)
                                Text(p.category, fontSize = 11.sp, color = CholoColors.grey)
                            }
                            Text(
                                tr("Delete", "মুছুন"), fontSize = 12.sp, color = CholoColors.accent,
                                modifier = Modifier.clickable { iv.deletePackingItem(p) }.padding(6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderChip(label: String, dark: Boolean = false, onClick: () -> Unit) {
    Box(
        Modifier.clip(RoundedCornerShape(20.dp))
            .background(if (dark) CholoColors.soft else Color.White.copy(alpha = 0.2f))
            .clickable { onClick() }.padding(horizontal = 16.dp, vertical = 8.dp)
    ) { Text(label, fontSize = 13.sp, color = if (dark) CholoColors.accent else Color.White) }
}

@Composable
private fun StopCard(n: Int, a: ActivityItemEntity, last: Boolean) {
    val s = a.title.lowercase()
    val prayer = "prayer" in s
    val meal = !prayer && listOf("lunch", "dinner", "breakfast", "platter", "bhuna", "tea", "pitha").any { it in s }
    val bg = when {
        prayer -> CholoColors.soft
        meal -> Color(0xFFFFEFD9)
        else -> CholoColors.card
    }
    Row(Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
        Box(Modifier.size(34.dp).clip(CircleShape).background(CholoColors.soft), contentAlignment = Alignment.Center) {
            Text("$n", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CholoColors.accent)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).background(bg).padding(14.dp)) {
            Text(hm(a.startMinuteOfDay) + " - " + hm(a.endMinuteOfDay), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CholoColors.accent)
            Spacer(Modifier.height(4.dp))
            Text(a.title, fontSize = 15.sp, color = CholoColors.text)
            if (!prayer) Text(a.locationName, fontSize = 12.sp, color = CholoColors.grey)
        }
    }
}

// SAVED PLACES SCREEN

@Composable
fun SavedScreen(sv: SavedViewModel, onOpenTrip: (TripEntity) -> Unit) {
    val st by sv.uiState.collectAsStateWithLifecycle()
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(4)) { sv.setPosterPhotos(it) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        AppHeader(tr("YOUR PERSONAL COLLECTION", "আপনার ব্যক্তিগত সংগ্রহ"))
        Column(Modifier.padding(horizontal = 22.dp)) {
            Text(tr("Saved Places", "সংরক্ষিত স্থান"), fontSize = 27.sp, fontFamily = FontFamily.Serif, color = CholoColors.text)
            Text(tr("Your favorite places, all in one spot.", "আপনার পছন্দের স্থানগুলো এক জায়গায়।"), fontSize = 13.sp, color = CholoColors.grey)
            Spacer(Modifier.height(18.dp))
            ChoiceRow(
                listOf("Trips", "Places"),
                if (st.selectedTab == SavedTab.TRIPS) "Trips" else "Places",
                displayText = { o -> if (o == "Trips") tr("Trips", "ভ্রমণ") else tr("Places", "স্থান") }
            ) { sv.selectTab(if (it == "Trips") SavedTab.TRIPS else SavedTab.PLACES) }
            Spacer(Modifier.height(18.dp))
            if (st.selectedTab == SavedTab.TRIPS) {
                st.savedTrips.forEach { t ->
                    val n = (t.endDateEpochDay - t.startDateEpochDay + 1).toInt()
                    Row(
                        Modifier.fillMaxWidth().padding(bottom = 12.dp).clip(RoundedCornerShape(17.dp))
                            .background(CholoColors.card).clickable { onOpenTrip(t) }.padding(17.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(45.dp).clip(RoundedCornerShape(13.dp)).background(CholoColors.soft), contentAlignment = Alignment.Center) {
                            Text("T", color = CholoColors.accent, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f)) {
                            Text(t.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = CholoColors.text)
                            Text(
                                tr("$n days  |  ${sv.extractBudgetLabel(t)}", "${bnNum(n)} দিন  |  ${sv.extractBudgetLabel(t)}"),
                                fontSize = 11.sp,
                                color = CholoColors.grey
                            )
                        }
                        Text(
                            tr("Delete", "মুছুন"),
                            color = CholoColors.accent,
                            fontSize = 11.sp,
                            modifier = Modifier.clickable { sv.deleteTrip(t) }
                        )
                    }
                }
                if (st.savedTrips.isEmpty()) {
                    InfoCard(
                        tr("No saved trips", "কোনো সংরক্ষিত ভ্রমণ নেই"),
                        tr("Generated trips are saved here automatically.", "তৈরি করা ভ্রমণ এখানে নিজে থেকেই সংরক্ষিত হয়।"),
                        Modifier.fillMaxWidth()
                    )
                } else {
                    Spacer(Modifier.height(6.dp))
                    SectionTitle(tr("Trip Poster", "ভ্রমণ পোস্টার"))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { pick.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            colors = ButtonDefaults.buttonColors(containerColor = CholoColors.soft, contentColor = CholoColors.text)
                        ) { Text(tr("Pick photos", "ছবি বাছুন")) }
                        Button(
                            onClick = { sv.savePosterToGallery() },
                            colors = ButtonDefaults.buttonColors(containerColor = CholoColors.accent)
                        ) { Text(tr("Save poster", "পোস্টার সংরক্ষণ")) }
                    }
                    st.posterSaveMessage?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(it, fontSize = 12.sp, color = CholoColors.accent)
                    }
                }
            } else {
                st.bookmarkedPlaces.forEach { p ->
                    Row(
                        Modifier.fillMaxWidth().padding(bottom = 12.dp).clip(RoundedCornerShape(17.dp))
                            .background(CholoColors.card).padding(17.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(45.dp).clip(RoundedCornerShape(13.dp)).background(CholoColors.soft), contentAlignment = Alignment.Center) {
                            Text("S", color = CholoColors.accent, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f)) {
                            Text(p.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = CholoColors.text)
                            Text(p.district, fontSize = 11.sp, color = CholoColors.grey)
                        }
                        Text(
                            tr("Delete", "মুছুন"),
                            color = CholoColors.accent,
                            fontSize = 11.sp,
                            modifier = Modifier.clickable { sv.deletePlace(p) }
                        )
                    }
                }
            }
            Spacer(Modifier.height(25.dp))
        }
    }
}

// PROFILE SCREEN

@Composable
fun ProfileScreen(username: String, phone: String, onLogout: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AppHeader(tr("YOUR CHOLO ACCOUNT", "আপনার চলো অ্যাকাউন্ট"))

        Column(Modifier.padding(horizontal = 22.dp)) {
            Text(
                tr("My Profile", "আমার প্রোফাইল"),
                fontSize = 27.sp,
                fontFamily = FontFamily.Serif,
                color = CholoColors.text
            )

            Spacer(Modifier.height(20.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(CholoColors.card)
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier
                        .size(75.dp)
                        .clip(CircleShape)
                        .background(CholoColors.soft),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (username.isNotEmpty()) username.take(1).uppercase() else "T",
                        fontSize = 32.sp,
                        color = CholoColors.accent,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    if (username.isNotEmpty()) username else tr("Cholo Traveler", "চলো ভ্রমণকারী"),
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CholoColors.text
                )
                Text(
                    phone,
                    fontSize = 12.sp,
                    color = CholoColors.grey
                )
            }

            Spacer(Modifier.height(22.dp))

            SectionTitle(tr("Account Settings", "অ্যাকাউন্ট সেটিংস"))

            listOf(
                tr("Personal Information", "ব্যক্তিগত তথ্য"),
                tr("My Travel Preferences", "আমার ভ্রমণের পছন্দ"),
                tr("Packing Checklist", "প্যাকিং চেকলিস্ট"),
                tr("Notifications", "নোটিফিকেশন"),
                tr("About Cholo", "চলো সম্পর্কে")
            ).forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(CholoColors.card)
                        .clickable { }
                        .padding(17.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(item, fontSize = 13.sp, color = CholoColors.text)
                    Text("›", fontSize = 20.sp, color = CholoColors.accent)
                }
            }

            Spacer(Modifier.height(12.dp))

            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(15.dp)
            ) {
                Text(tr("Sign Out", "সাইন আউট"), color = CholoColors.accent)
            }

            Spacer(Modifier.height(25.dp))
        }
    }
}

@Composable
private fun TripMap(items: List<ActivityItemEntity>, dest: String) {
    val pins = items.filter { it.latitude != null && it.longitude != null }
    val (dLat, dLon) = BangladeshCoordinates.forDestination(dest)
    val ctx = LocalContext.current
    val lo = LocalLifecycleOwner.current.lifecycle
    val mv = remember {
        Configuration.getInstance().apply {
            userAgentValue = "CholoBangladeshGhuri/1.0 (CSE327 student project; ms.shahriar.241@northsouth.edu)"
            osmdroidBasePath = ctx.cacheDir
            osmdroidTileCache = ctx.cacheDir.resolve("tiles2")
        }
        MapView(ctx).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(12.0)
        }
    }
    DisposableEffect(lo) {
        val ob = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_RESUME) mv.onResume()
            if (e == Lifecycle.Event.ON_PAUSE) mv.onPause()
        }
        lo.addObserver(ob)
        onDispose { lo.removeObserver(ob); mv.onDetach() }
    }
    Column {
        AndroidView(
            factory = { mv },
            modifier = Modifier.fillMaxWidth().height(380.dp).clip(RoundedCornerShape(20.dp)),
            update = { m ->
                m.overlays.clear()
                val pts = if (pins.isEmpty()) listOf(GeoPoint(dLat, dLon)) else pins.map { GeoPoint(it.latitude!!, it.longitude!!) }
                val names = if (pins.isEmpty()) listOf(dest) else pins.mapIndexed { i, p -> "${i + 1}. ${p.title}" }
                pts.forEachIndexed { i, g ->
                    m.overlays.add(Marker(m).apply { position = g; title = names[i] })
                }
                if (pts.size > 1) m.post { m.zoomToBoundingBox(BoundingBox.fromGeoPoints(pts), true, 80) }
                else { m.controller.setZoom(if (pins.isEmpty()) 12.0 else 15.0); m.controller.setCenter(pts[0]) }
                m.invalidate()
            }
        )
        if (pins.isEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                tr(
                    "Showing the destination only. Exact stops appear for plans generated online with AI.",
                    "শুধু গন্তব্য দেখানো হচ্ছে। অনলাইনে AI দিয়ে তৈরি পরিকল্পনায় নির্দিষ্ট স্থান দেখা যাবে।"
                ),
                fontSize = 12.sp, color = CholoColors.grey
            )
        }
    }
}

@Composable
private fun ShareIconButton(onClick: () -> Unit) {
    Box(
        Modifier.size(40.dp).clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.2f)).clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(20.dp)) {
            val a = Offset(size.width * 0.2f, size.height * 0.5f)
            val b = Offset(size.width * 0.8f, size.height * 0.2f)
            val c = Offset(size.width * 0.8f, size.height * 0.8f)
            drawLine(Color.White, a, b, 3f)
            drawLine(Color.White, a, c, 3f)
            listOf(a, b, c).forEach { drawCircle(Color.White, size.width * 0.13f, it) }
        }
    }
}