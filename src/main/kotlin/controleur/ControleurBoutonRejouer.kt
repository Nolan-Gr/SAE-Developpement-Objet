package controleur

import modele.ModelePartie
import vue.FinPartieVue

class ControleurBoutonRejouer(vue : FinPartieVue, model : ModelePartie) {
    private val vue : FinPartieVue
    private val model : ModelePartie

    init {
        this.vue = vue
        this.model = model
    }
}