package modele

class ModelePartie(
    private val idPartie: Int = 0,
    private val joueur1: Joueur = Joueur(1),
    private val joueur2: Joueur = Joueur(2)
) {

    private var grille: GrillePersonnage = GrillePersonnage()
    private var historiqueQuestions: MutableList<Question> = mutableListOf()
    private var historiqueReponses: MutableList<Reponse> = mutableListOf()
    private var historiqueDevinations: MutableList<Deviner> = mutableListOf()
    private var tour: Tour = Tour(joueur1.getIdJoueur(), joueur2.getIdJoueur())
    private var partieTerminee: Boolean = false
    private var gagnant: Joueur? = null
    private var raisonFin: String = ""

    constructor() : this(0, Joueur(1), Joueur(2))

    constructor(idPartie: Int) : this(idPartie, Joueur(1), Joueur(2))

    fun getIdPartie(): Int = idPartie
    fun getJoueur1(): Joueur = joueur1
    fun getJoueur2(): Joueur = joueur2
    fun getGrille(): GrillePersonnage = grille
    fun getHistoriqueQuestions(): List<Question> = historiqueQuestions.toList()
    fun getHistoriqueReponses(): List<Reponse> = historiqueReponses.toList()
    fun getHistoriqueDevinations(): List<Deviner> = historiqueDevinations.toList()
    fun getTour(): Tour = tour
    fun estPartieTerminee(): Boolean = partieTerminee
    fun getGagnant(): Joueur? = gagnant
    fun getRaisonFin(): String = raisonFin

    // Setters
    fun setGrille(nouvelleGrille: GrillePersonnage) {
        grille = nouvelleGrille
    }

    fun setPersonnages(personnages: List<Personnage>) {
        grille.setPersonnages(personnages)
    }

    // Méthode principale pour poser une question
    fun poserQuestion(joueur: Joueur, question: String): Reponse? {
        if (partieTerminee) {
            println("La partie est terminée, impossible de poser une question")
            return null
        }

        if (!tour.estTourDuJoueur(joueur.getIdJoueur())) {
            println("Ce n'est pas le tour du joueur ${joueur.getIdJoueur()}")
            return null
        }

        // Créer l'objet Question
        val questionObj = Question(
            texte = question,
            idSource = joueur.getIdJoueur(),
            idDest = tour.getIdJoueurAdversaire()
        )

        if (!questionObj.estValideQuestion()) {
            println("Question invalide: $question")
            return null
        }

        // Ajouter à l'historique
        historiqueQuestions.add(questionObj)

        // Obtenir l'adversaire
        val adversaire = if (joueur.getIdJoueur() == joueur1.getIdJoueur()) joueur2 else joueur1

        // Générer la réponse automatiquement basée sur le personnage secret de l'adversaire
        val reponse = genererReponseAutomatique(questionObj, adversaire)

        if (reponse != null) {
            historiqueReponses.add(reponse)

            // Exécuter les actions
            questionObj.executer()
            reponse.executer()

            // Appliquer le filtre à la grille du joueur qui a posé la question
            appliquerFiltreQuestion(questionObj, reponse, joueur)

            // Changer de tour après une question réussie
            changerTour()
        }

        return reponse
    }

    // Méthode pour deviner un personnage
    fun devinerPersonnage(joueur: Joueur, nom: String): Boolean {
        if (partieTerminee) {
            println("La partie est terminée, impossible de deviner")
            return false
        }

        if (!tour.estTourDuJoueur(joueur.getIdJoueur())) {
            println("Ce n'est pas le tour du joueur ${joueur.getIdJoueur()}")
            return false
        }

        // Créer l'objet Deviner
        val devination = Deviner(
            nomPersonnage = nom,
            idSource = joueur.getIdJoueur(),
            idDest = tour.getIdJoueurAdversaire()
        )

        // Obtenir l'adversaire
        val adversaire = if (joueur.getIdJoueur() == joueur1.getIdJoueur()) joueur2 else joueur1

        // Vérifier la devination
        val estCorrect = devination.verifierContre(adversaire)

        if (estCorrect) {
            // Victoire !
            terminerPartie(joueur, "Devination correcte: $nom")
            println("🎉 Victoire ! ${joueur.getNomComplet()} a deviné le personnage: $nom")
        } else {
            // Devination incorrecte - le joueur perd son tour (ou perd la partie selon les règles)
            println("❌ Devination incorrecte: $nom n'est pas le personnage secret")

            // Dans certaines variantes, une mauvaise devination fait perdre la partie
            // Ici on va juste changer de tour
            changerTour()
        }

        // Ajouter à l'historique
        historiqueDevinations.add(devination)
        devination.executer()

        return estCorrect
    }

    // Méthode pour obtenir les personnages visibles
    fun getPersonnagesVisibles(): List<Personnage> {
        return grille.getPersonnagesVisibles()
    }

    // Méthode pour changer de tour
    fun changerTour() {
        if (!partieTerminee) {
            tour.changerTour()
            println("Changement de tour - Tour du joueur ${tour.getIdJoueurCourant()}")
        }
    }

    // Méthode pour vérifier si la partie est terminée
    fun estTerminee(): Boolean {
        return partieTerminee
    }

    // Méthode privée pour générer une réponse automatique
    private fun genererReponseAutomatique(question: Question, adversaire: Joueur): Reponse? {
        val personnageSecret = adversaire.getPersonnageSecret()
        if (personnageSecret == null) {
            println("L'adversaire n'a pas de personnage secret défini")
            return null
        }

        // Appliquer le filtre de la question sur le personnage secret
        val personnagesCorrespondants = question.appliquerFiltre(listOf(personnageSecret))
        val reponseVrai = personnagesCorrespondants.isNotEmpty()

        return Reponse(
            estVrai = reponseVrai,
            question = question,
            justification = "Réponse automatique basée sur le personnage secret"
        )
    }

    // Méthode privée pour appliquer le filtre d'une question/réponse
    private fun appliquerFiltreQuestion(question: Question, reponse: Reponse, joueurQuiPose: Joueur) {
        // Cette méthode pourrait être utilisée pour mettre à jour l'état de la grille
        // du joueur qui pose la question, mais comme la grille est partagée,
        // on va juste logger l'information
        val personnagesRestants = reponse.appliquerReponse(grille.getPersonnagesVisibles())
        println("Après la question/réponse, ${personnagesRestants.size} personnages restent possibles")
    }

    // Méthode pour terminer la partie
    private fun terminerPartie(gagnant: Joueur, raison: String) {
        this.partieTerminee = true
        this.gagnant = gagnant
        this.raisonFin = raison
        println("🏁 Partie terminée ! Gagnant: ${gagnant.getNomComplet()} - Raison: $raison")
    }

    // Méthode pour initialiser la partie
    fun initialiserPartie(personnages: List<Personnage>) {
        if (personnages.isEmpty()) {
            throw IllegalArgumentException("La liste des personnages ne peut pas être vide")
        }

        // Initialiser la grille
        grille.setPersonnages(personnages)

        // Chaque joueur sélectionne aléatoirement un personnage secret
        if (!joueur1.aSelectionnePersonnage()) {
            joueur1.selectionnerPersonnage(personnages.random())
        }
        if (!joueur2.aSelectionnePersonnage()) {
            joueur2.selectionnerPersonnage(personnages.random())
        }

        // Réinitialiser l'état de la partie
        partieTerminee = false
        gagnant = null
        raisonFin = ""
        tour.reinitialiser()

        println("Partie initialisée avec ${personnages.size} personnages")
        println("Joueur 1 (${joueur1.getNomComplet()}) - Personnage secret sélectionné")
        println("Joueur 2 (${joueur2.getNomComplet()}) - Personnage secret sélectionné")
    }

    // Méthode pour redémarrer la partie
    fun redemarrerPartie() {
        historiqueQuestions.clear()
        historiqueReponses.clear()
        historiqueDevinations.clear()
        grille.reinitialiserMasques()
        partieTerminee = false
        gagnant = null
        raisonFin = ""
        tour.reinitialiser()

        // Réinitialiser les personnages secrets
        joueur1.reinitialiserPersonnage()
        joueur2.reinitialiserPersonnage()

        // Resélectionner des personnages si la grille a des personnages
        if (grille.getNombrePersonnagesTotal() > 0) {
            val personnages = grille.getTousPersonnages()
            joueur1.selectionnerPersonnage(personnages.random())
            joueur2.selectionnerPersonnage(personnages.random())
        }

        println("Partie redémarrée")
    }

    // Méthode pour obtenir le joueur courant
    fun getJoueurCourant(): Joueur {
        return if (tour.getIdJoueurCourant() == joueur1.getIdJoueur()) joueur1 else joueur2
    }

    // Méthode pour obtenir l'adversaire du joueur courant
    fun getJoueurAdversaire(): Joueur {
        return if (tour.getIdJoueurCourant() == joueur1.getIdJoueur()) joueur2 else joueur1
    }

    // Méthode pour obtenir un joueur par son ID
    fun getJoueurParId(idJoueur: Int): Joueur? {
        return when (idJoueur) {
            joueur1.getIdJoueur() -> joueur1
            joueur2.getIdJoueur() -> joueur2
            else -> null
        }
    }

    // Méthode pour obtenir les statistiques de la partie
    fun getStatistiquesPartie(): Map<String, Any> {
        return mapOf(
            "idPartie" to idPartie,
            "estTerminee" to partieTerminee,
            "gagnant" to (gagnant?.getNomComplet() ?: "Aucun"),
            "raisonFin" to raisonFin,
            "nombreQuestions" to historiqueQuestions.size,
            "nombreReponses" to historiqueReponses.size,
            "nombreDevinations" to historiqueDevinations.size,
            "joueurCourant" to tour.getIdJoueurCourant(),
            "personnagesRestants" to grille.getNombrePersonnagesVisibles(),
            "personnagesTotal" to grille.getNombrePersonnagesTotal()
        )
    }

    // Méthode pour obtenir l'historique complet des actions
    fun getHistoriqueComplet(): List<Action> {
        val historique = mutableListOf<Action>()
        historique.addAll(historiqueQuestions)
        historique.addAll(historiqueReponses)
        historique.addAll(historiqueDevinations)

        // Trier par horodatage
        return historique.sortedBy { it.getHorodatage() }
    }

    // Méthode pour valider l'état de la partie
    fun estEtatValide(): Boolean {
        return joueur1.aSelectionnePersonnage() &&
                joueur2.aSelectionnePersonnage() &&
                grille.getNombrePersonnagesTotal() > 0 &&
                tour.estEtatValide()
    }

    // Méthode pour obtenir un résumé de la partie
    fun getResumePartie(): String {
        return buildString {
            append("=== RÉSUMÉ DE LA PARTIE $idPartie ===\n")
            append("Joueur 1: ${joueur1.getNomComplet()}\n")
            append("Joueur 2: ${joueur2.getNomComplet()}\n")
            append("Statut: ${if (partieTerminee) "Terminée" else "En cours"}\n")

            if (partieTerminee && gagnant != null) {
                append("Gagnant: ${gagnant!!.getNomComplet()}\n")
                append("Raison: $raisonFin\n")
            } else {
                append("Tour actuel: Joueur ${tour.getNumeroTour()}\n")
            }

            append("Questions posées: ${historiqueQuestions.size}\n")
            append("Devinations tentées: ${historiqueDevinations.size}\n")
            append("Personnages restants: ${grille.getNombrePersonnagesVisibles()}/${grille.getNombrePersonnagesTotal()}\n")
        }
    }

    // Méthode pour exporter la partie (sérialisation)
    fun exporterPartie(): Map<String, Any> {
        return mapOf(
            "idPartie" to idPartie,
            "joueur1" to mapOf(
                "id" to joueur1.getIdJoueur(),
                "nom" to joueur1.getNom(),
                "prenom" to joueur1.getPrenom()
            ),
            "joueur2" to mapOf(
                "id" to joueur2.getIdJoueur(),
                "nom" to joueur2.getNom(),
                "prenom" to joueur2.getPrenom()
            ),
            "partieTerminee" to partieTerminee,
            "gagnant" to (gagnant?.getIdJoueur() ?: -1), // Correction ici : utiliser -1 au lieu de null
            "raisonFin" to raisonFin,
            "tourCourant" to tour.getIdJoueurCourant(),
            "statistiques" to getStatistiquesPartie(),
            "historiqueQuestions" to historiqueQuestions.map { it.getTexte() },
            "historiqueDevinations" to historiqueDevinations.map {
                mapOf(
                    "personnage" to it.getNomPersonnageDevine(),
                    "correct" to it.getBonPersonnage(),
                    "joueur" to it.getIdJoueurSource()
                )
            }
        )
    }

    override fun toString(): String {
        return "ModelePartie(id=$idPartie, joueurs=[${joueur1.getNomComplet()}, ${joueur2.getNomComplet()}], " +
                "terminee=$partieTerminee, questions=${historiqueQuestions.size}, " +
                "personnages=${grille.getNombrePersonnagesTotal()})"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ModelePartie) return false
        return idPartie == other.idPartie
    }

    override fun hashCode(): Int {
        return idPartie.hashCode()
    }
}