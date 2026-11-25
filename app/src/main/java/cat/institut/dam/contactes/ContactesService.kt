package cat.institut.dam.contactes

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

/**
 * Obté els contactes (de la xarxa o de la còpia local) i baixa imatges.
 * Cap d'aquestes funcions es pot cridar des del fil principal: fan feina lenta.
 */
object ContactesService {

    const val URL_CONTACTES = "https://jsonplaceholder.typicode.com/users"

    /** Fa la petició HTTP i torna els contactes. Llença una excepció si falla. */
    fun desDeXarxa(): List<Contacte> {
        val connexio = URL(URL_CONTACTES).openConnection() as HttpURLConnection
        try {
            connexio.requestMethod = "GET"
            connexio.connectTimeout = 8000
            connexio.readTimeout = 8000
            if (connexio.responseCode != HttpURLConnection.HTTP_OK) {
                throw IllegalStateException("El servidor ha respost amb ${connexio.responseCode}")
            }
            val text = connexio.inputStream.bufferedReader().use { it.readText() }
            return parseja(text)
        } finally {
            connexio.disconnect()
        }
    }

    /** Llegeix la còpia local de assets/contactes.json. */
    fun desDeRecurs(context: Context): List<Contacte> {
        val text = context.assets.open("contactes.json")
            .bufferedReader()
            .use { it.readText() }
        return parseja(text)
    }

    /** Converteix el text JSON (un array d'objectes) en una llista de contactes. */
    fun parseja(text: String): List<Contacte> {
        val array = JSONArray(text)
        val llista = mutableListOf<Contacte>()
        for (i in 0 until array.length()) {
            llista.add(Contacte.desDeJson(array.getJSONObject(i)))
        }
        return llista
    }

    /** Baixa una imatge com a Bitmap; torna null si falla (sense xarxa, etc.). */
    fun baixaImatge(url: String): Bitmap? {
        return try {
            val connexio = URL(url).openConnection() as HttpURLConnection
            try {
                connexio.connectTimeout = 8000
                connexio.readTimeout = 8000
                connexio.inputStream.use { BitmapFactory.decodeStream(it) }
            } finally {
                connexio.disconnect()
            }
        } catch (e: Exception) {
            null
        }
    }
}