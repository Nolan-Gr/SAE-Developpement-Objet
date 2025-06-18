package controleur

import javafx.application.Platform
import javafx.scene.Scene
import javafx.stage.Stage
import modele.ModelePartie
import vue.AccueilVue
import vue.ChargementVue
import vue.PartieVue
import kotlin.concurrent.thread

class ControleurPerdant(vue : PartieVue, model : ModelePartie, nouvScene : Scene, primaryStage : Stage) {
    private val vue : PartieVue
    private val model : ModelePartie
    private val nouvScene : Scene
    private val primaryStage : Stage

    init {
        this.vue = vue
        this.model = model
        this.nouvScene = nouvScene
        this.primaryStage = primaryStage
        thread(isDaemon = true) {
            model.attendre("TERMINEE")
            println("thread entré")

            Platform.runLater {
                primaryStage.scene = nouvScene
            }
        }
    }
}