package controleur

import javafx.application.Platform
import javafx.concurrent.Task
import javafx.scene.paint.Color
import modele.ModelePartie
import vue.PartieVue

class ControleurSelectionPersonnage(private val model: ModelePartie, private val vue: PartieVue) {

    init {
        vue.setControleurSelection { ligne, colonne ->
            // Enregistrer le choix du personnage
            model.choixPersonnage(ligne, colonne)

            // Mettre à jour la vue
            vue.activerModeJeu()
            vue.updateStatus("Personnage sélectionné. Attente adversaire...", Color.ORANGE)

            // Lancer un thread pour attendre l'adversaire et échanger les grilles
            val task = object : Task<Void>() {
                override fun call(): Void? {
                    try {
                        // Attendre que l'adversaire ait choisi son personnage
                        model.attentePersoAdversaire()

                        // Récupérer la grille de l'adversaire
                        val etat = model.server.requeteEtatPartie(model.idPartie)
                        val idAdversaire = if (etat.idJoueur1 == model.joueur?.idJoueur?.id) etat.idJoueur2 else etat.idJoueur1
                        val grilleAdversaire = model.server.requeteGrilleJoueur(model.idPartie, idAdversaire)

                        // Mettre à jour l'interface
                        Platform.runLater {
                            vue.creerGrille(grilleAdversaire)
                            vue.updateStatus("Partie commencée! C'est votre tour", Color.GREEN)

                            // Ici vous pouvez ajouter la logique pour déterminer qui commence
                            // selon les règles de votre jeu
                        }
                    } catch (e: Exception) {
                        Platform.runLater {
                            vue.updateStatus("Erreur: ${e.message}", Color.RED)
                        }
                    }
                    return null
                }
            }

            Thread(task).start()
        }
    }
}