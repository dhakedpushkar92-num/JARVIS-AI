package com.jarvis.ai.utils

import com.jarvis.ai.domain.model.JarvisCommand
import org.json.JSONObject

object CommandParser {

    fun parseCommand(response: String): Pair<String, JarvisCommand> {
        val commandRegex = Regex("""\[COMMAND:(\{.*?\})\]""")
        val match = commandRegex.find(response)

        val cleanResponse = response.replace(commandRegex, "").trim()

        if (match == null) return Pair(cleanResponse, JarvisCommand.Unknown)

        return try {
            val json = JSONObject(match.groupValues[1])
            val type = json.getString("type")
            val params = if (json.has("params")) json.getJSONObject("params") else JSONObject()

            val command = when (type) {
                "OPEN_APP" -> JarvisCommand.OpenApp(params.optString("app", ""))
                "CALL" -> JarvisCommand.CallContact(params.optString("contact", ""))
                "SEND_MESSAGE" -> JarvisCommand.SendMessage(
                    params.optString("contact", ""),
                    params.optString("message", "")
                )
                "SEARCH_WEB" -> JarvisCommand.SearchWeb(params.optString("query", ""))
                "SET_ALARM" -> JarvisCommand.SetAlarm(params.optString("time", ""))
                "SET_TIMER" -> JarvisCommand.SetTimer(params.optString("duration", ""))
                "TAKE_SCREENSHOT" -> JarvisCommand.TakeScreenshot
                "FLASHLIGHT_ON" -> JarvisCommand.TurnOnFlashlight
                "FLASHLIGHT_OFF" -> JarvisCommand.TurnOffFlashlight
                "VOLUME_UP" -> JarvisCommand.IncreaseVolume
                "VOLUME_DOWN" -> JarvisCommand.DecreaseVolume
                "OPEN_SETTINGS" -> JarvisCommand.OpenSettings
                "OPEN_CAMERA" -> JarvisCommand.OpenCamera
                else -> JarvisCommand.Unknown
            }

            Pair(cleanResponse, command)
        } catch (e: Exception) {
            Pair(cleanResponse, JarvisCommand.Unknown)
        }
    }

    fun extractTextOnly(response: String): String {
        return response.replace(Regex("""\[COMMAND:(\{.*?\})\]"""), "").trim()
    }
}
