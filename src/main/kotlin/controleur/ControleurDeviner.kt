package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import javafx.scene.Scene
import javafx.scene.paint.Color
import javafx.stage.Stage
import modele.ModelePartie
import vue.FinPartieVue
import vue.PartieVue

class ControleurDeviner(vue : PartieVue, model : ModelePartie, nouvScene : Scene, chargementVue : FinPartieVue, primaryStage : Stage) : EventHandler<ActionEvent> {
    private val vue : PartieVue
    private val model : ModelePartie
    private val nouvScene : Scene
    private val chargementVue : FinPartieVue
    private val primaryStage : Stage

    init {
        this.vue = vue
        this.model = model
        this.nouvScene = nouvScene
        this.chargementVue = chargementVue
        this.primaryStage = primaryStage
    }

    override fun handle(event : ActionEvent) {
        // Activer le mode devinette
        vue.updateStatus("Cliquez droit sur un personnage pour deviner", Color.PURPLE)
        vue.guessButton.isDisable = true
        vue.neSaisPasButton.isDisable = true
    }
}