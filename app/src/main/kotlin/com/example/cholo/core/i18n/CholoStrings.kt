package com.example.cholo.core.i18n

/**
 * Lightweight reactive localization strings for English ("en") and Bengali ("bn").
 */
object CholoStrings {
    fun isBn(lang: String): Boolean = lang.equals("bn", ignoreCase = true)

    // Bottom Nav
    fun navExplore(lang: String) = if (isBn(lang)) "ঘুরুন" else "Explore"
    fun navItinerary(lang: String) = if (isBn(lang)) "ভ্রমণসূচি" else "Itinerary"
    fun navSaved(lang: String) = if (isBn(lang)) "সংরক্ষিত" else "Saved"

    // Screen 1: Welcome & Auth
    fun brandTitle(lang: String) = if (isBn(lang)) "চলো — বাংলাদেশ ঘুরি" else "Cholo — Bangladesh Ghuri"
    fun brandSubtitle(lang: String) = if (isBn(lang)) {
        "নামাজের সময়সূচিসহ বাংলাদেশের স্মার্ট এআই ভ্রমণ সাথী"
    } else {
        "AI-powered Bangladesh travel planner with prayer-aware timelines"
    }
    fun loginTab(lang: String) = if (isBn(lang)) "লগইন" else "Login"
    fun signUpTab(lang: String) = if (isBn(lang)) "সাইন আপ" else "Sign Up"
    fun fullNameLabel(lang: String) = if (isBn(lang)) "পুরো নাম" else "Full Name"
    fun fullNamePlaceholder(lang: String) = if (isBn(lang)) "যেমন: নাফিস আহমেদ" else "e.g. Nafis Ahmed"
    fun emailLabel(lang: String) = if (isBn(lang)) "ইমেইল" else "Email"
    fun passwordLabel(lang: String) = if (isBn(lang)) "পাসওয়ার্ড" else "Password"
    fun createAccountBtn(lang: String) = if (isBn(lang)) "অ্যাকাউন্ট তৈরি করুন" else "Create Account"
    fun orDivider(lang: String) = if (isBn(lang)) "  অথবা  " else "  or  "
    fun continueGoogle(lang: String) = if (isBn(lang)) "গুগল দিয়ে চালিয়ে যান" else "Continue with Google"
    fun continueGuest(lang: String) = if (isBn(lang)) "অতিথি হিসেবে ঘুরুন" else "Continue as Guest"
    fun accountCreatedMsg(lang: String) = if (isBn(lang)) {
        "অ্যাকাউন্ট তৈরি হয়েছে! অনুগ্রহ করে লগইন করুন।"
    } else {
        "Account created! Please log in."
    }

    // Screen 2: Explore
    fun exploreGreeting(lang: String) = if (isBn(lang)) "চলো বাংলাদেশ" else "Cholo"
    fun exploreSubtitle(lang: String) = if (isBn(lang)) "পরবর্তী গন্তব্য কোথায়?" else "Where in Bangladesh next?"
    fun exploreHeroBadge(lang: String) = if (isBn(lang)) "এআই স্মার্ট ট্রিপ প্ল্যানার" else "AI SMART TRIP PLANNER"
    fun searchPlaceholder(lang: String) = if (isBn(lang)) {
        "সিলেট, কক্সবাজার, কুষ্টিয়া, সাজেক খুঁজুন..."
    } else {
        "Search Sylhet, Cox's Bazar, Kushtia, Sajek..."
    }
    fun popularInBd(lang: String) = if (isBn(lang)) "বাংলাদেশের জনপ্রিয় গন্তব্য" else "Popular in Bangladesh"
    fun tripDuration(lang: String) = if (isBn(lang)) "ভ্রমণের সময়কাল" else "Trip Duration"
    fun oneToSevenDays(lang: String) = if (isBn(lang)) "১ থেকে ৭ দিন" else "1 to 7 days"
    fun daysSuffix(lang: String, days: Int) = if (isBn(lang)) "$days দিন" else "$days Days"
    fun tripBudgetLabel(lang: String) = if (isBn(lang)) "ভ্রমণ বাজেট (টাকা)" else "Trip Budget (BDT)"
    fun budgetSupporting(lang: String) = if (isBn(lang)) {
        "যাতায়াত, থাকা ও স্থানীয় খাবার অন্তর্ভুক্ত"
    } else {
        "Includes transport, stays, and local meals"
    }
    fun travelStyle(lang: String) = if (isBn(lang)) "ভ্রমণের ধরন" else "Travel Style"
    fun styleLabel(lang: String, style: String): String = if (!isBn(lang)) style else when (style) {
        "Nature" -> "প্রকৃতি"
        "Culture" -> "সংস্কৃতি"
        "Foodie" -> "খাবার"
        "Adventure" -> "অ্যাডভেঞ্চার"
        "Relaxed" -> "আরামদায়ক"
        "Family" -> "পরিবার"
        else -> style
    }
    fun generateItineraryBtn(lang: String) = if (isBn(lang)) "এআই ভ্রমণসূচি তৈরি করুন" else "Generate AI Itinerary"
    fun generatingBtn(lang: String) = if (isBn(lang)) "ভ্রমণসূচি তৈরি হচ্ছে..." else "Generating Itinerary..."

    // Profile & Settings Sheet
    fun savedTripsLabel(lang: String) = if (isBn(lang)) "সংরক্ষিত ট্রিপ" else "Saved Trips"
    fun languageLabel(lang: String) = if (isBn(lang)) "ভাষা" else "Language"
    fun offlineCacheLabel(lang: String) = if (isBn(lang)) "অফলাইন ক্যাশ" else "Offline Cache"
    fun clearCacheBtn(lang: String) = if (isBn(lang)) "ক্যাশ মুছুন" else "Clear Cache"
    fun logOutBtn(lang: String) = if (isBn(lang)) "লগ আউট" else "Log Out"
    fun profileSettingsTitle(lang: String) = if (isBn(lang)) "প্রোফাইল ও সেটিংস" else "Profile & Settings"

    // Screen 3: Itinerary
    fun packingBtn(lang: String) = if (isBn(lang)) "প্যাকিং" else "Packing"
    fun timelineTab(lang: String) = if (isBn(lang)) "টাইমলাইন" else "Timeline"
    fun mapViewTab(lang: String) = if (isBn(lang)) "ম্যাপ ভিউ" else "Map View"
    fun dayLabel(lang: String, day: Int) = if (isBn(lang)) "দিন $day" else "Day $day"
    fun askAiPlaceholder(lang: String, day: Int) = if (isBn(lang)) {
        "দিন $day আরও সাজাতে চলো এআই-কে বলুন..."
    } else {
        "Ask Cholo AI to refine Day $day..."
    }
    fun packingChecklistTitle(lang: String) = if (isBn(lang)) "প্যাকিং তালিকা" else "Packing Checklist"
    fun addPackingPlaceholder(lang: String) = if (isBn(lang)) "নতুন জিনিস যোগ করুন (যেমন: ছাতা)" else "Add item (e.g. Umbrella)"
    fun mealBreakTitle(lang: String) = if (isBn(lang)) "দুপুরের খাবার — স্থানীয় ভুনা ও ভর্তা" else "Local Lunch Break — Shatkora & Bhuna"
    fun dhuhrPrayerTitle(lang: String) = if (isBn(lang)) "যোহরের নামাজের বিরতি" else "Dhuhr Prayer Break"
    fun asrPrayerTitle(lang: String) = if (isBn(lang)) "আসরের নামাজের বিরতি" else "Asr Prayer Break"
    fun quickSuggestions(lang: String): List<String> = if (isBn(lang)) {
        listOf("স্থানীয় খাবার যোগ", "ইনডোর স্পট", "চা বিরতি যোগ")
    } else {
        listOf("Add local food", "Swap to indoor", "Add tea break")
    }

    // Screen 4: Saved & Offline
    fun savedOfflineTitle(lang: String) = if (isBn(lang)) "সংরক্ষিত ও অফলাইন" else "Saved & Offline"
    fun savedTripsTab(lang: String) = if (isBn(lang)) "সংরক্ষিত ট্রিপ" else "Saved Trips"
    fun bookmarkedPlacesTab(lang: String) = if (isBn(lang)) "বুকমার্ক করা স্থান" else "Bookmarked Places"
    fun offlineReadyBadge(lang: String) = if (isBn(lang)) "অফলাইন প্রস্তুত" else "Offline Ready"
    fun createPosterBtn(lang: String) = if (isBn(lang)) "ট্রিপ ফটো পোস্টার তৈরি করুন" else "Create Trip Photo Poster"
    fun posterSheetTitle(lang: String) = if (isBn(lang)) "ট্রিপ ফটো পোস্টার" else "Trip Photo Poster"
    fun selectTripLabel(lang: String) = if (isBn(lang)) "একটি ট্রিপ নির্বাচন করুন" else "Select a Trip"
    fun pickPhotosLabel(lang: String, count: Int) = if (isBn(lang)) {
        "সর্বোচ্চ ৪টি ছবি বাছাই করুন ($count/৪)"
    } else {
        "Pick up to 4 Trip Photos ($count/4)"
    }
    fun saveToGalleryBtn(lang: String) = if (isBn(lang)) "গ্যালারিতে সেভ করুন" else "Save to Gallery"
    fun emptyTripsMsg(lang: String) = if (isBn(lang)) {
        "এখনো কোনো ট্রিপ সংরক্ষিত নেই। ঘুরুন ট্যাব থেকে একটি তৈরি করুন!"
    } else {
        "No saved trips yet. Generate an itinerary from Explore!"
    }
}
