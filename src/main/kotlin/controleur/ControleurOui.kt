package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import modele.ModelePartie
import vue.PartieVue

class ControleurOui(private val vue: PartieVue, private val model: ModelePartie) : EventHandler<ActionEvent> {

    override fun handle(event: ActionEvent) {
        try {
            model.donnerReponse(model.joueur, "oui")
            model.historiqueQuestion.add(model.server.requeteEtatPartie(model.idPartie).questionCourante ?: "")

            println("Réponse 'oui' envoyée")
        } catch (e: Exception) {
            vue.updateStatus("Erreur: ${e.message}", javafx.scene.paint.Color.RED)
        }
    }
}