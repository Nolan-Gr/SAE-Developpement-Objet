package controleur

import dimensionx
import dimensiony
import javafx.event.ActionEvent
import javafx.event.EventHandler
import javafx.scene.Scene
import javafx.stage.Stage
import modele.ModelePartie
import vue.AccueilVue
import vue.ChargementVue
import vue.FinPartieVue

class ControleurRejoindrePartie(vue : AccueilVue, model : ModelePartie, nouvScene : Scene, primaryStage : Stage) : EventHandler<ActionEvent> {
    private val vue : AccueilVue
    private val model : ModelePartie
    private val nouvScene : Scene
    private val primaryStage : Stage
    var scene : Scene? = null

    init {
        this.vue = vue
        this.model = model
        this.nouvScene = nouvScene
        this.primaryStage = primaryStage
    }

    override fun handle(event : ActionEvent){
        primaryStage.scene = nouvScene
    }
}