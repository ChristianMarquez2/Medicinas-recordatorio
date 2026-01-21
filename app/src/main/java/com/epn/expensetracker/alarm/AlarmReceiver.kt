package com.epn.expensetracker.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.epn.expensetracker.MainActivity
import com.epn.expensetracker.R

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // Recuperamos el nombre del medicamento y el ID
        val nombreMedicamento = intent.getStringExtra("NOMBRE_MEDICAMENTO") ?: "Medicamento"
        val dosisMedicamento = intent.getStringExtra("DOSIS_MEDICAMENTO") ?: ""
        val notificacionId = intent.getIntExtra("ID_MEDICAMENTO", 0)

        mostrarNotificacion(context, nombreMedicamento, dosisMedicamento, notificacionId)
    }

    private fun mostrarNotificacion(context: Context, nombre: String, dosis: String, id: Int) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "medication_channel_alert"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val canal = NotificationChannel(
                channelId,
                "Recordatorios de Medicinas",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Canal para alarmas de medicamentos"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 1000, 500, 1000) // Vibra fuerte
                setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), audioAttributes)
            }
            notificationManager.createNotificationChannel(canal)
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            id, // ID único para el PendingIntent
            openIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val notificacion = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Asegúrate de tener un icono válido
            .setContentTitle("¡Hora de tu medicina!")
            .setContentText("Te toca tomar: $nombre $dosis")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(id, notificacion) // ID único para que no se reemplacen notificaciones
    }
}