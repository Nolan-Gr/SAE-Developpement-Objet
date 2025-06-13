package modele

class Tour(
    private var idJoueurCourant: Int = 1,
    private val idJoueur1: Int = 1,
    private val idJoueur2: Int = 2
) {

    private var tourJoueur1: Boolean = true
    private var tourJoueur2: Boolean = false

    // Constructeur sans paramètres (joueurs 1 et 2 par défaut)
    constructor() : this(1, 1, 2)

    // Constructeur avec IDs de joueurs personnalisés
    constructor(idJ1: Int, idJ2: Int) : this(idJ1, idJ1, idJ2)

    init {
        // S'assurer que l'état initial est cohérent
        mettreAJourEtatTour()
    }

    // Getters
    fun getIdJoueurCourant(): Int = idJoueurCourant
    fun getIdJoueur1(): Int = idJoueur1
    fun getIdJoueur2(): Int = idJoueur2
    fun estTourJoueur1(): Boolean = tourJoueur1
    fun estTourJoueur2(): Boolean = tourJoueur2

    // Méthode pour changer de tour
    fun changerTour() {
        if (idJoueurCourant == idJoueur1) {
            idJoueurCourant = idJoueur2
        } else {
            idJoueurCourant = idJoueur1
        }
        mettreAJourEtatTour()
    }

    // Méthode pour définir le joueur courant
    fun setJoueurCourant(idJoueur: Int) {
        if (idJoueur == idJoueur1 || idJoueur == idJoueur2) {
            idJoueurCourant = idJoueur
            mettreAJourEtatTour()
        } else {
            throw IllegalArgumentException("ID de joueur invalide: $idJoueur. Doit être $idJoueur1 ou $idJoueur2")
        }
    }

    // Méthode pour obtenir l'ID de l'adversaire
    fun getIdJoueurAdversaire(): Int {
        return if (idJoueurCourant == idJoueur1) idJoueur2 else idJoueur1
    }

    // Méthode pour vérifier si c'est le tour d'un joueur spécifique
    fun estTourDuJoueur(idJoueur: Int): Boolean {
        return idJoueurCourant == idJoueur
    }

    // Méthode pour réinitialiser le tour (joueur 1 commence)
    fun reinitialiser() {
        idJoueurCourant = idJoueur1
        mettreAJourEtatTour()
    }

    // Méthode pour obtenir le numéro du tour (1 ou 2)
    fun getNumeroTour(): Int {
        return if (idJoueurCourant == idJoueur1) 1 else 2
    }

    // Méthode pour obtenir le nom du tour (pour l'affichage)
    fun getNomTour(): String {
        return "Tour du joueur ${getNumeroTour()}"
    }

    // Méthode privée pour maintenir la cohérence des booléens
    private fun mettreAJourEtatTour() {
        tourJoueur1 = (idJoueurCourant == idJoueur1)
        tourJoueur2 = (idJoueurCourant == idJoueur2)
    }

    // Méthode pour valider l'état du tour
    fun estEtatValide(): Boolean {
        return (tourJoueur1 && !tourJoueur2 && idJoueurCourant == idJoueur1) ||
                (!tourJoueur1 && tourJoueur2 && idJoueurCourant == idJoueur2)
    }

    // Méthode pour obtenir les statistiques du tour
    fun getStatistiques(): Map<String, Any> {
        return mapOf(
            "joueurCourant" to idJoueurCourant,
            "joueur1" to idJoueur1,
            "joueur2" to idJoueur2,
            "tourJoueur1" to tourJoueur1,
            "tourJoueur2" to tourJoueur2,
            "numeroTour" to getNumeroTour()
        )
    }

    // Méthode pour copier l'état d'un autre tour
    fun copierEtatDepuis(autreTour: Tour) {
        if (this.idJoueur1 == autreTour.idJoueur1 && this.idJoueur2 == autreTour.idJoueur2) {
            this.idJoueurCourant = autreTour.idJoueurCourant
            mettreAJourEtatTour()
        } else {
            throw IllegalArgumentException("Les IDs de joueurs ne correspondent pas")
        }
    }

    override fun toString(): String {
        return "Tour(joueurCourant=$idJoueurCourant, joueur1=$idJoueur1, joueur2=$idJoueur2, tourJ1=$tourJoueur1, tourJ2=$tourJoueur2)"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Tour) return false

        return idJoueurCourant == other.idJoueurCourant &&
                idJoueur1 == other.idJoueur1 &&
                idJoueur2 == other.idJoueur2 &&
                tourJoueur1 == other.tourJoueur1 &&
                tourJoueur2 == other.tourJoueur2
    }

    override fun hashCode(): Int {
        var result = idJoueurCourant.hashCode()
        result = 31 * result + idJoueur1.hashCode()
        result = 31 * result + idJoueur2.hashCode()
        result = 31 * result + tourJoueur1.hashCode()
        result = 31 * result + tourJoueur2.hashCode()
        return result
    }
}