package controleur

import dimensionx
import dimensiony
import javafx.event.ActionEvent
import javafx.event.EventHandler
import javafx.scene.Scene
import javafx.stage.Stage
import modele.ModelePartie
import vue.AccueilVue
import vue.FinPartieVue

class ControleurRejoindrePartie(vue : AccueilVue, model : ModelePartie, nouvVue : FinPartieVue, primaryStage : Stage) : EventHandler<ActionEvent> {
    private val vue : AccueilVue
    private val model : ModelePartie
    private val nouvVue : FinPartieVue
    private val primaryStage : Stage

    init {
        this.vue = vue
        this.model = model
        this.nouvVue = nouvVue
        this.primaryStage = primaryStage
    }

    override fun handle(event : ActionEvent){
        val nouvscene = Scene(nouvVue,dimensionx,dimensiony)
        primaryStage.scene = nouvscene
    }
}