package controleur

import javafx.application.Platform
import javafx.concurrent.Task
import javafx.scene.paint.Color
import modele.ModelePartie
import vue.PartieVue
import ControleurSelectionnerPerso
import javafx.scene.Scene
import javafx.stage.Stage

class ControleurSelectionPersonnage(private val model: ModelePartie, private val vue: PartieVue, nouvScene : Scene, primaryStage : Stage) {

    private val nouvScene : Scene
    private val primaryStage : Stage

    init {
        this.nouvScene = nouvScene
        this.primaryStage = primaryStage
        vue.setControleurSelection { ligne, colonne ->
            // 1. Enregistrer le choix du personnage
            model.choixPersonnage(ligne, colonne)

            // 2. Mettre à jour la vue
            vue.activerModeJeu()
            vue.updateStatus("Personnage sélectionné. Synchronisation...", Color.ORANGE)

            // 3. Lancer la synchronisation
            val syncTask = object : Task<Void>() {
                override fun call(): Void? {
                    try {
                        // Attendre que les deux joueurs aient sélectionné
                        while (!model.verifierSelectionPersonnages()) {
                            Thread.sleep(1000)
                        }

                        // Récupérer l'ID de l'adversaire
                        val etat = model.server.requeteEtatPartie(model.idPartie)
                        val idAdversaire = if (etat.idJoueur1 == model.joueur?.idJoueur?.id)
                            etat.idJoueur2 else etat.idJoueur1

                        // Échanger les grilles
                        Platform.runLater {
                            // Récupérer et afficher la grille de l'adversaire
                            val grilleAdversaire = model.server.requeteGrilleJoueur(model.idPartie, idAdversaire)
                            vue.creerGrille(grilleAdversaire)

                            // Déterminer qui commence
                            val monTour = etat.idJoueurQuestionCourante == model.joueur?.idJoueur?.id
                            val message = if (monTour) "À vous de jouer!" else "Attente adversaire..."
                            vue.updateStatus(message, if (monTour) Color.GREEN else Color.ORANGE)
                            vue.fixeControlleurGrille(ControleurSelectionnerPerso(vue, model,nouvScene,primaryStage))
                        }

                    } catch (e: Exception) {
                        Platform.runLater {
                            vue.updateStatus("Erreur: ${e.message}", Color.RED)
                        }
                    }
                    return null
                }
            }

            Thread(syncTask).start()
        }
    }
}