package controleur

import javafx.application.Platform
import javafx.concurrent.Task
import javafx.event.ActionEvent
import javafx.event.EventHandler
import javafx.scene.Scene
import javafx.stage.Stage
import modele.ModelePartie
import vue.AccueilVue
import vue.PartieVue

class ControleurCreationPartie(vue : AccueilVue, model : ModelePartie, nouvScene : Scene, primaryStage : Stage, partievue : PartieVue) : EventHandler<ActionEvent> {
    private val vue : AccueilVue
    private val model : ModelePartie
    private val nouvScene : Scene
    private val primaryStage : Stage
    private val partievue : PartieVue

    init {
        this.vue = vue
        this.model = model
        this.nouvScene = nouvScene
        this.primaryStage = primaryStage
        this.partievue = partievue
    }

    override fun handle(event : ActionEvent){
        try {
            val idJoueur = model.joueur?.idJoueur?.id?.toInt() ?: throw IllegalStateException("Aucun joueur connecté")

            // Créer la partie
            model.idPartie = model.server.requeteCreationPartie(idJoueur, model.joueur?.idJoueur?.cle.toString())
            println("Partie créée avec l'ID: ${model.idPartie}")

            // Changer de scène (écran de chargement)
            primaryStage.scene = nouvScene

            // Initialiser la partie dans un thread séparé
            val task = object : Task<Void>() {
                override fun call(): Void? {
                    try {
                        // Attendre qu'un adversaire rejoigne la partie
                        println("En attente d'un adversaire...")
                        model.attenteAdversaire()
                        println("Adversaire trouvé !")

                        // Récupérer la grille du joueur
                        model.grillePersonnage = model.server.requeteGrilleJoueur(model.idPartie, idJoueur)

                        // Mettre à jour l'interface utilisateur sur le thread JavaFX
                        Platform.runLater {
                            partievue.creerGrille(model.grillePersonnage!!)
                            println("Grille créée pour le créateur de la partie")
                            println("État de la partie: ${model.server.requeteEtatPartie(model.idPartie)}")

                            // Optionnel: changer automatiquement vers la scène de jeu
                            // si vous voulez passer directement du chargement au jeu
                            // primaryStage.scene = partieScene
                        }

                    } catch (e: Exception) {
                        Platform.runLater {
                            println("Erreur lors de l'initialisation: ${e.message}")
                            // Gérer l'erreur (retour à l'accueil, message d'erreur, etc.)
                        }
                    }
                    return null
                }
            }

            Thread(task).start()

        } catch (e: IllegalStateException) {
            println(e.message)
        } catch (e: IllegalArgumentException) {
            println("Erreur: Veuillez d'abord créer un joueur")
            // Optionnel: afficher un message à l'utilisateur
        } catch (e: Exception) {
            println("Erreur inattendue: ${e.message}")
        }
    }
}