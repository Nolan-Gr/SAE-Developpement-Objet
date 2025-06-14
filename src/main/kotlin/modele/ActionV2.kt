package modele

abstract class ActionV2(
    private var contenu: String = "",
    private var idJoueurSource: Int = 0,
    private var idJoueurDestination: Int = 0
) {
    fun estValide(): Boolean {
        return (idJoueurSource != idJoueurDestination && contenu != "")
    }

    fun getIDJoueurDest(): Int {
        return idJoueurDestination
    }

    fun getIDJoueurSource(): Int {
        return idJoueurSource
    }
}