package modele

open class Question(
    private var texte: String = "",
    private var attributCible: String = "",
    contenu: String = "",
    idJoueurSource: Int = 0,
    idJoueurDestination: Int = 0
) : Action(contenu.ifEmpty { texte }, idJoueurSource, idJoueurDestination) {

    // Constructeurs supplémentaires
    constructor() : this("", "", "", 0, 0)

    constructor(texte: String, attributCible: String) : this(texte, attributCible, texte, 0, 0)

    constructor(texte: String, idSource: Int, idDest: Int) : this(texte, "", texte, idSource, idDest)

    init {
        // S'assurer que le contenu de l'action correspond au texte de la question
        if (getContenu().isEmpty() && texte.isNotEmpty()) {
            setContenu(texte)
        }

        // Extraire automatiquement l'attribut cible si pas fourni
        if (attributCible.isEmpty() && texte.isNotEmpty()) {
            attributCible = extraireAttributAutomatiquement(texte)
        }
    }

    // Getters
    fun getTexte(): String = texte
    fun getAttributCible(): String = attributCible

    // Setters
    fun setTexte(nouveauTexte: String) {
        texte = nouveauTexte
        setContenu(nouveauTexte) // Synchroniser avec le contenu de Action
        // Réextraire l'attribut si nécessaire
        if (attributCible.isEmpty()) {
            attributCible = extraireAttributAutomatiquement(nouveauTexte)
        }
    }

    fun setAttributCible(nouvelAttribut: String) {
        attributCible = nouvelAttribut
    }

    // Implémentation des méthodes abstraites de Action
    override fun executer(): Boolean {
        return if (estValideQuestion()) {
            // Log ou traitement de l'exécution de la question
            println("Question exécutée: $texte")
            true
        } else {
            false
        }
    }

    override fun getTypeAction(): String = "QUESTION"

    // Méthode principale pour appliquer le filtre
    fun appliquerFiltre(personnages: List<Personnage>): List<Personnage> {
        if (attributCible.isEmpty()) {
            return personnages // Pas de filtre si pas d'attribut cible
        }

        return when (determinerTypeQuestion()) {
            TypeQuestion.ATTRIBUT_POSITIF -> {
                personnages.filter { it.Attribut(attributCible) }
            }
            TypeQuestion.ATTRIBUT_NEGATIF -> {
                personnages.filter { !it.Attribut(attributCible) }
            }
            TypeQuestion.COMPARAISON -> {
                appliquerFiltreComparaison(personnages)
            }
            TypeQuestion.AUTRE -> {
                personnages // Retourner tous les personnages si type inconnu
            }
        }
    }

    // Méthodes de validation
    fun estValideQuestion(): Boolean {
        return texte.isNotBlank() &&
                texte.contains("?") &&
                validerIds() &&
                texte.length <= 200
    }

    fun aAttributCible(): Boolean {
        return attributCible.isNotEmpty()
    }

    // Méthode pour déterminer le type de question
    private fun determinerTypeQuestion(): TypeQuestion {
        val texteLower = texte.lowercase()

        return when {
            texteLower.contains("a-t-il") || texteLower.contains("a-t-elle") ||
                    texteLower.contains("porte-t-il") || texteLower.contains("porte-t-elle") ||
                    texteLower.contains("est-ce qu") -> TypeQuestion.ATTRIBUT_POSITIF

            texteLower.contains("n'a pas") || texteLower.contains("ne porte pas") ||
                    texteLower.contains("n'est pas") -> TypeQuestion.ATTRIBUT_NEGATIF

            texteLower.contains("plus") || texteLower.contains("moins") ||
                    texteLower.contains("autant") -> TypeQuestion.COMPARAISON

            else -> TypeQuestion.AUTRE
        }
    }

    // Méthode pour extraire automatiquement l'attribut depuis le texte
    private fun extraireAttributAutomatiquement(texte: String): String {
        val texteLower = texte.lowercase()

        // Patterns pour différents types d'attributs
        val attributsMap = mapOf(
            "lunettes" to listOf("lunettes", "porte des lunettes"),
            "barbe" to listOf("barbe", "une barbe"),
            "moustache" to listOf("moustache", "une moustache"),
            "chapeau" to listOf("chapeau", "un chapeau", "casquette"),
            "cheveux_blonds" to listOf("cheveux blonds", "blonds"),
            "cheveux_bruns" to listOf("cheveux bruns", "bruns"),
            "cheveux_noirs" to listOf("cheveux noirs", "noirs"),
            "cheveux_roux" to listOf("cheveux roux", "roux"),
            "homme" to listOf("homme", "masculin", "un homme"),
            "femme" to listOf("femme", "féminin", "une femme"),
            "jeune" to listOf("jeune", "jeunes"),
            "âgé" to listOf("âgé", "vieux", "vieille", "ancien")
        )

        attributsMap.forEach { (attribut, mots) ->
            mots.forEach { mot ->
                if (texteLower.contains(mot)) {
                    return attribut
                }
            }
        }

        return ""
    }

    // Méthode pour appliquer un filtre de comparaison (peut être étendue)
    private fun appliquerFiltreComparaison(personnages: List<Personnage>): List<Personnage> {
        // Implémentation basique - peut être étendue selon les besoins
        return personnages
    }

    // Méthode pour obtenir des suggestions d'attributs possibles
    fun getSuggestionsAttributs(): List<String> {
        return listOf(
            "lunettes", "barbe", "moustache", "chapeau",
            "cheveux_blonds", "cheveux_bruns", "cheveux_noirs", "cheveux_roux",
            "homme", "femme", "jeune", "âgé"
        )
    }

    // Méthode pour formater la question pour l'affichage
    fun getQuestionFormatee(): String {
        return if (texte.endsWith("?")) texte else "$texte ?"
    }

    // Override du résumé pour les questions
    override fun getResume(): String {
        return "Question: ${getQuestionFormatee()} [${attributCible.ifEmpty { "attribut non défini" }}]"
    }

    // Méthode pour créer une question opposée
    fun creerQuestionOpposee(): Question {
        val texteOppose = when {
            texte.contains("a-t-il") -> texte.replace("a-t-il", "n'a-t-il pas")
            texte.contains("a-t-elle") -> texte.replace("a-t-elle", "n'a-t-elle pas")
            texte.contains("porte-t-il") -> texte.replace("porte-t-il", "ne porte-t-il pas")
            texte.contains("porte-t-elle") -> texte.replace("porte-t-elle", "ne porte-t-elle pas")
            else -> "Non: $texte"
        }

        return Question(texteOppose, attributCible, texteOppose, getIdJoueurSource(), getIdJoueurDestination())
    }

    override fun toString(): String {
        return "Question(texte='$texte', attribut='$attributCible', source=${getIdJoueurSource()}, dest=${getIdJoueurDestination()})"
    }
}

enum class TypeQuestion {
    ATTRIBUT_POSITIF,
    ATTRIBUT_NEGATIF,
    COMPARAISON,
    AUTRE
}