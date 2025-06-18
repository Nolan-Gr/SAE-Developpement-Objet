package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import modele.ModelePartie
import vue.AccueilVue

class ControleurListeParties(
    private val accueilVue: AccueilVue,
    private val modele: ModelePartie
) : EventHandler<ActionEvent> {

    override fun handle(event: ActionEvent?) {
        try {
            // Récupération des différentes listes de parties
            val partiesDisponibles = modele.server.requeteListeParties()
            val partiesCreees = modele.server.requeteListePartiesCreees()
            val partiesTerminees = modele.server.requeteListePartiesTerminees()

            // Filtrage pour ne garder que les parties joignables
            // (parties créées mais pas encore terminées)
            val partiesJoignables = partiesCreees.filter { partieId ->
                !partiesTerminees.contains(partieId)
            }

            // Mise à jour de la vue avec les parties joignables
            accueilVue.mettreAJourPartiesDisponibles(partiesJoignables)

        } catch (e: Exception) {
            println("Erreur lors de la récupération des parties : ${e.message}")
            // En cas d'erreur, on peut afficher une liste vide ou un message d'erreur
            accueilVue.mettreAJourPartiesDisponibles(emptyList())
        }
    }
}