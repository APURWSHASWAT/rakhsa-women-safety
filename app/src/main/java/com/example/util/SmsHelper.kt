package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.telephony.SmsManager
import android.util.Log

class SmsHelper(private val context: Context) {

    fun sendSosSms(
        recipients: List<String>,
        customMessageHeader: String,
        mapsUrl: String,
        batteryPercent: Int,
        timestampStr: String
    ): Boolean {
        if (recipients.isEmpty()) return false

        val fullMessage = """
$customMessageHeader

Live Location:
$mapsUrl

Battery:
$batteryPercent%

Time:
$timestampStr
        """.trimIndent()

        var successCount = 0
        val smsManager: SmsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            context.getSystemService(SmsManager::class.java)
        } else {
            @Suppress("DEPRECATION")
            SmsManager.getDefault()
        }

        for (phone in recipients) {
            try {
                val cleanPhone = phone.trim()
                if (cleanPhone.isNotBlank()) {
                    val parts = smsManager.divideMessage(fullMessage)
                    if (parts.size > 1) {
                        smsManager.sendMultipartTextMessage(cleanPhone, null, parts, null, null)
                    } else {
                        smsManager.sendTextMessage(cleanPhone, null, fullMessage, null, null)
                    }
                    successCount++
                }
            } catch (e: Exception) {
                Log.e("SmsHelper", "Error sending SMS to $phone: ${e.localizedMessage}")
                // Fallback to intent dialer if direct permission failed
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("sms:$phone")).apply {
                        putExtra("sms_body", fullMessage)
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    context.startActivity(intent)
                } catch (ex: Exception) {
                    Log.e("SmsHelper", "Fallback SMS intent failed: ${ex.localizedMessage}")
                }
            }
        }
        return successCount > 0
    }

    fun sendJourneySms(
        recipients: List<String>,
        vehicleNo: String,
        driverName: String,
        destination: String,
        mapsUrl: String
    ): Boolean {
        if (recipients.isEmpty()) return false

        val message = """
RAKSHA Journey Safety Alert:
I have started my journey.

Vehicle Number:
$vehicleNo

Driver:
$driverName

Destination:
$destination

Current Live Location:
$mapsUrl
        """.trimIndent()

        val smsManager: SmsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            context.getSystemService(SmsManager::class.java)
        } else {
            @Suppress("DEPRECATION")
            SmsManager.getDefault()
        }

        for (phone in recipients) {
            try {
                val parts = smsManager.divideMessage(message)
                if (parts.size > 1) {
                    smsManager.sendMultipartTextMessage(phone, null, parts, null, null)
                } else {
                    smsManager.sendTextMessage(phone, null, message, null, null)
                }
            } catch (e: Exception) {
                Log.e("SmsHelper", "Journey SMS error to $phone: ${e.localizedMessage}")
            }
        }
        return true
    }
}
