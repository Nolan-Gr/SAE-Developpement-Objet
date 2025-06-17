package controleur

import javafx.application.Platform
import javafx.concurrent.Task
import modele.ModelePartie
import vue.PartieVue

class ControleurSelectionPersonnage(
    private val model: ModelePartie,
    private val partieVue: PartieVue
) {

    init {
        // Configurer le contrôleur dans la vue
        partieVue.setControleurSelection { ligne, colonne ->
            selectionnerPersonnage(ligne, colonne)
        }
    }

    private fun selectionnerPersonnage(ligne: Int, colonne: Int) {
        try {
            // Envoyer la sélection au serveur
            model.choixPersonnage(ligne, colonne)
            println("Personnage sélectionné aux coordonnées ($ligne, $colonne)")

            // Afficher que nous attendons l'adversaire
            partieVue.afficherAttenteAdversaire()

            // Démarrer l'attente de l'adversaire dans un thread séparé
            attendreSelectionAdversaire()

        } catch (e: Exception) {
            println("Erreur lors de la sélection du personnage: ${e.message}")
            Platform.runLater {
                partieVue.updateStatus("Erreur lors de la sélection", javafx.scene.paint.Color.RED)
            }
        }
    }

    private fun attendreSelectionAdversaire() {
        val task = object : Task<Void>() {
            override fun call(): Void? {
                try {
                    // Attendre que l'adversaire sélectionne son personnage
                    model.attentePersoAdversaire()

                    // Mettre à jour l'interface sur le thread JavaFX
                    Platform.runLater {
                        partieVue.activerModeJeu()
                        partieVue.updateStatus("Les deux joueurs ont sélectionné leur personnage. Que la partie commence !", javafx.scene.paint.Color.GREEN)
                        println("Les deux joueurs ont sélectionné leur personnage")

                        // Ici vous pouvez ajouter la logique pour commencer le jeu
                        demarrerPartie()
                    }

                } catch (e: Exception) {
                    Platform.runLater {
                        println("Erreur lors de l'attente de l'adversaire: ${e.message}")
                        partieVue.updateStatus("Erreur lors de l'attente de l'adversaire", javafx.scene.paint.Color.RED)
                    }
                }
                return null
            }
        }

        Thread(task).start()
    }

    private fun demarrerPartie() {
        // Vérifier l'état de la partie pour savoir qui commence
        val etat = model.server.requeteEtatPartie(model.idPartie)
        val idJoueur = model.joueur?.idJoueur?.id?.toInt() ?: 0

        when {
            etat.idJoueurQuestionCourante == idJoueur -> {
                partieVue.updateStatus("C'est votre tour ! Posez une question.", javafx.scene.paint.Color.BLUE)
            }
            etat.idJoueurReponseCourante == idJoueur -> {
                partieVue.updateStatus("En attente de la question de l'adversaire...", javafx.scene.paint.Color.ORANGE)
            }
            else -> {
                partieVue.updateStatus("Partie en cours", javafx.scene.paint.Color.GREEN)
            }
        }

        println("État de la partie après sélection: ${etat.etape.name}")
    }
}