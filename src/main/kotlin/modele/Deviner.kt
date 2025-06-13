package modele

open class Deviner(
    private var bonPersonnage: Boolean = false,
    private var idJoueurCible: Int = 0,
    private var personnage: Personnage? = null,
    private var nomPersonnageDevine: String = "",
    private var raisonDevination: String = "",
    contenu: String = "",
    idJoueurSource: Int = 0,
    idJoueurDestination: Int = 0
) : Action(contenu.ifEmpty { genererContenuDevination(personnage, nomPersonnageDevine) }, idJoueurSource, idJoueurDestination) {

    // Constructeurs supplémentaires
    constructor() : this(false, 0, null, "", "", "", 0, 0)

    constructor(personnage: Personnage) :
            this(false, 0, personnage, personnage.getNom(), "", "", 0, 0)

    constructor(nomPersonnage: String) :
            this(false, 0, null, nomPersonnage, "", "", 0, 0)

    constructor(personnage: Personnage, idSource: Int, idDest: Int) :
            this(false, 0, personnage, personnage.getNom(), "", "", idSource, idDest)

    constructor(nomPersonnage: String, idSource: Int, idDest: Int) :
            this(false, 0, null, nomPersonnage, "", "", idSource, idDest)

    constructor(personnage: Personnage, raisonDevination: String, idSource: Int, idDest: Int) :
            this(false, 0, personnage, personnage.getNom(), raisonDevination, "", idSource, idDest)

    init {
        // S'assurer que le contenu de l'action correspond à la devination
        if (getContenu().isEmpty()) {
            setContenu(genererContenuDevination(personnage, nomPersonnageDevine))
        }

        // Si on a un personnage mais pas de nom, extraire le nom
        if (nomPersonnageDevine.isEmpty() && personnage != null) {
            nomPersonnageDevine = personnage!!.getNom()
        }

        // Si on a un nom mais pas de personnage, on peut quand même faire la devination
        if (personnage == null && nomPersonnageDevine.isNotEmpty()) {
            // Le personnage sera résolu plus tard lors de la validation
        }
    }

    // Getters
    fun getBonPersonnage(): Boolean = bonPersonnage
    fun getIdJoueurCible(): Int = idJoueurCible
    fun getPersonnage(): Personnage? = personnage
    fun getNomPersonnageDevine(): String = nomPersonnageDevine
    fun getRaisonDevination(): String = raisonDevination

    // Setters
    fun setBonPersonnage(estBon: Boolean) {
        bonPersonnage = estBon
        setContenu(genererContenuDevination(personnage, nomPersonnageDevine))
    }

    fun setIdJoueurCible(nouvelId: Int) {
        idJoueurCible = nouvelId
    }

    fun setPersonnage(nouveauPersonnage: Personnage) {
        personnage = nouveauPersonnage
        nomPersonnageDevine = nouveauPersonnage.getNom()
        setContenu(genererContenuDevination(personnage, nomPersonnageDevine))
    }

    fun setNomPersonnageDevine(nouveauNom: String) {
        nomPersonnageDevine = nouveauNom
        setContenu(genererContenuDevination(personnage, nomPersonnageDevine))
    }

    fun setRaisonDevination(nouvelleRaison: String) {
        raisonDevination = nouvelleRaison
    }

    // Implémentation des méthodes abstraites de Action
    override fun executer(): Boolean {
        return if (estValideDevination()) {
            println("Devination exécutée: ${getContenu()}")

            if (bonPersonnage) {
                println("✓ Bonne devination ! Le personnage était bien $nomPersonnageDevine")
            } else {
                println("✗ Mauvaise devination. Le personnage n'était pas $nomPersonnageDevine")
            }

            true
        } else {
            println("Devination invalide")
            false
        }
    }

    override fun getTypeAction(): String = "DEVINATION"

    // Méthodes de validation
    fun estValideDevination(): Boolean {
        return validerIds() &&
                (nomPersonnageDevine.isNotBlank() || personnage != null) &&
                nomPersonnageDevine.length <= 100 // Limite raisonnable pour un nom
    }

    fun aPersonnage(): Boolean {
        return personnage != null
    }

    fun aNomPersonnage(): Boolean {
        return nomPersonnageDevine.isNotBlank()
    }

    // Méthode pour vérifier la devination contre le personnage secret d'un joueur
    fun verifierContre(joueurCible: Joueur): Boolean {
        val personnageSecret = joueurCible.getPersonnageSecret()

        if (personnageSecret == null) {
            bonPersonnage = false
            return false
        }

        // Vérification par objet Personnage si disponible
        if (personnage != null) {
            bonPersonnage = personnageSecret == personnage
        } else {
            // Vérification par nom (insensible à la casse)
            bonPersonnage = personnageSecret.getNom().equals(nomPersonnageDevine, ignoreCase = true)
        }

        return bonPersonnage
    }

    // Méthode pour vérifier contre un personnage spécifique
    fun verifierContre(personnageCible: Personnage): Boolean {
        if (personnage != null) {
            bonPersonnage = personnageCible == personnage
        } else {
            bonPersonnage = personnageCible.getNom().equals(nomPersonnageDevine, ignoreCase = true)
        }

        return bonPersonnage
    }

    // Méthode pour obtenir le niveau de confiance de la devination
    fun getNiveauConfiance(): String {
        return when {
            raisonDevination.contains("certain", ignoreCase = true) -> "TRÈS ÉLEVÉ"
            raisonDevination.contains("probable", ignoreCase = true) -> "ÉLEVÉ"
            raisonDevination.contains("possible", ignoreCase = true) -> "MOYEN"
            raisonDevination.contains("hasard", ignoreCase = true) -> "FAIBLE"
            raisonDevination.isEmpty() -> "NON SPÉCIFIÉ"
            else -> "MOYEN"
        }
    }

    // Méthode pour générer des suggestions basées sur les personnages restants
    fun genererSuggestions(personnagesRestants: List<Personnage>): List<String> {
        return when (personnagesRestants.size) {
            0 -> listOf("Aucun personnage disponible")
            1 -> listOf("Il ne reste qu'un personnage : ${personnagesRestants[0].getNom()}")
            in 2..3 -> personnagesRestants.map { "Suggestion : ${it.getNom()}" }
            else -> listOf("Trop de personnages restants (${personnagesRestants.size}) pour suggérer")
        }
    }

    // Méthode pour évaluer la probabilité de succès
    fun evaluerProbabiliteSucces(personnagesRestants: List<Personnage>): Double {
        return when (personnagesRestants.size) {
            0 -> 0.0
            1 -> if (personnagesRestants[0].getNom().equals(nomPersonnageDevine, ignoreCase = true)) 1.0 else 0.0
            else -> 1.0 / personnagesRestants.size
        }
    }

    // Méthode pour obtenir le résultat formaté
    fun getResultat(): String {
        return if (bonPersonnage) {
            "SUCCÈS - $nomPersonnageDevine était le bon personnage !"
        } else {
            "ÉCHEC - $nomPersonnageDevine n'était pas le bon personnage."
        }
    }

    // Méthode pour obtenir les détails complets de la devination
    fun getDetailsDevination(): Map<String, Any> {
        return mapOf(
            "personnageDevine" to nomPersonnageDevine,
            "estCorrect" to bonPersonnage,
            "raisonDevination" to raisonDevination,
            "niveauConfiance" to getNiveauConfiance(),
            "joueurSource" to getIdJoueurSource(),
            "joueurCible" to idJoueurCible,
            "horodatage" to getHorodatageFormate(),
            "aPersonnageObjet" to aPersonnage()
        )
    }

    // Méthode pour créer une devination aléatoire à partir d'une liste
    companion object {
        fun creerDevinationAleatoire(
            personnagesDisponibles: List<Personnage>,
            idSource: Int,
            idDest: Int
        ): Deviner {
            if (personnagesDisponibles.isEmpty()) {
                return Deviner("Personnage inconnu", idSource, idDest)
            }

            val personnageAleatoire = personnagesDisponibles.random()
            return Deviner(
                personnage = personnageAleatoire,
                raisonDevination = "Devination aléatoire parmi ${personnagesDisponibles.size} personnages",
                idSource = idSource,
                idDest = idDest
            )
        }

        fun creerDevinationOptimale(
            personnagesRestants: List<Personnage>,
            idSource: Int,
            idDest: Int
        ): Deviner {
            return when (personnagesRestants.size) {
                0 -> Deviner("Aucun personnage", idSource, idDest)
                1 -> Deviner(
                    personnage = personnagesRestants[0],
                    raisonDevination = "Dernier personnage restant - probabilité de succès : 100%",
                    idSource = idSource,
                    idDest = idDest
                )
                else -> {
                    val personnageChoisi = personnagesRestants.random()
                    Deviner(
                        personnage = personnageChoisi,
                        raisonDevination = "Choix parmi ${personnagesRestants.size} personnages - probabilité : ${(100.0/personnagesRestants.size).toInt()}%",
                        idSource = idSource,
                        idDest = idDest
                    )
                }
            }
        }

        // Méthode utilitaire pour générer le contenu
        private fun genererContenuDevination(personnage: Personnage?, nom: String): String {
            return when {
                personnage != null -> "Je devine : ${personnage.getNom()}"
                nom.isNotBlank() -> "Je devine : $nom"
                else -> "Devination en cours..."
            }
        }
    }

    // Override du résumé pour les devinations
    override fun getResume(): String {
        val resultat = if (bonPersonnage) "✓" else "✗"
        return "Devination: $nomPersonnageDevine $resultat"
    }

    // Méthode pour obtenir des statistiques sur la devination
    fun getStatistiques(): Map<String, Any> {
        return mapOf(
            "estCorrecte" to bonPersonnage,
            "personnageDevine" to nomPersonnageDevine,
            "aRaison" to raisonDevination.isNotEmpty(),
            "longueurRaison" to raisonDevination.length,
            "niveauConfiance" to getNiveauConfiance(),
            "idJoueurCible" to idJoueurCible,
            "horodatage" to getHorodatageFormate()
        )
    }

    // Méthode pour exporter vers Map (sérialisation)
    fun exporterVersMap(): Map<String, Any?> {
        return mapOf(
            "personnageDevine" to nomPersonnageDevine,
            "estCorrect" to bonPersonnage,
            "raisonDevination" to raisonDevination.takeIf { it.isNotEmpty() },
            "niveauConfiance" to getNiveauConfiance(),
            "joueurSource" to getIdJoueurSource(),
            "joueurCible" to idJoueurCible,
            "horodatage" to getHorodatageFormate(),
            "idAction" to getIdAction(),
            "personnageComplet" to personnage?.exporterVersMap()
        )
    }

    // Extension pour Personnage (si pas déjà présente)
    private fun Personnage.exporterVersMap(): Map<String, Any> {
        return mapOf(
            "nom" to getNom(),
            "prenom" to getPrenom(),
            "photoUrl" to getPhotoUrl(),
            "attributs" to getAttributs()
        )
    }

    override fun toString(): String {
        val resultat = if (bonPersonnage) "CORRECT" else "INCORRECT"
        return "Deviner(personnage='$nomPersonnageDevine', resultat=$resultat, " +
                "source=${getIdJoueurSource()}, cible=$idJoueurCible, raison='$raisonDevination')"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Deviner) return false
        if (!super.equals(other)) return false

        return bonPersonnage == other.bonPersonnage &&
                idJoueurCible == other.idJoueurCible &&
                personnage == other.personnage &&
                nomPersonnageDevine == other.nomPersonnageDevine &&
                raisonDevination == other.raisonDevination
    }

    override fun hashCode(): Int {
        var result = super.hashCode()
        result = 31 * result + bonPersonnage.hashCode()
        result = 31 * result + idJoueurCible.hashCode()
        result = 31 * result + (personnage?.hashCode() ?: 0)
        result = 31 * result + nomPersonnageDevine.hashCode()
        result = 31 * result + raisonDevination.hashCode()
        return result
    }
}