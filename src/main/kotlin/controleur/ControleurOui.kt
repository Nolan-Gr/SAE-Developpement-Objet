package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import modele.ModelePartie
import vue.PartieVue

class ControleurOui(vue : PartieVue, model : ModelePartie) : EventHandler<ActionEvent> {
    private val vue : PartieVue
    private val model : ModelePartie

    init {
        this.vue = vue
        this.model = model
    }

    override fun handle(event : ActionEvent){
        model.donnerReponse(model.joueur,"oui")
        model.historiqueQuestion.add(model.server.requeteEtatPartie(model.idPartie).questionCourante)
        println(model.server.requeteEtatPartie(model.idPartie))
    }
}