package cat.institut.dam.contactes

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * MainActivity — la llista de contactes.
 */
class MainActivity : AppCompatActivity() {

    companion object {
        /** Codi de la petició de permís de notificacions. */
        private const val REQUEST_NOTIFICACIONS = 100
    }

    private lateinit var etCerca: EditText
    private lateinit var btnActualitza: Button
    private lateinit var pbCarga: ProgressBar
    private lateinit var txtBuit: TextView
    private lateinit var txtAvis: TextView
    private lateinit var rvContactes: RecyclerView

    private lateinit var adapter: ContacteAdapter

    /** Cua de missatges del fil principal: serveix per tornar de la feina en segon pla. */
    private val filPrincipal = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        Finestres.aplica(this, findViewById<View>(R.id.arrel))

        etCerca = findViewById(R.id.etCerca)
        btnActualitza = findViewById(R.id.btnActualitza)
        pbCarga = findViewById(R.id.pbCarga)
        txtBuit = findViewById(R.id.txtBuit)
        txtAvis = findViewById(R.id.txtAvis)
        rvContactes = findViewById(R.id.rvContactes)

        // TODO 1: adapter i RecyclerView
        adapter = ContacteAdapter(
            onContacteClick = { contacte ->
                // Intent explícit: només viatja l'id, la fitxa busca la resta al repositori.
                val intent = Intent(this, ContacteDetallActivity::class.java)
                intent.putExtra(ContacteDetallActivity.EXTRA_ID, contacte.id)
                startActivity(intent)
            },
            onFavoritClick = { contacte ->
                ContactesRepository.alternaFavorit(contacte.id)
            }
        )
        rvContactes.layoutManager = LinearLayoutManager(this)
        rvContactes.adapter = adapter

        // TODO 2: filtrar la llista a cada tecla
        etCerca.doAfterTextChanged { text ->
            mostra(ContactesRepository.cerca(text?.toString().orEmpty()))
        }

        // TODO 3: el botó torna a carregar els contactes
        btnActualitza.setOnClickListener { carrega() }

        carrega()
    }

    /** En tornar de la fitxa, repinta la llista perquè el favorit surti actualitzat. */
    override fun onResume() {
        super.onResume()
        rvContactes.adapter?.notifyDataSetChanged()
    }

    /** Posa la llista a l'adapter i mostra el text de "buit" si no hi ha res. */
    private fun mostra(llista: List<Contacte>) {
        adapter.actualitza(llista)
        if (llista.isEmpty()) {
            val missatge = if (etCerca.text.isNullOrEmpty()) R.string.txt_buit else R.string.txt_buit_cerca
            txtBuit.setText(missatge)
            txtBuit.visibility = View.VISIBLE
        } else {
            txtBuit.visibility = View.GONE
        }
    }

    /**
     * TODO 5: carrega els contactes.
     * La xarxa va en un fil de segon pla; el resultat torna al fil principal amb el Handler.
     * Si la xarxa falla, es fa servir la còpia local i es mostra l'avís.
     */
    private fun carrega() {
        pbCarga.visibility = View.VISIBLE
        btnActualitza.isEnabled = false

        Thread {
            // Parell: (contactes, s'ha fet servir la còpia local?). null si tot falla.
            val resultat: Pair<List<Contacte>, Boolean>? = try {
                Pair(ContactesService.desDeXarxa(), false)
            } catch (e: Exception) {
                try {
                    Pair(ContactesService.desDeRecurs(this), true)
                } catch (e2: Exception) {
                    null
                }
            }

            filPrincipal.post {
                pbCarga.visibility = View.GONE
                btnActualitza.isEnabled = true

                if (resultat == null) {
                    Toast.makeText(this, R.string.error_carrega, Toast.LENGTH_LONG).show()
                } else {
                    val (contactes, senseXarxa) = resultat
                    ContactesRepository.actualitza(contactes)
                    txtAvis.setText(R.string.avis_dades_locals)
                    txtAvis.visibility = if (senseXarxa) View.VISIBLE else View.GONE
                    mostra(ContactesRepository.cerca(etCerca.text.toString()))

                    // TODO 4: primer carreguem, després demanem el permís i notifiquem.
                    if (tePermisNotificacions()) {
                        Notificacions.mostraContactesCarregats(this, contactes.size)
                    } else {
                        demanaPermisNotificacions()
                    }
                }
            }
        }.start()
    }

    /** Abans d'Android 13 el permís no existeix; des d'allà cal tenir-lo concedit. */
    private fun tePermisNotificacions(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            this, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * A partir d'Android 13 (API 33) cal demanar permís en temps d'execució
     * per poder mostrar notificacions. En versions anteriors el permís no
     * existeix i no cal demanar-lo.
     */
    private fun demanaPermisNotificacions() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val permissio = Manifest.permission.POST_NOTIFICATIONS
        if (ContextCompat.checkSelfPermission(this, permissio) == PackageManager.PERMISSION_GRANTED) {
            return
        }
        requestPermissions(arrayOf(permissio), REQUEST_NOTIFICACIONS)
    }

    /**
     * Resposta de l'usuari a la petició de permís: si el concedeix, notifiquem;
     * si el denega, avisem amb un Toast i l'app continua igual.
     */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_NOTIFICACIONS) {
            val concedit = grantResults.isNotEmpty() &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED
            if (concedit) {
                Notificacions.mostraContactesCarregats(this, ContactesRepository.llista.size)
            } else {
                // TODO 6: avisar que no es mostraran notificacions
                Toast.makeText(this, R.string.permis_denegada, Toast.LENGTH_LONG).show()
            }
        }
    }
}