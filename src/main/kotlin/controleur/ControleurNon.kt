package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import modele.ModelePartie
import vue.PartieVue

class ControleurNon(private val vue: PartieVue, private val model: ModelePartie) : EventHandler<ActionEvent> {

    override fun handle(event: ActionEvent) {
        try {
            model.donnerReponse(model.joueur, "non")
            model.historiqueQuestion.add(model.server.requeteEtatPartie(model.idPartie).questionCourante ?: "")

            // Pas besoin de gérer l'interface ici, le ControleurSynchronisation s'en charge
            println("Réponse 'non' envoyée")
        } catch (e: Exception) {
            vue.updateStatus("Erreur: ${e.message}", javafx.scene.paint.Color.RED)
        }
    }
}