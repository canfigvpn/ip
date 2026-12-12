package ir.ef3.ipinfo

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class IpRefreshWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        return try {
            val connection = (URL("https://ipwho.is/").openConnection() as HttpURLConnection).apply {
                connectTimeout = 7000
                readTimeout = 7000
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json")
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            connection.disconnect()
            val data = JSONObject(body)
            if (!data.optBoolean("success") || data.optString("ip").isBlank()) return Result.retry()
            val ip = data.getString("ip")
            val country = data.optString("country", "کشور نامشخص")
            val code = data.optString("country_code", "").uppercase()
            val flag = countryFlag(code)
            val manager = AppWidgetManager.getInstance(applicationContext)
            val ids = manager.getAppWidgetIds(ComponentName(applicationContext, IpWidgetProvider::class.java))
            ids.forEach { id -> IpWidgetProvider.render(applicationContext, manager, id, ip, "$flag  $country", flag) }
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    private fun countryFlag(code: String): String {
        if (!code.matches(Regex("[A-Z]{2}"))) return "🌐"
        return code.map { Character.toChars(127397 + it.code).concatToString() }.joinToString("")
    }
}