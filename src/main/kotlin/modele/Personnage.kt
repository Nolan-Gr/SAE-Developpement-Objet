package modele

class Personnage(
    private var nom: String,
    private var prenom: String,
    private var photoUrl: String,
    private var attributs: Map<String, Boolean> = emptyMap()
) {

    constructor() : this("", "", "", emptyMap())

    fun Attribut(cle: String): Boolean {
        return attributs[cle] ?: false
    }

    // Getters pour accéder aux propriétés privées si nécessaire
    fun getNom(): String = nom
    fun getPrenom(): String = prenom
    fun getPhotoUrl(): String = photoUrl
    fun getAttributs(): Map<String, Boolean> = attributs.toMap()

    fun setNom(nouveauNom: String) {
        nom = nouveauNom
    }

    fun setPrenom(nouveauPrenom: String) {
        prenom = nouveauPrenom
    }

    fun setPhotoUrl(nouvelleUrl: String) {
        photoUrl = nouvelleUrl
    }

    fun setAttributs(nouveauxAttributs: Map<String, Boolean>) {
        attributs = nouveauxAttributs.toMap()
    }

    fun setAttribut(cle: String, valeur: Boolean) {
        attributs = attributs.toMutableMap().apply {
            this[cle] = valeur
        }
    }

    override fun toString(): String {
        return "Personnage(nom='$nom', prenom='$prenom', photoUrl='$photoUrl', attributs=$attributs)"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Personnage) return false

        return nom == other.nom &&
                prenom == other.prenom &&
                photoUrl == other.photoUrl &&
                attributs == other.attributs
    }

    override fun hashCode(): Int {
        var result = nom.hashCode()
        result = 31 * result + prenom.hashCode()
        result = 31 * result + photoUrl.hashCode()
        result = 31 * result + attributs.hashCode()
        return result
    }
}