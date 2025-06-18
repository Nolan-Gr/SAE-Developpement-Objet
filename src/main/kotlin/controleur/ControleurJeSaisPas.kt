package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import modele.ModelePartie
import vue.PartieVue

class ControleurJeSaisPas(private val vue: PartieVue, private val model: ModelePartie) : EventHandler<ActionEvent> {

    override fun handle(event: ActionEvent) {
        try {
            val idJoueur = model.joueur?.idJoueur?.id?.toInt() ?: 0
            model.server.requeteChercherEncore(model.idPartie, idJoueur, model.joueur?.idJoueur?.cle.toString())

            // Pas besoin de gérer l'interface ici, le ControleurSynchronisation s'en charge
            println("Je ne sais pas - passage au tour suivant")
        } catch (e: Exception) {
            vue.updateStatus("Erreur: ${e.message}", javafx.scene.paint.Color.RED)
        }
    }
}