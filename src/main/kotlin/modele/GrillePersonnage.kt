package modele

class GrillePersonnage(
    private var personnages: List<Personnage> = emptyList(),
    private val nbColonnes: Int = 4 // Nombre de colonnes par défaut pour la grille
) {

    // Map pour garder trace des personnages masqués
    private val personnagesMasques = mutableSetOf<Personnage>()

    constructor() : this(emptyList(), 4)

    fun filtrer(question: String): List<Personnage> {
        // Analyse simple de la question pour extraire l'attribut recherché
        // Format attendu : "Est-ce que le personnage a [attribut] ?"
        val attribut = extraireAttribut(question)

        return if (attribut.isNotEmpty()) {
            personnages.filter { personnage ->
                !personnagesMasques.contains(personnage) &&
                        personnage.Attribut(attribut)
            }
        } else {
            // Si on ne peut pas analyser la question, retourner tous les personnages visibles
            getPersonnagesVisibles()
        }
    }

    fun get(ligne: Int, colonne: Int): Personnage? {
        val index = ligne * nbColonnes + colonne
        return if (index >= 0 && index < personnages.size) {
            personnages[index]
        } else {
            null
        }
    }

    fun masquerPersonnages(criteres: Map<String, Boolean>) {
        personnages.forEach { personnage ->
            var doitMasquer = false

            criteres.forEach { (attribut, valeurAttendue) ->
                if (personnage.Attribut(attribut) != valeurAttendue) {
                    doitMasquer = true
                }
            }

            if (doitMasquer) {
                personnagesMasques.add(personnage)
            }
        }
    }

    // Méthodes utiles supplémentaires
    fun getPersonnagesVisibles(): List<Personnage> {
        return personnages.filter { !personnagesMasques.contains(it) }
    }

    fun getTousPersonnages(): List<Personnage> {
        return personnages.toList() // Copie défensive
    }

    fun setPersonnages(nouveauxPersonnages: List<Personnage>) {
        personnages = nouveauxPersonnages.toList()
        personnagesMasques.clear() // Reset des personnages masqués
    }

    fun reinitialiserMasques() {
        personnagesMasques.clear()
    }

    fun getNombrePersonnagesVisibles(): Int {
        return getPersonnagesVisibles().size
    }

    fun getNombrePersonnagesTotal(): Int {
        return personnages.size
    }

    fun estMasque(personnage: Personnage): Boolean {
        return personnagesMasques.contains(personnage)
    }

    fun masquerPersonnage(personnage: Personnage) {
        personnagesMasques.add(personnage)
    }

    fun devoilerPersonnage(personnage: Personnage) {
        personnagesMasques.remove(personnage)
    }

    // Méthode pour obtenir les dimensions de la grille
    fun getNombreLignes(): Int {
        return if (personnages.isEmpty()) 0 else (personnages.size + nbColonnes - 1) / nbColonnes
    }

    fun getNombreColonnes(): Int = nbColonnes

    // Méthode privée pour extraire l'attribut d'une question
    private fun extraireAttribut(question: String): String {
        // Implémentation simple - peut être améliorée selon le format exact des questions
        val questionLower = question.lowercase()

        // Recherche de patterns communs
        val patterns = listOf(
            "a les cheveux",
            "porte des lunettes",
            "est un homme",
            "est une femme",
            "a une barbe",
            "a une moustache",
            "porte un chapeau"
        )

        patterns.forEach { pattern ->
            if (questionLower.contains(pattern)) {
                return when (pattern) {
                    "a les cheveux" -> extractCouleurCheveux(questionLower)
                    "porte des lunettes" -> "lunettes"
                    "est un homme" -> "homme"
                    "est une femme" -> "femme"
                    "a une barbe" -> "barbe"
                    "a une moustache" -> "moustache"
                    "porte un chapeau" -> "chapeau"
                    else -> ""
                }
            }
        }

        return ""
    }

    private fun extractCouleurCheveux(question: String): String {
        val couleurs = listOf("blonds", "bruns", "noirs", "roux", "blancs", "gris")
        couleurs.forEach { couleur ->
            if (question.contains(couleur)) {
                return "cheveux_$couleur"
            }
        }
        return "cheveux"
    }

    override fun toString(): String {
        return "GrillePersonnage(${personnages.size} personnages, ${getPersonnagesVisibles().size} visibles)"
    }
}