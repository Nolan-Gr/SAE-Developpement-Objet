package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import javafx.scene.Scene
import javafx.stage.Stage
import modele.ModelePartie
import vue.AccueilVue
import vue.FinPartieVue
import vue.PartieVue

class ControleurRetourMenu(vue : FinPartieVue, model : ModelePartie, nouvScene : Scene, chargementVue : AccueilVue, primaryStage : Stage) : EventHandler<ActionEvent> {
    private val vue : FinPartieVue
    private val model : ModelePartie
    private val nouvScene : Scene
    private val chargementVue : AccueilVue
    private val primaryStage : Stage

    init {
        this.vue = vue
        this.model = model
        this.nouvScene = nouvScene
        this.chargementVue = chargementVue
        this.primaryStage = primaryStage
    }

    override fun handle(event : ActionEvent){
        primaryStage.scene = nouvScene
    }
}