package com.example.cholo___bangladesh_ghuri.data

import com.example.cholo___bangladesh_ghuri.ui.theme.t

const val PASSWORD_MIN = 8
const val PASSWORD_MAX = 16

// Bangladeshi mobile number after cleaning: 01 + [3-9] + 8 digits
val PHONE_REGEX = Regex("^01[3-9][0-9]{8}$")

// Turns +8801712345678 / 8801712345678 / Bangla digits into 01712345678
fun normalizePhone(raw: String): String {
    val ascii = raw.map { if (it in '০'..'৯') '0' + (it - '০') else it }.joinToString("")
    var p = ascii.filter { it.isDigit() || it == '+' }
    if (p.startsWith("+880")) p = "0" + p.drop(4)
    else if (p.startsWith("880")) p = "0" + p.drop(3)
    return p
}

// Removes spaces and cuts the password at 16 characters while the user types
fun cleanPassword(input: String): String =
    input.filter { !it.isWhitespace() }.take(PASSWORD_MAX)

// Returns the first password rule that is not met, or null when the password is valid
fun passwordError(pw: String, isBangla: Boolean): String? {
    if (pw.any { it.isWhitespace() })
        return t(isBangla, "Password cannot contain spaces.", "পাসওয়ার্ডে স্পেস ব্যবহার করা যাবে না।")
    if (pw.length < PASSWORD_MIN || pw.length > PASSWORD_MAX)
        return t(isBangla, "Password must be 8–16 characters long.", "পাসওয়ার্ড ৮ থেকে ১৬ অক্ষরের হতে হবে।")
    if (!pw.any { it in '0'..'9' })
        return t(isBangla, "Add at least one number (0-9).", "কমপক্ষে একটি সংখ্যা (0-9) দিন।")
    if (!pw.any { it in 'A'..'Z' })
        return t(isBangla, "Add at least one capital letter (A-Z).", "কমপক্ষে একটি বড় হাতের ইংরেজি অক্ষর (A-Z) দিন।")
    if (!pw.any { !it.isLetterOrDigit() && !it.isWhitespace() })
        return t(isBangla, "Add at least one special character (like @ # $ !).", "কমপক্ষে একটি বিশেষ চিহ্ন (যেমন @ # $ !) দিন।")
    return null
}