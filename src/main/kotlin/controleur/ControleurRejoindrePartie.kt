package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import javafx.scene.Scene
import javafx.stage.Stage
import modele.ModelePartie
import vue.AccueilVue

class ControleurRejoindrePartie(vue : AccueilVue, model : ModelePartie) : EventHandler<ActionEvent> {
    private val vue : AccueilVue
    private val model : ModelePartie

    init {
        this.vue = vue
        this.model = model
    }

    override fun handle(event : ActionEvent){
        if (model.server.requeteListeParties().contains(vue.gameIdField.text.toInt())) {
            model.idPartie = vue.gameIdField.text.toInt()
            print(model.idPartie)
        }
    }
}