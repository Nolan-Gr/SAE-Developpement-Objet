package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import javafx.scene.Scene
import javafx.stage.Stage
import modele.ModelePartie
import vue.AccueilVue

class ControleurRejoindrePartie(vue : AccueilVue, model : ModelePartie, nouvScene : Scene, primaryStage : Stage) : EventHandler<ActionEvent> {
    private val vue : AccueilVue
    private val model : ModelePartie
    private val nouvScene : Scene
    private val primaryStage : Stage

    init {
        this.vue = vue
        this.model = model
        this.nouvScene = nouvScene
        this.primaryStage = primaryStage
    }

    override fun handle(event : ActionEvent){
        if (model.server.requeteListeParties().contains(vue.gameIdField.text.toInt())) {
            model.idPartie = vue.gameIdField.text.toInt()
            primaryStage.scene = nouvScene
            print(model.idPartie)
        }
    }
}