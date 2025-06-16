package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import modele.ModelePartie
import vue.FinPartieVue

class ControleurBoutonMenu(vue : FinPartieVue, model : ModelePartie) : EventHandler<ActionEvent> {
    private val vue : FinPartieVue
    private val model : ModelePartie

    init {
        this.vue = vue
        this.model = model
    }

    override fun handle(event : ActionEvent){

    }
}