import javafx.application.Platform
import javafx.event.EventHandler
import javafx.scene.Scene
import javafx.scene.image.ImageView
import javafx.scene.input.MouseButton
import javafx.scene.input.MouseEvent
import javafx.scene.layout.GridPane
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import javafx.stage.Stage
import modele.ModelePartie
import vue.PartieVue
import kotlin.concurrent.thread

class ControleurSelectionnerPerso(vue: PartieVue, model: ModelePartie, nouvScene: Scene, primaryStage: Stage) : EventHandler<MouseEvent> {
    private val vue: PartieVue
    private val model: ModelePartie
    private val nouvScene: Scene
    private val primaryStage: Stage

    init {
        this.vue = vue
        this.model = model
        this.nouvScene = nouvScene
        this.primaryStage = primaryStage
    }

    override fun handle(event: MouseEvent) {
        val idJoueur = model.joueur?.idJoueur?.id?.toInt() ?: 0
        val perso: VBox = event.source as VBox

        val rowIndex: Int = GridPane.getRowIndex(perso)
        val colIndex: Int = GridPane.getColumnIndex(perso)

        if (event.button == MouseButton.PRIMARY && model.server.requeteEtatPartie(model.idPartie).etape.name != "INITIALISATION") {
            // Gestion de la sélection/élimination des personnages (existant)
            val style = """
                -fx-background-color: rgba(255, 255, 255, 0.2);
                -fx-background-radius: 15;
                -fx-border-color: rgba(255, 255, 255, 0.3);
                -fx-border-radius: 15;
                -fx-border-width: 1;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);
            """
            val styleElim = """
                -fx-background-color: rgba(150, 150, 150, 0.8);
                -fx-background-radius: 15;
                -fx-border-color: rgba(255, 255, 255, 0.3);
                -fx-border-radius: 15;
                -fx-border-width: 1;
            """
            if (perso.style == styleElim) {
                perso.style = style
                perso.children[0].opacity = 1.0
            } else {
                perso.style = styleElim
                perso.children[0].opacity = 0.25
            }
        } else if (event.button == MouseButton.SECONDARY && model.server.requeteEtatPartie(model.idPartie).etape.name == "ATTENTE_REFLEXION") {
            try {
                // Tentative de devinette
                val correct = model.devinePersonnage(model.joueur, rowIndex, colIndex)

                if (correct) {
                    perso.style = """
                        -fx-background-color: rgba(0, 255, 0, 0.5);
                        -fx-background-radius: 15;
                        -fx-border-color: green;
                        -fx-border-radius: 15;
                        -fx-border-width: 2;
                    """
                    vue.updateStatus("Correct! Partie terminée.", Color.GREEN)

                    // La partie est maintenant terminée, pas besoin d'attendre
                    thread {
                        Thread.sleep(2000) // Petit délai pour que l'utilisateur voit le message
                        Platform.runLater {
                            primaryStage.scene = nouvScene
                        }
                    }
                } else {
                    // Mauvaise réponse
                    perso.style = """
                        -fx-background-color: rgba(150, 150, 150, 0.8);
                        -fx-background-radius: 15;
                        -fx-border-color: red;
                        -fx-border-radius: 15;
                        -fx-border-width: 2;
                    """
                    // Opacité réduite pour l'image seulement
                    (perso.children[0] as ImageView).opacity = 0.3

                    vue.updateStatus("Incorrect! Au tour de l'adversaire.", Color.RED)

                    // Désactiver nos boutons seulement
                    Platform.runLater {
                        vue.guessButton.isDisable = true
                        vue.neSaisPasButton.isDisable = true
                    }

                    thread {
                        var notreTour = false
                        while (!notreTour) {
                            Thread.sleep(1000)
                            val etat = model.server.requeteEtatPartie(model.idPartie)

                            // Vérifier si la partie est terminée (l'adversaire a peut-être gagné)
                            if (etat.etape.name == "TERMINEE") {
                                Platform.runLater {
                                    primaryStage.scene = nouvScene
                                }
                                return@thread
                            }

                            notreTour = etat.idJoueurQuestionCourante == model.joueur?.idJoueur?.id

                            if (notreTour) {
                                Platform.runLater {
                                    vue.guessButton.isDisable = false
                                    vue.neSaisPasButton.isDisable = false
                                    vue.updateStatus("À vous de jouer!", Color.GREEN)
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                println("Erreur lors de la tentative de devinette: ${e.message}")
                vue.updateStatus("Erreur: ${e.message}", Color.RED)
            }
        }

        // Vérification supplémentaire de l'état de la partie
        thread {
            val etat = model.server.requeteEtatPartie(model.idPartie)
            if (etat.etape.name == "TERMINEE") {
                Platform.runLater {
                    primaryStage.scene = nouvScene
                }
            }
        }
    }
}