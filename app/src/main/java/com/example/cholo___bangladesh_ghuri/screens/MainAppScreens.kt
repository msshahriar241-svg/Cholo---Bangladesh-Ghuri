package com.example.cholo___bangladesh_ghuri.screens

import androidx.activity.compose.BackHandler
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
import com.example.cholo___bangladesh_ghuri.ui.theme.*

// MAIN APP

@Composable
fun MainAppScreen(username: String, phone: String, onLogout: () -> Unit) {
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
                    onPlan = { selectedTab = "Plan" },
                    onItinerary = { selectedTab = "Itinerary" }
                )
                "Plan" -> PlanScreen()
                "Itinerary" -> ItineraryScreen()
                "Saved" -> SavedScreen()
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

            val destinations = listOf(
                tr("Cox's Bazar", "কক্সবাজার") to tr("Sea beach and coastal views", "সমুদ্র সৈকত ও উপকূলীয় দৃশ্য"),
                tr("Sylhet", "সিলেট") to tr("Tea gardens and green hills", "চা বাগান ও সবুজ পাহাড়"),
                tr("Sajek Valley", "সাজেক ভ্যালি") to tr("Clouds and mountain scenery", "মেঘ ও পাহাড়ের দৃশ্য"),
                tr("Sundarbans", "সুন্দরবন") to tr("Mangrove forest adventure", "ম্যানগ্রোভ বনের অভিযান")
            )

            destinations.forEach { item ->
                InfoCard(
                    item.first,
                    item.second,
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clickable { onPlan() }
                )
            }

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
fun PlanScreen() {
    var destination by remember { mutableStateOf("") }
    var days by remember { mutableStateOf("3 Days") }
    var budget by remember { mutableStateOf("5,000 - 10,000") }
    var style by remember { mutableStateOf("Relaxed") }
    var interests by remember { mutableStateOf("Nature") }
    var generated by remember { mutableStateOf(false) }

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
                onClick = { generated = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CholoColors.accent
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(tr("Generate My Itinerary", "আমার সময়সূচি তৈরি করুন"))
            }

            if (generated) {
                Spacer(Modifier.height(15.dp))
                val shownDestination = destination.ifBlank { tr("Not selected", "নির্বাচিত নয়") }
                val shownDays = when (days) {
                    "1 Day" -> tr("1 Day", "১ দিন")
                    "3 Days" -> tr("3 Days", "৩ দিন")
                    "5 Days" -> tr("5 Days", "৫ দিন")
                    else -> tr("7 Days", "৭ দিন")
                }
                val shownBudget = when (budget) {
                    "Under 5,000" -> tr("Under 5,000", "৫,০০০-এর নিচে")
                    "5,000 - 10,000" -> tr("5,000 - 10,000", "৫,০০০ - ১০,০০০")
                    else -> tr("10,000+", "১০,০০০+")
                }
                val shownStyle = when (style) {
                    "Relaxed" -> tr("Relaxed", "আরামদায়ক")
                    "Adventure" -> tr("Adventure", "অভিযান")
                    else -> tr("Family", "পারিবারিক")
                }
                val shownInterest = when (interests) {
                    "Nature" -> tr("Nature", "প্রকৃতি")
                    "Food" -> tr("Food", "খাবার")
                    "Culture" -> tr("Culture", "সংস্কৃতি")
                    else -> tr("History", "ইতিহাস")
                }

                InfoCard(
                    tr("Your trip details are ready", "আপনার ভ্রমণের তথ্য প্রস্তুত"),
                    tr(
                        "Destination: $shownDestination\nDuration: $shownDays\nBudget: $shownBudget\nStyle: $shownStyle\nInterest: $shownInterest\n\nAI itinerary generation will be connected later.",
                        "গন্তব্য: $shownDestination\nসময়কাল: $shownDays\nবাজেট: $shownBudget\nধরন: $shownStyle\nআগ্রহ: $shownInterest\n\nএআই সময়সূচি তৈরির সুবিধা পরে যুক্ত করা হবে।"
                    )
                )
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

// ITINERARY SCREEN

@Composable
fun ItineraryScreen() {
    var selectedDay by remember { mutableStateOf("Day 1") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AppHeader(tr("YOUR TRAVEL SCHEDULE", "আপনার ভ্রমণের সময়সূচি"))

        Column(Modifier.padding(horizontal = 22.dp)) {
            Text(
                tr("Trip Itinerary", "ভ্রমণ সময়সূচি"),
                fontSize = 27.sp,
                fontFamily = FontFamily.Serif,
                color = CholoColors.text
            )
            Text(
                tr("Explore your trip, one day at a time.", "দিন ধরে ধরে আপনার ভ্রমণ ঘুরে দেখুন।"),
                fontSize = 13.sp,
                color = CholoColors.grey
            )

            Spacer(Modifier.height(18.dp))

            ChoiceRow(
                listOf("Day 1", "Day 2", "Day 3"),
                selectedDay,
                displayText = { option ->
                    when (option) {
                        "Day 1" -> tr("Day 1", "১ম দিন")
                        "Day 2" -> tr("Day 2", "২য় দিন")
                        else -> tr("Day 3", "৩য় দিন")
                    }
                }
            ) { selectedDay = it }

            Spacer(Modifier.height(20.dp))

            InfoCard(
                tr("Cox's Bazar", "কক্সবাজার"),
                tr("3-day sample travel plan", "৩ দিনের নমুনা ভ্রমণ পরিকল্পনা")
            )

            Spacer(Modifier.height(16.dp))

            val schedule = when (selectedDay) {
                "Day 1" -> listOf(
                    tr("08:00 AM", "সকাল ০৮:০০") to tr("Hotel check-in and breakfast", "হোটেলে চেক-ইন ও সকালের নাস্তা"),
                    tr("10:00 AM", "সকাল ১০:০০") to tr("Explore Laboni Beach", "লাবণী বীচ ঘুরে দেখা"),
                    tr("01:00 PM", "দুপুর ০১:০০") to tr("Lunch and rest", "দুপুরের খাবার ও বিশ্রাম"),
                    tr("04:00 PM", "বিকাল ০৪:০০") to tr("Enjoy the sunset at the beach", "সৈকতে সূর্যাস্ত উপভোগ")
                )
                "Day 2" -> listOf(
                    tr("08:00 AM", "সকাল ০৮:০০") to tr("Breakfast", "সকালের নাস্তা"),
                    tr("10:00 AM", "সকাল ১০:০০") to tr("Visit Himchari", "হিমছড়ি ভ্রমণ"),
                    tr("01:00 PM", "দুপুর ০১:০০") to tr("Local seafood lunch", "স্থানীয় সামুদ্রিক খাবারে দুপুরের খাবার"),
                    tr("03:00 PM", "বিকাল ০৩:০০") to tr("Explore Inani Beach", "ইনানী বীচ ঘুরে দেখা")
                )
                else -> listOf(
                    tr("08:00 AM", "সকাল ০৮:০০") to tr("Breakfast and checkout preparation", "সকালের নাস্তা ও চেক-আউটের প্রস্তুতি"),
                    tr("10:00 AM", "সকাল ১০:০০") to tr("Visit local markets", "স্থানীয় বাজার ঘুরে দেখা"),
                    tr("01:00 PM", "দুপুর ০১:০০") to tr("Lunch", "দুপুরের খাবার"),
                    tr("03:00 PM", "বিকাল ০৩:০০") to tr("Return journey", "ফেরার যাত্রা")
                )
            }

            schedule.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier.padding(bottom = 14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(CholoColors.soft),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "${index + 1}",
                                color = CholoColors.accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (index != schedule.lastIndex) {
                            Box(
                                Modifier
                                    .width(2.dp)
                                    .height(45.dp)
                                    .background(CholoColors.soft)
                            )
                        }
                    }

                    Spacer(Modifier.width(14.dp))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(15.dp))
                            .background(CholoColors.card)
                            .padding(15.dp)
                    ) {
                        Text(
                            item.first,
                            fontSize = 11.sp,
                            color = CholoColors.accent,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            item.second,
                            fontSize = 14.sp,
                            color = CholoColors.text
                        )
                    }
                }
            }

            Spacer(Modifier.height(25.dp))
        }
    }
}

// SAVED PLACES SCREEN

@Composable
fun SavedScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AppHeader(tr("YOUR PERSONAL COLLECTION", "আপনার ব্যক্তিগত সংগ্রহ"))

        Column(Modifier.padding(horizontal = 22.dp)) {
            Text(
                tr("Saved Places", "সংরক্ষিত স্থান"),
                fontSize = 27.sp,
                fontFamily = FontFamily.Serif,
                color = CholoColors.text
            )
            Text(
                tr("Your favorite places, all in one spot.", "আপনার পছন্দের স্থানগুলো এক জায়গায়।"),
                fontSize = 13.sp,
                color = CholoColors.grey
            )

            Spacer(Modifier.height(22.dp))

            val places = listOf(
                tr("Cox's Bazar", "কক্সবাজার") to tr("Chattogram Division", "চট্টগ্রাম বিভাগ"),
                tr("Sajek Valley", "সাজেক ভ্যালি") to tr("Rangamati", "রাঙ্গামাটি"),
                tr("Jaflong", "জাফলং") to tr("Sylhet", "সিলেট"),
                tr("Sundarbans", "সুন্দরবন") to tr("Khulna Division", "খুলনা বিভাগ")
            )

            places.forEach { place ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(17.dp))
                        .background(CholoColors.card)
                        .padding(17.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(45.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(CholoColors.soft),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("S", color = CholoColors.accent, fontWeight = FontWeight.Bold)
                    }

                    Spacer(Modifier.width(13.dp))

                    Column(Modifier.weight(1f)) {
                        Text(
                            place.first,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CholoColors.text
                        )
                        Text(
                            place.second,
                            fontSize = 11.sp,
                            color = CholoColors.grey
                        )
                    }

                    Text(tr("Saved", "সংরক্ষিত"), color = CholoColors.accent, fontSize = 11.sp)
                }
            }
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