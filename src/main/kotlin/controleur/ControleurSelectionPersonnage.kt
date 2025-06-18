package controleur

import javafx.application.Platform
import javafx.concurrent.Task
import javafx.scene.paint.Color
import modele.ModelePartie
import vue.PartieVue
import ControleurSelectionnerPerso
import javafx.scene.Scene
import javafx.stage.Stage

class ControleurSelectionPersonnage(
    private val model: ModelePartie,
    private val vue: PartieVue,
    nouvScene: Scene,
    primaryStage: Stage
) {

    private val nouvScene: Scene = nouvScene
    private val primaryStage: Stage = primaryStage
    private val controleurSync = ControleurSynchronisation(vue, model)

    init {
        vue.setControleurSelection { ligne, colonne ->

            model.choixPersonnage(ligne, colonne)
            vue.activerModeJeu()
            vue.updateStatus("Personnage sélectionné. Synchronisation...", Color.ORANGE)

            val syncTask = object : Task<Void>() {
                override fun call(): Void? {
                    try {
                        // Attendre que tous les joueurs aient sélectionné leur personnage
                        while (!model.verifierSelectionPersonnages()) {
                            Thread.sleep(1000)
                        }

                        // Récupérer les informations de la partie
                        val etat = model.server.requeteEtatPartie(model.idPartie)
                        val idAdversaire = if (etat.idJoueur1 == model.joueur?.idJoueur?.id)
                            etat.idJoueur2 else etat.idJoueur1

                        Platform.runLater {
                            try {
                                // Charger la grille de l'adversaire
                                val grilleAdversaire = model.server.requeteGrilleJoueur(model.idPartie, idAdversaire)
                                vue.creerGrille(grilleAdversaire)

                                // Configurer le contrôleur de grille
                                vue.fixeControlleurGrille(ControleurSelectionnerPerso(vue, model, nouvScene, primaryStage))

                                // Démarrer la surveillance des états
                                controleurSync.demarrerSurveillance()

                                // Vérifier l'état initial
                                val etatInitial = model.server.requeteEtatPartie(model.idPartie)
                                when (etatInitial.etape.name) {
                                    "ATTENTE_QUESTION" -> {
                                        if (etatInitial.idJoueurQuestionCourante == model.joueur?.idJoueur?.id) {
                                            vue.updateStatus("À vous de jouer! Posez une question.", Color.GREEN)
                                        } else {
                                            vue.updateStatus("En attente de l'adversaire...", Color.ORANGE)
                                        }
                                    }
                                    "ATTENTE_REPONSE" -> {
                                        if (etatInitial.idJoueurReponseCourante == model.joueur?.idJoueur?.id) {
                                            vue.updateStatus("À vous de jouer! Répondez à la question.", Color.GREEN)
                                        } else {
                                            vue.updateStatus("En attente de la réponse...", Color.ORANGE)
                                        }
                                    }
                                    "ATTENTE_REFLEXION" -> {
                                        if (etatInitial.idJoueurQuestionCourante == model.joueur?.idJoueur?.id) {
                                            vue.updateStatus("À vous de jouer! Devinez ou continuez.", Color.GREEN)
                                        } else {
                                            vue.updateStatus("En attente de l'adversaire...", Color.ORANGE)
                                        }
                                    }
                                    else -> {
                                        vue.updateStatus("Partie prête!", Color.GREEN)
                                    }
                                }

                            } catch (e: Exception) {
                                vue.updateStatus("Erreur lors du chargement: ${e.message}", Color.RED)
                                println("Erreur détaillée: ${e.printStackTrace()}")
                            }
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