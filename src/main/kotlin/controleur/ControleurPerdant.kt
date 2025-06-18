package controleur

import javafx.application.Platform
import javafx.scene.Scene
import javafx.stage.Stage
import modele.ModelePartie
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

        // Thread pour surveiller l'état de la partie
        thread(isDaemon = true) {
            surveillerFinPartie()
        }
    }

    private fun surveillerFinPartie() {
        while (true) {
            try {
                val etat = model.server.requeteEtatPartie(model.idPartie)

                // Vérifier si la partie est terminée
                if (etat.etape.name == "TERMINEE") {
                    println("Partie terminée détectée")

                    Platform.runLater {
                        primaryStage.scene = nouvScene
                    }
                    break // Sortir de la boucle
                }

                Thread.sleep(1000) // Vérifier chaque seconde

            } catch (e: Exception) {
                println("Erreur lors de la surveillance de la partie: ${e.message}")
                // Continuer la surveillance même en cas d'erreur
                Thread.sleep(2000)
            }
        }
    }
}