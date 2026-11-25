package cat.institut.dam.contactes

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/** Canal i notificació de "contactes carregats". */
object Notificacions {

    private const val CANAL_ID = "contactes_carregats"
    private const val NOTIFICACIO_ID = 1

    // El permís POST_NOTIFICATIONS es comprova abans (a MainActivity) i aquí
    // es torna a mirar amb areNotificationsEnabled().
    @SuppressLint("MissingPermission")
    fun mostraContactesCarregats(context: Context, quantitat: Int) {
        // A partir d'Android 8 cal un canal; es pot crear més d'un cop sense problema.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL_ID,
                context.getString(R.string.canal_notificacions),
                NotificationManager.IMPORTANCE_DEFAULT
            )
            context.getSystemService(NotificationManager::class.java)
                .createNotificationChannel(canal)
        }

        val manager = NotificationManagerCompat.from(context)
        // Si l'usuari ha denegat el permís, simplement no es mostra res.
        if (!manager.areNotificationsEnabled()) return

        val notificacio = NotificationCompat.Builder(context, CANAL_ID)
            .setSmallIcon(R.drawable.ic_notificacio)
            .setContentTitle(context.getString(R.string.notificacio_titol))
            .setContentText(context.getString(R.string.notificacio_text, quantitat))
            .setAutoCancel(true)
            .build()
        manager.notify(NOTIFICACIO_ID, notificacio)
    }
}