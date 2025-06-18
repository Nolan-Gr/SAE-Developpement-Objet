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
import vue.ChargementVue
import vue.PartieVue

class ControleurRejoindrePartie(vue : AccueilVue, model : ModelePartie, chargementScene : Scene, partieScene : Scene, primaryStage : Stage, chargementVue : ChargementVue, partievue : PartieVue, nouvScene : Scene) : EventHandler<ActionEvent> {
    private val vue : AccueilVue
    private val model : ModelePartie
    private val chargementScene : Scene
    private val partieScene : Scene
    private val primaryStage : Stage
    private val chargementVue : ChargementVue
    private val partievue : PartieVue
    private val nouvScene : Scene

    init {
        this.vue = vue
        this.model = model
        this.chargementScene = chargementScene
        this.partieScene = partieScene
        this.primaryStage = primaryStage
        this.chargementVue = chargementVue
        this.partievue = partievue
        this.nouvScene = nouvScene
    }

    override fun handle(event : ActionEvent){
        try {
            val gameId = vue.gameIdField.text.toInt()
            val idJoueur = model.joueur?.idJoueur?.id?.toInt() ?: throw IllegalStateException("Aucun joueur connecté")

            // Vérifier que la partie existe
            if (!model.server.requeteListePartiesCreees().contains(gameId)) {
                // Afficher un message d'erreur à l'utilisateur
                println("Partie inexistante")
                // Vous pouvez ajouter un affichage d'erreur dans AccueilVue si nécessaire
                return
            }

            // Rejoindre la partie
            model.server.requeteRejoindrePartie(gameId, idJoueur, model.joueur?.idJoueur?.cle.toString())

            // IMPORTANT: Mettre à jour l'ID de partie dans le modèle
            model.idPartie = gameId

            // Afficher l'ID de la partie dans la vue de chargement
            chargementVue.setID(model.idPartie)
            chargementVue.chargement = true // Chargement de la partie
            chargementVue.changerEtat()

            // Passer à la scène de chargement
            primaryStage.scene = chargementScene

            // Initialiser la grille de jeu dans un thread séparé pour éviter de bloquer l'UI
            val task = object : Task<Void>() {
                override fun call(): Void? {
                    try {
                        // Récupérer la grille du joueur
                        model.grillePersonnage = model.server.requeteGrilleJoueur(model.idPartie, idJoueur)

                        // Mettre à jour l'interface utilisateur sur le thread JavaFX
                        Platform.runLater {
                            // Réinitialiser la sélection au cas où
                            partievue.resetSelection()

                            // Créer la grille avec mode sélection activé
                            partievue.creerGrille(model.grillePersonnage!!)

                            // Configurer le contrôleur de sélection
                            val controleurSelection = ControleurSelectionPersonnage(model, partievue, nouvScene, primaryStage)

                            println("Grille créée pour le joueur $idJoueur")
                            println("État de la partie: ${model.server.requeteEtatPartie(model.idPartie)}")

                            // Passer à la vue de partie pour la sélection
                            primaryStage.scene = partieScene
                        }

                    } catch (e: QuiEstCeException) {
                        Platform.runLater {
                            println("Erreur serveur: ${e.message}")
                            // Vous pouvez ajouter un affichage d'erreur dans ChargementVue si nécessaire
                        }
                    } catch (e: Exception) {
                        Platform.runLater {
                            println("Erreur inattendue: ${e.message}")
                            // Vous pouvez ajouter un affichage d'erreur dans ChargementVue si nécessaire
                        }
                    }
                    return null
                }
            }

            Thread(task).start()

        } catch (e: NumberFormatException) {
            println("ID de partie invalide")
            // Gérer l'erreur (afficher un message à l'utilisateur)
        } catch (e: IllegalStateException) {
            println(e.message)
            // Gérer l'erreur
        } catch (e: Exception) {
            println("Erreur inattendue: ${e.message}")
            // Gérer l'erreur
        }
    }
}