package cat.institut.dam.contactes

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.AlarmClock
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * La fitxa d'un contacte. Rep només l'id per l'Intent i busca la resta de
 * dades al ContactesRepository (que és compartit amb la llista).
 */
class ContacteDetallActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "cat.institut.dam.contactes.EXTRA_ID"
        private const val REQUEST_FOTO = 200
    }

    private lateinit var contacte: Contacte
    private lateinit var ivFoto: ImageView
    private val filPrincipal = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detall)
        Finestres.aplica(this, findViewById<View>(R.id.arrel))

        // 1. Recuperem l'id i busquem el contacte; si no existeix, tanquem.
        val id = intent.getIntExtra(EXTRA_ID, -1)
        val trobat = ContactesRepository.contacte(id)
        if (trobat == null) {
            Toast.makeText(this, R.string.error_contacte, Toast.LENGTH_LONG).show()
            finish()
            return
        }
        contacte = trobat

        // 2. Mostrem les dades.
        ivFoto = findViewById(R.id.ivFoto)
        findViewById<TextView>(R.id.tvNom).text = contacte.nom
        findViewById<TextView>(R.id.tvEmail).text = contacte.email
        findViewById<TextView>(R.id.tvTelefon).text = contacte.telefon
        findViewById<TextView>(R.id.tvAdreca).text = contacte.adreçaCompleta
        findViewById<TextView>(R.id.tvWeb).text = contacte.web

        val chkFavorit = findViewById<CheckBox>(R.id.chkFavorit)
        chkFavorit.isChecked = ContactesRepository.esFavorit(contacte.id)
        chkFavorit.setOnCheckedChangeListener { _, _ ->
            ContactesRepository.alternaFavorit(contacte.id)
        }

        // 3. La foto: la triada per l'usuari, o l'avatar de la xarxa.
        ponPlaceholder()
        val fotoPropia = ContactesRepository.foto(contacte.id)
        if (fotoPropia != null) {
            mostraUri(fotoPropia)
        } else {
            baixaAvatar()
        }

        // 4. Els sis botons.
        findViewById<Button>(R.id.btnTrucar).setOnClickListener {
            obre(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(contacte.telefon)}")))
        }

        findViewById<Button>(R.id.btnCorreu).setOnClickListener {
            obre(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${contacte.email}")))
        }

        findViewById<Button>(R.id.btnMapa).setOnClickListener {
            val etiqueta = Uri.encode(contacte.nom)
            val posicio = "${contacte.latitud},${contacte.longitud}"
            obre(Intent(Intent.ACTION_VIEW, Uri.parse("geo:$posicio?q=$posicio($etiqueta)")))
        }

        findViewById<Button>(R.id.btnWeb).setOnClickListener {
            var web = contacte.web
            if (!web.startsWith("http")) web = "https://$web"
            obre(Intent(Intent.ACTION_VIEW, Uri.parse(web)))
        }

        findViewById<Button>(R.id.btnAlarma).setOnClickListener {
            val alarma = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                putExtra(AlarmClock.EXTRA_HOUR, 9)
                putExtra(AlarmClock.EXTRA_MINUTES, 0)
                putExtra(AlarmClock.EXTRA_MESSAGE, getString(R.string.alarma_missatge, contacte.nom))
            }
            obre(alarma)
        }

        findViewById<Button>(R.id.btnGaleria).setOnClickListener {
            val galeria = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
                addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or
                            Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                )
            }
            try {
                @Suppress("DEPRECATION")
                startActivityForResult(galeria, REQUEST_FOTO)
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(this, R.string.error_app_no_disponible, Toast.LENGTH_LONG).show()
            }
        }
    }

    /** Obre un Intent implícit; si no hi ha cap app que el pugui atendre, avisa. */
    private fun obre(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.error_app_no_disponible, Toast.LENGTH_LONG).show()
        }
    }

    /** Dibuix per defecte (una persona), amb marge perquè no ompli tot el cercle. */
    private fun ponPlaceholder() {
        val marge = (32 * resources.displayMetrics.density).toInt()
        ivFoto.setPadding(marge, marge, marge, marge)
        ivFoto.setImageResource(R.drawable.ic_contacte)
    }

    /** Una foto real ha d'omplir tot el cercle: treiem el marge. */
    private fun mostraFoto() {
        ivFoto.setPadding(0, 0, 0, 0)
    }

    private fun mostraUri(uri: Uri) {
        try {
            mostraFoto()
            ivFoto.setImageURI(uri)
        } catch (e: SecurityException) {
            // El permís de la URI s'ha perdut: tornem al dibuix per defecte.
            ponPlaceholder()
        }
    }

    /** Baixa l'avatar en un fil de segon pla i el mostra quan arriba. */
    private fun baixaAvatar() {
        Thread {
            val bitmap = ContactesService.baixaImatge(contacte.urlAvatar)
            filPrincipal.post {
                // Si ha fallat (sense xarxa), es queda el dibuix per defecte.
                if (bitmap != null && !isFinishing && ContactesRepository.foto(contacte.id) == null) {
                    mostraFoto()
                    ivFoto.setImageBitmap(bitmap)
                }
            }
        }.start()
    }

    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_FOTO || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        try {
            contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (e: SecurityException) {
            // alguns selectors no concedeixen un permís persistent
        }
        ContactesRepository.desaFoto(contacte.id, uri)
        mostraUri(uri)
    }
}