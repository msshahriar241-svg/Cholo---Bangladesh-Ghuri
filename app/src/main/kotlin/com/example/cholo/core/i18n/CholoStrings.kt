package com.example.cholo.core.i18n

import com.example.cholo.core.security.SessionManager

object CholoStrings {
    fun isBn(lang: String): Boolean = lang == SessionManager.LANG_BN

    fun accountCreatedMsg(lang: String): String = if (isBn(lang)) {
        "অ্যাকাউন্ট তৈরি হয়েছে! অনুগ্রহ করে লগইন করুন।"
    } else {
        "Account created! Please sign in."
    }
}
