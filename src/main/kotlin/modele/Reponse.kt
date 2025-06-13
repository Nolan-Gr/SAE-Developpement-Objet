package modele

open class Reponse(
    private var estVrai: Boolean = false,
    private var idJoueurCible: Int = 0,
    private var questionOriginale: Question? = null,
    private var justification: String = "",
    contenu: String = "",
    idJoueurSource: Int = 0,
    idJoueurDestination: Int = 0
) : Action(contenu.ifEmpty { if (estVrai) "Oui" else "Non" }, idJoueurSource, idJoueurDestination) {

    // Constructeurs supplémentaires
    constructor() : this(false, 0, null, "", "", 0, 0)

    constructor(estVrai: Boolean) : this(estVrai, 0, null, "", "", 0, 0)

    constructor(estVrai: Boolean, idSource: Int, idDest: Int) :
            this(estVrai, 0, null, "", "", idSource, idDest)

    constructor(estVrai: Boolean, question: Question) :
            this(estVrai, 0, question, "", "", question.getIdJoueurDestination(), question.getIdJoueurSource())

    constructor(estVrai: Boolean, question: Question, justification: String) :
            this(estVrai, 0, question, justification, "", question.getIdJoueurDestination(), question.getIdJoueurSource())

    init {
        // S'assurer que le contenu de l'action correspond à la réponse
        if (getContenu().isEmpty()) {
            setContenu(genererContenuReponse())
        }

        // Si on a une question originale, s'assurer que les IDs correspondent
        questionOriginale?.let { question ->
            if (getIdJoueurSource() == 0) {
                setIdJoueurSource(question.getIdJoueurDestination())
            }
            if (getIdJoueurDestination() == 0) {
                setIdJoueurDestination(question.getIdJoueurSource())
            }
        }
    }

    // Getters
    fun getEstVrai(): Boolean = estVrai
    fun getIdJoueurCible(): Int = idJoueurCible
    fun getQuestionOriginale(): Question? = questionOriginale
    fun getJustification(): String = justification

    // Setters
    fun setEstVrai(nouvelleValeur: Boolean) {
        estVrai = nouvelleValeur
        setContenu(genererContenuReponse())
    }

    fun setIdJoueurCible(nouvelId: Int) {
        idJoueurCible = nouvelId
    }

    fun setQuestionOriginale(question: Question) {
        questionOriginale = question
        // Ajuster automatiquement les IDs si nécessaire
        if (getIdJoueurSource() == 0) {
            setIdJoueurSource(question.getIdJoueurDestination())
        }
        if (getIdJoueurDestination() == 0) {
            setIdJoueurDestination(question.getIdJoueurSource())
        }
    }

    fun setJustification(nouvelleJustification: String) {
        justification = nouvelleJustification
        setContenu(genererContenuReponse())
    }

    // Implémentation des méthodes abstraites de Action
    override fun executer(): Boolean {
        return if (estValideReponse()) {
            // Log ou traitement de l'exécution de la réponse
            println("Réponse exécutée: ${getContenu()}")

            // Si on a une question originale, on peut mettre à jour des statistiques
            questionOriginale?.let { question ->
                println("En réponse à: ${question.getTexte()}")
            }

            true
        } else {
            println("Réponse invalide")
            false
        }
    }

    override fun getTypeAction(): String = "REPONSE"

    // Méthodes de validation
    fun estValideReponse(): Boolean {
        return validerIds() &&
                (questionOriginale != null || getContenu().isNotBlank())
    }

    fun aQuestionOriginale(): Boolean {
        return questionOriginale != null
    }

    // Méthode pour appliquer la réponse à une liste de personnages
    fun appliquerReponse(personnages: List<Personnage>): List<Personnage> {
        return questionOriginale?.let { question ->
            if (estVrai) {
                // Si la réponse est "oui", garder les personnages qui correspondent
                question.appliquerFiltre(personnages)
            } else {
                // Si la réponse est "non", garder les personnages qui ne correspondent pas
                val personnagesCorrespondants = question.appliquerFiltre(personnages)
                personnages.filter { !personnagesCorrespondants.contains(it) }
            }
        } ?: personnages
    }

    // Méthode pour générer le contenu de la réponse
    private fun genererContenuReponse(): String {
        val reponseBase = if (estVrai) "Oui" else "Non"
        return if (justification.isNotEmpty()) {
            "$reponseBase - $justification"
        } else {
            reponseBase
        }
    }

    // Méthode pour obtenir la réponse sous forme textuelle
    fun getReponseTexte(): String {
        return if (estVrai) "Oui" else "Non"
    }

    // Méthode pour obtenir la réponse avec contexte
    fun getReponseAvecContexte(): String {
        return questionOriginale?.let { question ->
            "Q: ${question.getTexte()}\nR: ${getReponseTexte()}" +
                    if (justification.isNotEmpty()) "\nJustification: $justification" else ""
        } ?: getReponseTexte()
    }

    // Méthode pour créer une réponse opposée
    fun creerReponseOpposee(): Reponse {
        return Reponse(
            estVrai = !this.estVrai,
            idJoueurCible = this.idJoueurCible,
            questionOriginale = this.questionOriginale,
            justification = "Réponse opposée: $justification",
            contenu = "",
            idJoueurSource = this.getIdJoueurSource(),
            idJoueurDestination = this.getIdJoueurDestination()
        )
    }

    // Méthode pour vérifier la cohérence avec une question
    fun estCoherenteAvecQuestion(question: Question): Boolean {
        return questionOriginale?.equals(question) == true ||
                (getIdJoueurSource() == question.getIdJoueurDestination() &&
                        getIdJoueurDestination() == question.getIdJoueurSource())
    }

    // Méthode pour calculer l'impact de la réponse sur le jeu
    fun calculerImpact(personnagesAvant: List<Personnage>): Map<String, Int> {
        val personnagesApres = appliquerReponse(personnagesAvant)
        return mapOf(
            "personnagesAvant" to personnagesAvant.size,
            "personnagesApres" to personnagesApres.size,
            "personnagesElimines" to (personnagesAvant.size - personnagesApres.size)
        )
    }

    // Méthode pour obtenir des statistiques sur la réponse
    fun getStatistiques(): Map<String, Any> {
        return mapOf(
            "estVrai" to estVrai,
            "aQuestionOriginale" to aQuestionOriginale(),
            "aJustification" to justification.isNotEmpty(),
            "longueurJustification" to justification.length,
            "idJoueurCible" to idJoueurCible,
            "horodatage" to getHorodatageFormate()
        )
    }

    // Override du résumé pour les réponses
    override fun getResume(): String {
        val questionTexte = questionOriginale?.getTexte() ?: "Question inconnue"
        return "Réponse: ${getReponseTexte()} à '$questionTexte'"
    }

    // Méthode pour exporter la réponse au format JSON-like
    fun exporterVersMap(): Map<String, Any?> {
        return mapOf(
            "reponse" to getReponseTexte(),
            "estVrai" to estVrai,
            "question" to questionOriginale?.getTexte(),
            "attributCible" to questionOriginale?.getAttributCible(),
            "justification" to justification.takeIf { it.isNotEmpty() },
            "joueurSource" to getIdJoueurSource(),
            "joueurDestination" to getIdJoueurDestination(),
            "horodatage" to getHorodatageFormate(),
            "idAction" to getIdAction()
        )
    }

    // Méthode pour créer une réponse depuis une Map (utile pour la désérialisation)
    companion object {
        fun creerDepuisMap(donnees: Map<String, Any>): Reponse {
            val estVrai = donnees["estVrai"] as? Boolean ?: false
            val justification = donnees["justification"] as? String ?: ""
            val idSource = (donnees["joueurSource"] as? Number)?.toInt() ?: 0
            val idDest = (donnees["joueurDestination"] as? Number)?.toInt() ?: 0

            return Reponse(
                estVrai = estVrai,
                justification = justification,
                contenu = "",
                idJoueurSource = idSource,
                idJoueurDestination = idDest
            )
        }
    }

    override fun toString(): String {
        return "Reponse(reponse='${getReponseTexte()}', question='${questionOriginale?.getTexte() ?: "N/A"}', " +
                "source=${getIdJoueurSource()}, dest=${getIdJoueurDestination()}, justification='$justification')"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Reponse) return false
        if (!super.equals(other)) return false

        return estVrai == other.estVrai &&
                idJoueurCible == other.idJoueurCible &&
                questionOriginale == other.questionOriginale &&
                justification == other.justification
    }

    override fun hashCode(): Int {
        var result = super.hashCode()
        result = 31 * result + estVrai.hashCode()
        result = 31 * result + idJoueurCible.hashCode()
        result = 31 * result + (questionOriginale?.hashCode() ?: 0)
        result = 31 * result + justification.hashCode()
        return result
    }
}