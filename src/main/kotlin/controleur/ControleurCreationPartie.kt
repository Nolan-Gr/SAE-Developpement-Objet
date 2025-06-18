package controleur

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

class ControleurCreationPartie(vue : AccueilVue, model : ModelePartie, chargementScene : Scene, partieScene : Scene, primaryStage : Stage, chargementVue : ChargementVue, partievue : PartieVue, nouvScene : Scene) : EventHandler<ActionEvent> {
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
            val idJoueur = model.joueur?.idJoueur?.id?.toInt() ?: throw IllegalStateException("Aucun joueur connecté")

            // Créer la partie
            model.idPartie = model.server.requeteCreationPartie(idJoueur, model.joueur?.idJoueur?.cle.toString())
            println("Partie créée avec l'ID: ${model.idPartie}")

            // Afficher l'ID de la partie dans la vue de chargement
            chargementVue.setID(model.idPartie)
            chargementVue.chargement = false // En attente d'un adversaire
            chargementVue.changerEtat()

            // Passer à la scène de chargement
            primaryStage.scene = chargementScene

            // Initialiser la partie dans un thread séparé
            val task = object : Task<Void>() {
                override fun call(): Void? {
                    try {
                        // Attendre qu'un adversaire rejoigne la partie
                        println("En attente d'un adversaire...")
                        model.attenteAdversaire()
                        println("Adversaire trouvé !")

                        // Changer l'état de chargement
                        Platform.runLater {
                            chargementVue.chargement = true
                            chargementVue.changerEtat()
                        }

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

                            println("Grille créée pour le créateur de la partie")
                            println("État de la partie: ${model.server.requeteEtatPartie(model.idPartie)}")

                            // Passer à la vue de partie pour la sélection
                            primaryStage.scene = partieScene
                        }

                    } catch (e: Exception) {
                        Platform.runLater {
                            println("Erreur lors de l'initialisation: ${e.message}")
                            // Vous pouvez ajouter un affichage d'erreur dans ChargementVue si nécessaire
                        }
                    }
                    return null
                }
            }

            Thread(task).start()

        } catch (e: IllegalStateException) {
            println(e.message)
            // Gérer l'erreur (rester sur la vue d'accueil ou afficher un message)
        } catch (e: IllegalArgumentException) {
            println("Erreur: Veuillez d'abord créer un joueur")
            // Gérer l'erreur
        } catch (e: Exception) {
            println("Erreur inattendue: ${e.message}")
            // Gérer l'erreur
        }
    }
}