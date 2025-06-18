package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import modele.ModelePartie
import vue.PartieVue

class ControleurEnvoyerQuestion(private val vue: PartieVue, private val model: ModelePartie) : EventHandler<ActionEvent> {

    override fun handle(event: ActionEvent) {
        try {
            val question = vue.questionField.text.trim()

            if (question.isEmpty()) {
                vue.updateStatus("Veuillez saisir une question", javafx.scene.paint.Color.RED)
                return
            }

            model.poserQuestion(model.joueur, question)
            vue.questionBox.text = question

            // Vider le champ de question
            vue.questionField.text = ""

            // Pas besoin de gérer l'interface ici, le ControleurSynchronisation s'en charge
            println("Question envoyée: $question")
        } catch (e: Exception) {
            vue.updateStatus("Erreur: ${e.message}", javafx.scene.paint.Color.RED)
        }
    }
}