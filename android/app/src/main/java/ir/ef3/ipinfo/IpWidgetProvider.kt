package ir.ef3.ipinfo

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class IpWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { id -> render(context, manager, id, "در حال دریافت IP…", "در حال شناسایی کشور…", "🌐") }
        schedule(context)
        enqueue(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) enqueue(context)
    }

    companion object {
        const val ACTION_REFRESH = "ir.ef3.ipinfo.REFRESH"
        fun render(context: Context, manager: AppWidgetManager, id: Int, ip: String, country: String, flag: String) {
            val views = RemoteViews(context.packageName, R.layout.widget_ip)
            views.setTextViewText(R.id.widget_ip, ip)
            views.setTextViewText(R.id.widget_country, country)
            views.setTextViewText(R.id.widget_flag, flag)
            val intent = Intent(context, IpWidgetProvider::class.java).setAction(ACTION_REFRESH)
            val pending = PendingIntent.getBroadcast(context, id, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_refresh, pending)
            views.setOnClickPendingIntent(R.id.widget_ip, pending)
            manager.updateAppWidget(id, views)
        }
        fun enqueue(context: Context) {
            val request = OneTimeWorkRequestBuilder<IpRefreshWorker>()
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build()
            WorkManager.getInstance(context).enqueue(request)
        }
        private fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<IpRefreshWorker>(30, TimeUnit.MINUTES)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork("ip-widget-refresh", ExistingPeriodicWorkPolicy.UPDATE, request)
        }
    }
}