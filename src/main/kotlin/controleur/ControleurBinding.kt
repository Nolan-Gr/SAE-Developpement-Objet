package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import modele.ModelePartie
import vue.FinPartieVue

class ControleurBinding(vue : FinPartieVue, model : ModelePartie) {
    private val vue : FinPartieVue
    private val model : ModelePartie

    init {
        this.vue = vue
        this.model = model
    }

    fun BindModelVue(){

    }
}