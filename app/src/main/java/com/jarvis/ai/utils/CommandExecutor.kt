package com.jarvis.ai.utils

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.provider.AlarmClock
import android.provider.ContactsContract
import android.provider.Settings
import com.jarvis.ai.domain.model.JarvisCommand
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CommandExecutor @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var isFlashlightOn = false

    fun execute(command: JarvisCommand) {
        when (command) {
            is JarvisCommand.OpenApp -> openApp(command.appName)
            is JarvisCommand.CallContact -> callContact(command.name)
            is JarvisCommand.SendMessage -> sendWhatsAppMessage(command.contact, command.message)
            is JarvisCommand.SearchWeb -> searchWeb(command.query)
            is JarvisCommand.SetAlarm -> setAlarm(command.time)
            is JarvisCommand.SetTimer -> setTimer(command.duration)
            is JarvisCommand.TurnOnFlashlight -> toggleFlashlight(true)
            is JarvisCommand.TurnOffFlashlight -> toggleFlashlight(false)
            is JarvisCommand.IncreaseVolume -> adjustVolume(AudioManager.ADJUST_RAISE)
            is JarvisCommand.DecreaseVolume -> adjustVolume(AudioManager.ADJUST_LOWER)
            is JarvisCommand.OpenSettings -> openSettings()
            is JarvisCommand.OpenCamera -> openCamera()
            is JarvisCommand.TakeScreenshot -> { /* handled via accessibility */ }
            else -> {}
        }
    }

    private fun openApp(appName: String) {
        val pm = context.packageManager
        val packages = pm.getInstalledPackages(PackageManager.GET_META_DATA)

        val app = packages.firstOrNull {
            pm.getApplicationLabel(it.applicationInfo)
                .toString().lowercase().contains(appName.lowercase())
        }

        if (app != null) {
            val intent = pm.getLaunchIntentForPackage(app.packageName)
            intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } else {
            // Try common app package names
            val packageMap = mapOf(
                "whatsapp" to "com.whatsapp",
                "youtube" to "com.google.android.youtube",
                "instagram" to "com.instagram.android",
                "chrome" to "com.android.chrome",
                "maps" to "com.google.android.apps.maps",
                "spotify" to "com.spotify.music",
                "camera" to "com.android.camera2",
                "settings" to "com.android.settings",
                "facebook" to "com.facebook.katana",
                "twitter" to "com.twitter.android",
                "gmail" to "com.google.android.gm",
                "telegram" to "org.telegram.messenger",
                "calculator" to "com.android.calculator2",
                "clock" to "com.android.deskclock",
                "files" to "com.android.documentsui",
                "play store" to "com.android.vending",
                "netflix" to "com.netflix.mediaclient"
            )

            val pkg = packageMap.entries.firstOrNull {
                appName.lowercase().contains(it.key)
            }?.value

            if (pkg != null) {
                val intent = pm.getLaunchIntentForPackage(pkg)
                intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (intent != null) context.startActivity(intent)
            }
        }
    }

    private fun callContact(name: String) {
        val number = findContactNumber(name) ?: name
        val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$number"))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    private fun findContactNumber(name: String): String? {
        val cursor = context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            ),
            "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ?",
            arrayOf("%$name%"),
            null
        )

        cursor?.use {
            if (it.moveToFirst()) {
                return it.getString(
                    it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
                )
            }
        }
        return null
    }

    private fun sendWhatsAppMessage(contact: String, message: String) {
        val number = findContactNumber(contact) ?: contact
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse("https://api.whatsapp.com/send?phone=$number&text=$message")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    private fun searchWeb(query: String) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse("https://www.google.com/search?q=${Uri.encode(query)}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    private fun setAlarm(timeStr: String) {
        val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(AlarmClock.EXTRA_MESSAGE, "Jarvis Alarm")
            // Parse time if needed
        }
        context.startActivity(intent)
    }

    private fun setTimer(duration: String) {
        val seconds = parseTimeToSeconds(duration)
        val intent = Intent(AlarmClock.ACTION_SET_TIMER).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(AlarmClock.EXTRA_LENGTH, seconds)
            putExtra(AlarmClock.EXTRA_SKIP_UI, false)
        }
        context.startActivity(intent)
    }

    private fun parseTimeToSeconds(duration: String): Int {
        val minutes = Regex("(\\d+)\\s*min").find(duration)?.groupValues?.get(1)?.toIntOrNull() ?: 0
        val seconds = Regex("(\\d+)\\s*sec").find(duration)?.groupValues?.get(1)?.toIntOrNull() ?: 0
        val hours = Regex("(\\d+)\\s*hour").find(duration)?.groupValues?.get(1)?.toIntOrNull() ?: 0
        return (hours * 3600) + (minutes * 60) + seconds
    }

    private fun toggleFlashlight(on: Boolean) {
        try {
            val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraId = cameraManager.cameraIdList[0]
            cameraManager.setTorchMode(cameraId, on)
            isFlashlightOn = on
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun adjustVolume(direction: Int) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audioManager.adjustStreamVolume(
            AudioManager.STREAM_MUSIC,
            direction,
            AudioManager.FLAG_SHOW_UI
        )
    }

    private fun openSettings() {
        val intent = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    private fun openCamera() {
        val intent = Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
