package com.iteknia.minomina.custom

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.iteknia.minomina.R
import com.iteknia.minomina.api.Fields
import com.iteknia.minomina.utils.Constants
import com.iteknia.minomina.utils.Utils
import org.json.JSONException
import org.json.JSONObject

class FirebaseMessagingService: FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM_TOKEN", "onNewToken: $token")
        if (Utils.getPreference(Fields.JWT).isNotBlank())
            Utils.registerFirebaseToken()
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {

        // Check if message contains a data payload.
        if (remoteMessage.data.isNotEmpty()) {
            Utils.log("FirebaseMessagingService", "Message data payload: " + remoteMessage.data)
            try {
                val title = remoteMessage.data.get("title").toString()
                val msg = remoteMessage.data.get("msg").toString()
                sendNotification(
                    applicationContext,
                    title,
                    msg
                )
            } catch (e: JSONException) {
                Utils.error("FirebaseMessagingService", e.message, e)
            }
        }
    }

    private fun sendNotification(
        context: Context?,
        title: String, messageBody: String
    ) {
        /*val intent = Intent(context, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        intent.putExtra("todoId", todoId)
        val pendingIntent = PendingIntent.getActivity(
            context, Utils.getUniqueId(),
            intent, PendingIntent.FLAG_ONE_SHOT
        )*/
        val channelId: String = context?.getString(R.string.default_notification_channel_id)!!
        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val notificationBuilder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(messageBody)
            .setAutoCancel(true)
            .setSound(defaultSoundUri)
            //.setContentIntent(pendingIntent)
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Channel human readable title",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(channel)
        }
        notificationManager.notify(Utils.getUniqueId(), notificationBuilder.build())
    }
}