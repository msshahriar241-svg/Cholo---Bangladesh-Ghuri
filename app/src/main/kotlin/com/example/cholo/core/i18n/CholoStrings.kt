package com.example.cholo.core.i18n

import com.example.cholo.core.security.SessionManager

object CholoStrings {
    fun isBn(lang: String): Boolean = lang == SessionManager.LANG_BN

    fun accountCreatedMsg(lang: String): String = if (isBn(lang)) {
        "অ্যাকাউন্ট তৈরি হয়েছে! অনুগ্রহ করে লগইন করুন।"
    } else {
        "Account created! Please sign in."
    }

    fun brandTitle(lang: String): String = if (isBn(lang)) "চলো" else "Cholo"
    fun brandSubtitle(lang: String): String = if (isBn(lang)) "বাংলাদেশ ভ্রমণ সঙ্গী" else "Bangladesh Travel Companion"
    fun loginTab(lang: String): String = if (isBn(lang)) "লগইন" else "Login"
    fun signUpTab(lang: String): String = if (isBn(lang)) "সাইন আপ" else "Sign Up"
    fun fullNameLabel(lang: String): String = if (isBn(lang)) "পুরো নাম" else "Full Name"
    fun fullNamePlaceholder(lang: String): String = if (isBn(lang)) "আপনার নাম লিখুন" else "Enter your full name"
    fun emailLabel(lang: String): String = if (isBn(lang)) "ইমেইল" else "Email"
    fun passwordLabel(lang: String): String = if (isBn(lang)) "পাসওয়ার্ড" else "Password"
    fun createAccountBtn(lang: String): String = if (isBn(lang)) "অ্যাকাউন্ট তৈরি করুন" else "Create Account"
    fun orDivider(lang: String): String = if (isBn(lang)) "অথবা" else "OR"
    fun continueGoogle(lang: String): String = if (isBn(lang)) "Google দিয়ে চালিয়ে যান" else "Continue with Google"
    fun continueGuest(lang: String): String = if (isBn(lang)) "গেস্ট হিসেবে চালিয়ে যান" else "Continue as Guest"
    fun askAiPlaceholder(lang: String = SessionManager.LANG_EN, day: Int = 1): String =
        if (isBn(lang)) "দিন $day সম্পর্কে AI-কে জিজ্ঞাসা করুন..." else "Ask AI about Day $day..."
    fun packingBtn(lang: String): String = if (isBn(lang)) "প্যাকিং" else "Packing"
    fun dayLabel(lang: String): String = if (isBn(lang)) "দিন" else "Day"
    fun dayLabel(lang: String, day: Int): String = if (isBn(lang)) "দিন $day" else "Day $day"
    fun timelineTab(lang: String): String = if (isBn(lang)) "টাইমলাইন" else "Timeline"
    fun mapViewTab(lang: String): String = if (isBn(lang)) "ম্যাপ ভিউ" else "Map View"
    fun mealBreakTitle(lang: String): String = if (isBn(lang)) "খাবারের বিরতি" else "Meal Break"
    fun dhuhrPrayerTitle(lang: String): String = if (isBn(lang)) "যোহরের নামাজ" else "Dhuhr Prayer"
    fun asrPrayerTitle(lang: String): String = if (isBn(lang)) "আসরের নামাজ" else "Asr Prayer"
    fun quickSuggestions(lang: String): List<String> = if (isBn(lang)) {
        listOf("সকালের নাস্তার জায়গা যোগ করুন", "কাছাকাছি মসজিদ খুঁজুন", "বাজেট কমান")
    } else {
        listOf("Add breakfast spot", "Find nearby mosque", "Optimize budget")
    }
    fun packingChecklistTitle(lang: String): String = if (isBn(lang)) "প্যাকিং তালিকা" else "Packing Checklist"
    fun addPackingPlaceholder(lang: String): String = if (isBn(lang)) "নতুন আইটেম যোগ করুন..." else "Add packing item..."

    fun navExplore(lang: String): String = if (isBn(lang)) "অন্বেষণ" else "Explore"
    fun navItinerary(lang: String): String = if (isBn(lang)) "ভ্রমণসূচি" else "Itinerary"
    fun navSaved(lang: String): String = if (isBn(lang)) "সংরক্ষিত" else "Saved"

    fun createPosterBtn(lang: String): String = if (isBn(lang)) "পোস্টার তৈরি করুন" else "Create Poster"
    fun savedOfflineTitle(lang: String): String = if (isBn(lang)) "সংরক্ষিত ও অফলাইন" else "Saved & Offline"
    fun savedTripsTab(lang: String): String = if (isBn(lang)) "সংরক্ষিত ভ্রমণ" else "Saved Trips"
    fun bookmarkedPlacesTab(lang: String): String = if (isBn(lang)) "বুকমার্ক করা স্থান" else "Bookmarked Places"
    fun emptyTripsMsg(lang: String): String = if (isBn(lang)) "এখনো কোনো ভ্রমণ সংরক্ষিত নেই।" else "No saved trips yet."
    fun offlineReadyBadge(lang: String): String = if (isBn(lang)) "অফলাইনে প্রস্তুত" else "Offline Ready"
    fun posterSheetTitle(lang: String): String = if (isBn(lang)) "ভ্রমণ পোস্টার তৈরি করুন" else "Create Trip Poster"
    fun selectTripLabel(lang: String): String = if (isBn(lang)) "ভ্রমণ নির্বাচন করুন" else "Select Trip"
    fun pickPhotosLabel(lang: String, count: Int = 0): String =
        if (isBn(lang)) "ছবি নির্বাচন করুন ($count/4)" else "Pick Photos ($count/4)"
    fun saveToGalleryBtn(lang: String): String = if (isBn(lang)) "গ্যালারিতে সংরক্ষণ করুন" else "Save to Gallery"
}
