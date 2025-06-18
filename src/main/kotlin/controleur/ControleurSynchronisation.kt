package controleur

import javafx.application.Platform
import javafx.scene.paint.Color
import modele.ModelePartie
import vue.PartieVue
import kotlin.concurrent.thread

class ControleurSynchronisation(
    private val vue: PartieVue,
    private val model: ModelePartie
) {

    private var isMonitoring = false

    fun demarrerSurveillance() {
        if (isMonitoring) return
        isMonitoring = true

        thread(isDaemon = true) {
            surveillerEtatPartie()
        }
    }

    fun arreterSurveillance() {
        isMonitoring = false
    }

    private fun surveillerEtatPartie() {
        while (isMonitoring) {
            try {
                val etat = model.server.requeteEtatPartie(model.idPartie)
                val monId = model.joueur?.idJoueur?.id

                Platform.runLater {
                    when (etat.etape.name) {
                        "ATTENTE_QUESTION" -> {
                            if (etat.idJoueurQuestionCourante == monId) {
                                // C'est à moi de poser une question
                                vue.updateStatus("À vous de jouer! Posez une question.", Color.GREEN)
                                vue.setTourActif(true)
                                afficherInterfaceQuestion()
                            } else {
                                // L'adversaire doit poser une question
                                vue.updateStatus("En attente de l'adversaire...", Color.ORANGE)
                                vue.setTourActif(false)
                                masquerToutesInterfaces()
                            }
                        }

                        "ATTENTE_REPONSE" -> {
                            if (etat.idJoueurReponseCourante == monId) {
                                // C'est à moi de répondre
                                vue.updateStatus("À vous de jouer! Répondez à la question.", Color.GREEN)
                                vue.setTourActif(true)
                                afficherInterfaceReponse()
                                // Afficher la question courante
                                vue.questionBox.text = etat.questionCourante ?: ""
                            } else {
                                // L'adversaire doit répondre
                                vue.updateStatus("En attente de la réponse de l'adversaire...", Color.ORANGE)
                                vue.setTourActif(false)
                                masquerToutesInterfaces()
                                // Afficher ma question
                                vue.questionBox.text = etat.questionCourante ?: ""
                            }
                        }

                        "ATTENTE_REFLEXION" -> {
                            if (etat.idJoueurQuestionCourante == monId) {
                                // C'est à moi de réfléchir (deviner ou continuer)
                                vue.updateStatus("À vous de jouer! Devinez ou continuez.", Color.GREEN)
                                vue.setTourActif(true)
                                afficherInterfaceReflexion()
                                // Afficher la réponse reçue
                                vue.questionBox.text = "Réponse: ${etat.reponseCourante ?: ""}"
                            } else {
                                // L'adversaire réfléchit
                                vue.updateStatus("En attente de l'adversaire...", Color.ORANGE)
                                vue.setTourActif(false)
                                masquerToutesInterfaces()
                            }
                        }

                        "TERMINEE" -> {
                            vue.updateStatus("Partie terminée!", Color.PURPLE)
                            arreterSurveillance()
                        }
                    }
                }

                Thread.sleep(1000) // Vérifier chaque seconde

            } catch (e: Exception) {
                println("Erreur lors de la surveillance: ${e.message}")
                Thread.sleep(2000)
            }
        }
    }

    private fun afficherInterfaceQuestion() {
        vue.questionField.isVisible = true
        vue.sendButton.isVisible = true
        vue.yesButton.isVisible = false
        vue.noButton.isVisible = false
        vue.guessButton.isVisible = false
        vue.neSaisPasButton.isVisible = false

        // Désactiver les boutons qui ne sont pas utilisés
        vue.yesButton.isDisable = true
        vue.noButton.isDisable = true
        vue.guessButton.isDisable = true
        vue.neSaisPasButton.isDisable = true
    }

    private fun afficherInterfaceReponse() {
        vue.questionField.isVisible = false
        vue.sendButton.isVisible = false
        vue.yesButton.isVisible = true
        vue.noButton.isVisible = true
        vue.guessButton.isVisible = false
        vue.neSaisPasButton.isVisible = false

        // Activer les boutons de réponse
        vue.yesButton.isDisable = false
        vue.noButton.isDisable = false
        vue.guessButton.isDisable = true
        vue.neSaisPasButton.isDisable = true
    }

    private fun afficherInterfaceReflexion() {
        vue.questionField.isVisible = false
        vue.sendButton.isVisible = false
        vue.yesButton.isVisible = false
        vue.noButton.isVisible = false
        vue.guessButton.isVisible = true
        vue.neSaisPasButton.isVisible = true

        // Activer les boutons de réflexion
        vue.yesButton.isDisable = true
        vue.noButton.isDisable = true
        vue.guessButton.isDisable = false
        vue.neSaisPasButton.isDisable = false
    }

    private fun masquerToutesInterfaces() {
        vue.questionField.isVisible = false
        vue.sendButton.isVisible = false
        vue.yesButton.isVisible = false
        vue.noButton.isVisible = false
        vue.guessButton.isVisible = false
        vue.neSaisPasButton.isVisible = false

        // Désactiver tous les boutons
        vue.yesButton.isDisable = true
        vue.noButton.isDisable = true
        vue.guessButton.isDisable = true
        vue.neSaisPasButton.isDisable = true
    }
}