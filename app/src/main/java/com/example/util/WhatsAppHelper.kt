package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

object WhatsAppHelper {

    /**
     * Normalizes Egyptian and international phone numbers for WhatsApp wa.me links.
     * Examples:
     * - "01012345678" -> "201012345678"
     * - "+20 101 234 5678" -> "201012345678"
     * - "00201012345678" -> "201012345678"
     */
    fun normalizePhoneForWhatsApp(rawPhone: String): String {
        val digitsOnly = rawPhone.filter { it.isDigit() }
        if (digitsOnly.isBlank()) return ""
        return when {
            digitsOnly.startsWith("00") -> digitsOnly.drop(2)
            digitsOnly.startsWith("01") && digitsOnly.length == 11 -> "20${digitsOnly.drop(1)}"
            digitsOnly.startsWith("1") && digitsOnly.length == 10 -> "20$digitsOnly"
            else -> digitsOnly
        }
    }

    /**
     * Sends a message directly to the patient's WhatsApp chat when a phone number is provided,
     * or opens WhatsApp's contact picker directly when no phone number is provided.
     * Falls back cleanly to Android's system share sheet if WhatsApp is not installed.
     */
    fun openWhatsAppDirect(
        context: Context,
        phoneNumber: String?,
        message: String,
        fallbackChooserTitle: String = "إرسال الرسالة للمريض"
    ) {
        val normalized = normalizePhoneForWhatsApp(phoneNumber.orEmpty())
        val encodedText = Uri.encode(message)

        if (normalized.length >= 10) {
            val uri = Uri.parse("https://wa.me/$normalized?text=$encodedText")
            val viewIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(viewIntent)
                return
            } catch (_: ActivityNotFoundException) {
                // Fall through to share fallback
            }
        } else {
            // Try opening WhatsApp directly for contact selection
            val waPackages = listOf("com.whatsapp", "com.whatsapp.w4b")
            for (pkg in waPackages) {
                val waIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    setPackage(pkg)
                    putExtra(Intent.EXTRA_TEXT, message)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                try {
                    context.startActivity(waIntent)
                    return
                } catch (_: ActivityNotFoundException) {
                    // Try next package
                }
            }
        }

        sharePlainText(context, message, fallbackChooserTitle)
    }

    fun sharePlainText(
        context: Context,
        message: String,
        chooserTitle: String = "مشاركة عبر"
    ) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        context.startActivity(
            Intent.createChooser(sendIntent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
    }
}
