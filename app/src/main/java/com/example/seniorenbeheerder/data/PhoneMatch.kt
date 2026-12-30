package com.example.seniorenbeheerder.data

import android.content.Context
import android.telephony.PhoneNumberUtils
import android.telephony.TelephonyManager
import java.util.Locale

/**
 * Phone numbers compared in full. Android's own PhoneNumberUtils.compare looks at the last digits only, so a number
 * abroad with the same ending counted as the senior's phone.
 */
object PhoneMatch {
    /** "0612345678" -> "31612345678" (country of the SIM, else of the phone's language); digits only. */
    fun internationalDigits(context: Context, number: String): String {
        val trimmed = number.trim()
        if (trimmed.startsWith("+")) return trimmed.filter { it.isDigit() }
        if (trimmed.startsWith("00")) return trimmed.filter { it.isDigit() }.drop(2)
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        val iso = listOf(tm?.simCountryIso, tm?.networkCountryIso, Locale.getDefault().country)
            .firstOrNull { !it.isNullOrBlank() }?.uppercase(Locale.ROOT) ?: return trimmed.filter { it.isDigit() }
        val e164 = PhoneNumberUtils.formatNumberToE164(trimmed, iso)
        return (e164 ?: trimmed).filter { it.isDigit() }
    }

    fun same(context: Context, a: String?, b: String?): Boolean {
        if (a.isNullOrBlank() || b.isNullOrBlank()) return false
        val digits = internationalDigits(context, a)
        return digits.length >= 6 && digits == internationalDigits(context, b)
    }
}
