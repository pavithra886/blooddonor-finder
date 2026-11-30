package com.example.blooddonorfinder3.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object DonorContactUtils {

    private const val WHATSAPP_PREFILL_MESSAGE =
        "Hello! I found your donor profile through the Blood Donor Finder application. I need blood donation assistance. Are you currently available to help? Thank you."

    /**
     * Validates a phone number and opens the Android phone dialer (ACTION_DIAL) without auto-calling.
     */
    fun openDialer(context: Context, rawPhone: String?) {
        val cleaned = normalizeDialNumber(rawPhone)
        if (cleaned == null) {
            Toast.makeText(
                context,
                "Donor phone number is unavailable or private.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open phone dialer.", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Opens a WhatsApp chat with the donor's international phone number and prefilled blood assistance message.
     */
    fun openWhatsApp(context: Context, rawPhone: String?, customMessage: String? = null) {
        val waDigits = normalizeWhatsAppDigits(rawPhone)
        if (waDigits == null) {
            Toast.makeText(
                context,
                "Donor phone number is unavailable or invalid for WhatsApp.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        val encodedMsg = Uri.encode(customMessage?.takeIf { it.isNotBlank() } ?: WHATSAPP_PREFILL_MESSAGE)
        val uri = Uri.parse("https://wa.me/$waDigits?text=$encodedMsg")
        try {
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                setPackage("com.whatsapp")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            // Try WhatsApp Business before falling back to browser wa.me handler
            try {
                val bizIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                    setPackage("com.whatsapp.w4b")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(bizIntent)
            } catch (_: Exception) {
                try {
                    val webIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(webIntent)
                } catch (_: Exception) {
                    Toast.makeText(
                        context,
                        "WhatsApp is not installed on this device.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun normalizeDialNumber(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val stripped = raw.trim().replace(Regex("[^+0-9]"), "")
        val digitsOnly = stripped.filter { it.isDigit() }
        return if (digitsOnly.length >= 7) stripped else null
    }

    private fun normalizeWhatsAppDigits(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val digits = raw.filter { it.isDigit() }
        if (digits.length < 7) return null
        return when {
            digits.length == 10 -> "91$digits"
            digits.length == 11 && digits.startsWith("0") -> "91${digits.drop(1)}"
            else -> digits
        }
    }
}

