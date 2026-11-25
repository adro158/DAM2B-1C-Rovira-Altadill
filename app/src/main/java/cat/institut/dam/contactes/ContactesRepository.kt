package cat.institut.dam.contactes

import android.net.Uri

/**
 * Repositori en memòria: les dades compartides entre la llista i la fitxa.
 * És un object (singleton), així que només n'hi ha una instància a tota l'app.
 */
object ContactesRepository {

    private val contactes = mutableListOf<Contacte>()

    /** Els ids dels contactes marcats com a favorits (un Set no admet duplicats). */
    private val favorits = mutableSetOf<Int>()

    /** Les fotos triades per l'usuari, per id de contacte. */
    private val fotos = mutableMapOf<Int, Uri>()

    /** Còpia de la llista actual de contactes. */
    val llista: List<Contacte>
        get() = contactes.toList()

    /** Substitueix la llista pels contactes nous. */
    fun actualitza(novs: List<Contacte>) {
        contactes.clear()
        contactes.addAll(novs)
    }

    /** Busca un contacte pel seu id; torna null si no el troba. */
    fun contacte(id: Int): Contacte? = contactes.firstOrNull { it.id == id }

    fun esFavorit(id: Int): Boolean = id in favorits

    /** Marca el contacte com a favorit, o el desmarca si ja ho era. */
    fun alternaFavorit(id: Int) {
        if (!favorits.remove(id)) favorits.add(id)
    }

    /** Filtra per nom, ciutat o correu. Amb el text buit torna tots els contactes. */
    fun cerca(texte: String): List<Contacte> {
        val q = texte.trim()
        if (q.isEmpty()) return llista
        return contactes.filter {
            it.nom.contains(q, ignoreCase = true) ||
                    it.ciutat.contains(q, ignoreCase = true) ||
                    it.email.contains(q, ignoreCase = true)
        }
    }

    fun desaFoto(id: Int, uri: Uri) {
        fotos[id] = uri
    }

    fun foto(id: Int): Uri? = fotos[id]
}