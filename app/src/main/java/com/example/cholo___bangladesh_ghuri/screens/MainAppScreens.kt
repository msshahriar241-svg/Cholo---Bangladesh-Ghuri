package com.example.cholo___bangladesh_ghuri.screens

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
import com.example.cholo___bangladesh_ghuri.data.local.TripEntity
import com.example.cholo___bangladesh_ghuri.ui.itinerary.ItineraryViewModel
import com.example.cholo___bangladesh_ghuri.ui.planner.PopularDestination
import com.example.cholo___bangladesh_ghuri.ui.planner.PopularDestinationsRow
import com.example.cholo___bangladesh_ghuri.ui.planner.TripPlannerViewModel
import com.example.cholo___bangladesh_ghuri.ui.planner.bleed
import com.example.cholo___bangladesh_ghuri.ui.saved.SavedTab
import com.example.cholo___bangladesh_ghuri.ui.saved.SavedViewModel
import com.example.cholo___bangladesh_ghuri.ui.theme.*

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
                    tr("Let's explore\nBangladesh.", "চলুন ঘুরে দেখি\nবাংলাদেশ।"),
                    fontSize = 29.sp,
                    fontFamily = FontFamily.Serif,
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

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                InfoCard(
                    tr("My Itinerary", "আমার সময়সূচি"),
                    tr("View your travel schedule", "আপনার ভ্রমণের সময়সূচি দেখুন"),
                    Modifier.weight(1f).clickable { onItinerary() }
                )
                InfoCard(
                    tr("Plan Trip", "ভ্রমণ পরিকল্পনা"),
                    tr("Create a new adventure", "নতুন অভিযান তৈরি করুন"),
                    Modifier.weight(1f).clickable { onPlan() }
                )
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

@Composable
fun ItineraryScreen(iv: ItineraryViewModel, onPlan: () -> Unit) {
    val st by iv.uiState.collectAsStateWithLifecycle()
    val trip = st.trip
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        AppHeader(tr("YOUR TRAVEL SCHEDULE", "আপনার ভ্রমণের সময়সূচি"))
        Column(Modifier.padding(horizontal = 22.dp)) {
            Text(tr("Trip Itinerary", "ভ্রমণ সময়সূচি"), fontSize = 27.sp, fontFamily = FontFamily.Serif, color = CholoColors.text)
            Text(tr("Explore your trip, one day at a time.", "দিন ধরে ধরে আপনার ভ্রমণ ঘুরে দেখুন।"), fontSize = 13.sp, color = CholoColors.grey)
            Spacer(Modifier.height(18.dp))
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
                ChoiceRow(
                    (1..st.totalDays).map { "Day $it" },
                    "Day ${st.selectedDay}",
                    displayText = { o ->
                        val n = o.removePrefix("Day ").toInt()
                        tr("Day $n", "${bnNum(n)} দিন")
                    }
                ) { iv.selectDay(it.removePrefix("Day ").toInt()) }
                Spacer(Modifier.height(16.dp))
                InfoCard(
                    trip.title,
                    tr(
                        "Estimated ৳${st.estimatedCostBdt} of ৳${st.budgetBdt}\n${st.weatherLabel}\nScheduled around prayer times",
                        "আনুমানিক ৳${bnNum(st.estimatedCostBdt)} / ৳${bnNum(st.budgetBdt)}\n${st.weatherLabel}\nনামাজের সময় বিবেচনায় সাজানো"
                    ),
                    Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))
                val acts = st.activities.filter { it.dayNumber == st.selectedDay }
                acts.forEachIndexed { i, a ->
                    TimelineRow(i + 1, hm(a.startMinuteOfDay) + " - " + hm(a.endMinuteOfDay), a.title, a.locationName, i == acts.lastIndex)
                }
                Spacer(Modifier.height(8.dp))
                SectionTitle(tr("Add a stop", "একটি স্টপ যোগ করুন"))
                SimpleField(
                    st.aiPrompt,
                    { iv.onAiPromptChange(it) },
                    tr("Try: lunch, tea, museum, sunset", "যেমন: খাবার, চা, জাদুঘর, সূর্যাস্ত")
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { iv.refineDayWithPrompt(st.selectedDay, st.aiPrompt) },
                    colors = ButtonDefaults.buttonColors(containerColor = CholoColors.accent)
                ) { Text(tr("Add to this day", "এই দিনে যোগ করুন")) }
                st.aiStatusMessage?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, fontSize = 12.sp, color = CholoColors.accent)
                }
                Spacer(Modifier.height(22.dp))
                SectionTitle(tr("Packing List", "প্যাকিং তালিকা"))
                st.packingItems.forEach { p ->
                    Row(
                        Modifier.fillMaxWidth().padding(bottom = 8.dp).clip(RoundedCornerShape(14.dp))
                            .background(CholoColors.card).clickable { iv.togglePackingItem(p) }.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(18.dp).clip(RoundedCornerShape(5.dp))
                                .background(if (p.isPacked) CholoColors.accent else CholoColors.soft)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(p.name, fontSize = 13.sp, color = if (p.isPacked) CholoColors.grey else CholoColors.text)
                    }
                }
            }
            Spacer(Modifier.height(25.dp))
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