package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.PropertyEntity

object PropertyActions {
    fun dialNumber(context: Context, phoneNumber: String): Boolean {
        val cleaned = phoneNumber.trim()
        if (cleaned.isEmpty()) return false
        return try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun copyToClipboard(context: Context, label: String, text: String): Boolean {
        if (text.isBlank()) return false
        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return false
        manager.setPrimaryClip(ClipData.newPlainText(label, text))
        return true
    }

    fun shareProperty(context: Context, property: PropertyEntity) {
        val lines = buildList {
            add("Property: ${property.projectName}")
            if (property.configuration.isNotBlank()) add("Configuration: ${property.configuration}")
            if (property.amountRupees > 0) {
                add("Amount: ${IndianFormat.formatCompactRupees(property.amountRupees)} (${IndianFormat.formatRupees(property.amountRupees)})")
            }
            if (property.areaSqFt > 0) add("Area: ${IndianFormat.formatArea(property.areaSqFt)}")
            if (property.ratePerSqFt > 0) {
                val tag = if (property.isRateManuallyEdited) " (Edited)" else " (Auto)"
                add("Rate / sq.ft: ${IndianFormat.formatRate(property.ratePerSqFt)}$tag")
            }
            if (property.location.isNotBlank()) add("Location: ${property.location}")
            if (property.remark.isNotBlank()) add("Remark: ${property.remark}")
            if (property.contactName.isNotBlank() || property.contactNumber.isNotBlank()) {
                val contact = listOf(property.contactName, property.contactNumber)
                    .filter { it.isNotBlank() }
                    .joinToString(" - ")
                add("Contact: $contact")
            }
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, property.projectName)
            putExtra(Intent.EXTRA_TEXT, lines.joinToString("\n"))
        }
        val chooser = Intent.createChooser(intent, "Share property").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
