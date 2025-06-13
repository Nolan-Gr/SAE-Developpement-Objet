package modele

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

abstract class Action(
    private var contenu: String = "",
    private var idJoueurSource: Int = 0,
    private var idJoueurDestination: Int = 0
) {

    // Horodatage de l'action
    private val horodatage: LocalDateTime = LocalDateTime.now()

    // ID unique pour chaque action
    private val idAction: String = genererIdUnique()

    // Constructeur sans paramètres
    constructor() : this("", 0, 0)

    // Constructeur avec contenu seulement
    constructor(contenu: String) : this(contenu, 0, 0)

    // Getters
    fun getContenu(): String = contenu
    fun getIdJoueurSource(): Int = idJoueurSource
    fun getIdJoueurDestination(): Int = idJoueurDestination
    fun getHorodatage(): LocalDateTime = horodatage
    fun getIdAction(): String = idAction

    // Setters
    fun setContenu(nouveauContenu: String) {
        contenu = nouveauContenu
    }

    fun setIdJoueurSource(nouvelId: Int) {
        idJoueurSource = nouvelId
    }

    fun setIdJoueurDestination(nouvelId: Int) {
        idJoueurDestination = nouvelId
    }

    // Méthodes utiles
    fun getHorodatageFormate(): String {
        return horodatage.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))
    }

    fun estValide(): Boolean {
        return contenu.isNotBlank() &&
                idJoueurSource > 0 &&
                idJoueurDestination > 0 &&
                idJoueurSource != idJoueurDestination
    }

    fun estEntreSortie(): Boolean {
        return idJoueurSource != idJoueurDestination
    }

    fun concerne(idJoueur: Int): Boolean {
        return idJoueurSource == idJoueur || idJoueurDestination == idJoueur
    }

    fun estEmisePar(idJoueur: Int): Boolean {
        return idJoueurSource == idJoueur
    }

    fun estDestineeA(idJoueur: Int): Boolean {
        return idJoueurDestination == idJoueur
    }

    // Méthode abstraite que les classes filles devront implémenter
    abstract fun executer(): Boolean

    // Méthode abstraite pour obtenir le type d'action
    abstract fun getTypeAction(): String

    // Méthode pour obtenir un résumé de l'action
    open fun getResume(): String {
        return "${getTypeAction()}: $contenu (${getIdJoueurSource()} -> ${getIdJoueurDestination()})"
    }

    // Méthode pour obtenir des détails complets
    fun getDetails(): Map<String, Any> {
        return mapOf(
            "id" to idAction,
            "type" to getTypeAction(),
            "contenu" to contenu,
            "joueurSource" to idJoueurSource,
            "joueurDestination" to idJoueurDestination,
            "horodatage" to getHorodatageFormate(),
            "valide" to estValide()
        )
    }

    // Méthode pour copier les propriétés de base d'une autre action
    protected fun copierProprietesBase(autreAction: Action) {
        this.contenu = autreAction.contenu
        this.idJoueurSource = autreAction.idJoueurSource
        this.idJoueurDestination = autreAction.idJoueurDestination
    }

    // Méthode pour valider les IDs de joueurs
    protected fun validerIds(): Boolean {
        return idJoueurSource > 0 &&
                idJoueurDestination > 0 &&
                idJoueurSource != idJoueurDestination
    }

    // Méthode pour valider le contenu
    protected fun validerContenu(): Boolean {
        return contenu.isNotBlank() && contenu.length <= 500 // Limite raisonnable
    }

    // Méthode statique pour générer un ID unique
    private fun genererIdUnique(): String {
        return "${System.currentTimeMillis()}_${(Math.random() * 1000).toInt()}"
    }

    // Méthode pour comparer les horodatages
    fun estPlusRecenteQue(autreAction: Action): Boolean {
        return this.horodatage.isAfter(autreAction.horodatage)
    }

    fun estPlusAncienneQue(autreAction: Action): Boolean {
        return this.horodatage.isBefore(autreAction.horodatage)
    }

    override fun toString(): String {
        return "${getTypeAction()}(id=$idAction, contenu='$contenu', source=$idJoueurSource, dest=$idJoueurDestination, time=${getHorodatageFormate()})"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Action) return false

        return idAction == other.idAction
    }

    override fun hashCode(): Int {
        return idAction.hashCode()
    }
}