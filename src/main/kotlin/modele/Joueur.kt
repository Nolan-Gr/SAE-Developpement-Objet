package modele

class Joueur(
    private var idJoueur: Int,
    private var nom: String,
    private var prenom: String,
    private var cleSecurisee: String = ""
) {

    private var personnageSecret: Personnage? = null

    // Constructeur sans paramètres
    constructor() : this(0, "", "", "")

    // Constructeur avec ID seulement (utile pour l'initialisation)
    constructor(id: Int) : this(id, "", "", "")

    fun selectionnerPersonnage(p: Personnage) {
        personnageSecret = p
    }

    fun getPersonnageSecret(): Personnage? {
        return personnageSecret
    }

    // Getters
    fun getIdJoueur(): Int = idJoueur
    fun getNom(): String = nom
    fun getPrenom(): String = prenom
    fun getCleSecurisee(): String = cleSecurisee

    // Setters
    fun setIdJoueur(nouveauId: Int) {
        idJoueur = nouveauId
    }

    fun setNom(nouveauNom: String) {
        nom = nouveauNom
    }

    fun setPrenom(nouveauPrenom: String) {
        prenom = nouveauPrenom
    }

    fun setCleSecurisee(nouvelleCle: String) {
        cleSecurisee = nouvelleCle
    }

    // Méthodes utiles
    fun getNomComplet(): String {
        return "$prenom $nom"
    }

    fun aSelectionnePersonnage(): Boolean {
        return personnageSecret != null
    }

    fun reinitialiserPersonnage() {
        personnageSecret = null
    }

    // Méthode pour vérifier si le joueur a deviné le bon personnage
    fun verifierDevination(personnageDevine: Personnage): Boolean {
        return personnageSecret?.equals(personnageDevine) == true
    }

    // Méthode pour vérifier si un personnage correspond au personnage secret par nom
    fun verifierDevinationParNom(nomPersonnage: String): Boolean {
        return personnageSecret?.getNom()?.equals(nomPersonnage, ignoreCase = true) == true
    }

    // Méthode pour obtenir des informations sur le personnage secret (sans le révéler complètement)
    fun getInfoPersonnageSecret(): String {
        return if (personnageSecret != null) {
            "Personnage sélectionné"
        } else {
            "Aucun personnage sélectionné"
        }
    }

    // Méthode pour valider l'identité du joueur avec la clé sécurisée
    fun validerIdentite(cleVerification: String): Boolean {
        return cleSecurisee.isNotEmpty() && cleSecurisee == cleVerification
    }

    // Méthode pour vérifier si le profil du joueur est complet
    fun estProfilComplet(): Boolean {
        return idJoueur > 0 &&
                nom.isNotBlank() &&
                prenom.isNotBlank() &&
                cleSecurisee.isNotEmpty()
    }

    // Méthode pour copier les informations d'un autre joueur (utile pour les mises à jour)
    fun copierDepuis(autreJoueur: Joueur) {
        this.nom = autreJoueur.nom
        this.prenom = autreJoueur.prenom
        this.cleSecurisee = autreJoueur.cleSecurisee
        // Note: on ne copie pas l'ID ni le personnage secret pour des raisons de sécurité
    }

    override fun toString(): String {
        return "Joueur(id=$idJoueur, nom='$nom', prenom='$prenom', personnageSecret=${if (personnageSecret != null) "sélectionné" else "non sélectionné"})"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Joueur) return false

        return idJoueur == other.idJoueur
    }

    override fun hashCode(): Int {
        return idJoueur.hashCode()
    }
}