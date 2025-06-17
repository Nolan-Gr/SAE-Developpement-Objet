package controleur

import info.but1.sae2025.exceptions.QuiEstCeException
import javafx.application.Platform
import javafx.concurrent.Task
import javafx.event.ActionEvent
import javafx.event.EventHandler
import javafx.scene.Scene
import javafx.stage.Stage
import modele.ModelePartie
import vue.AccueilVue
import vue.PartieVue

class ControleurRejoindrePartie(vue : AccueilVue, model : ModelePartie, nouvScene : Scene, primaryStage : Stage, partievue : PartieVue) : EventHandler<ActionEvent> {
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
            val gameId = vue.gameIdField.text.toInt()
            val idJoueur = model.joueur?.idJoueur?.id?.toInt() ?: throw IllegalStateException("Aucun joueur connecté")

            // Vérifier que la partie existe
            if (!model.server.requeteListePartiesCreees().contains(gameId)) {
                // Afficher un message d'erreur à l'utilisateur
                println("Partie inexistante")
                return
            }

            // Rejoindre la partie
            model.server.requeteRejoindrePartie(gameId, idJoueur, model.joueur?.idJoueur?.cle.toString())

            // IMPORTANT: Mettre à jour l'ID de partie dans le modèle
            model.idPartie = gameId

            // Changer de scène
            primaryStage.scene = nouvScene

            // Initialiser la grille de jeu dans un thread séparé pour éviter de bloquer l'UI
            val task = object : Task<Void>() {
                override fun call(): Void? {
                    try {
                        // Attendre que l'adversaire soit prêt (si nécessaire)
                        model.attenteAdversaire()

                        // Récupérer la grille du joueur
                        model.grillePersonnage = model.server.requeteGrilleJoueur(model.idPartie, idJoueur)

                        // Mettre à jour l'interface utilisateur sur le thread JavaFX
                        Platform.runLater {
                            partievue.creerGrille(model.grillePersonnage!!)
                            println("Grille créée pour le joueur $idJoueur")
                            println("État de la partie: ${model.server.requeteEtatPartie(model.idPartie)}")
                        }

                    } catch (e: QuiEstCeException) {
                        Platform.runLater {
                            println("Erreur serveur: ${e.message}")
                            // Retourner à l'écran d'accueil en cas d'erreur
                            // primaryStage.scene = sceneAccueil
                        }
                    }
                    return null
                }
            }

            Thread(task).start()

        } catch (e: NumberFormatException) {
            println("ID de partie invalide")
        } catch (e: IllegalStateException) {
            println(e.message)
        } catch (e: Exception) {
            println("Erreur inattendue: ${e.message}")
        }
    }
}