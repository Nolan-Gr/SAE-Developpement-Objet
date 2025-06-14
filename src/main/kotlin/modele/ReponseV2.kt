package modele

class ReponseV2 : ActionV2() {
    private var valeur: Boolean = false

    fun getValeur(): Boolean {
        return valeur
    }

    fun setValeur(valeur: Boolean) {
        this.valeur = valeur
    }
}