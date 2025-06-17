package controleur

import vue.PartieVue
import javafx.event.ActionEvent
import javafx.event.EventHandler
import modele.ModelePartie

class ControleurOui(vue : PartieVue, model : ModelePartie) : EventHandler<ActionEvent> {
    private val vue : PartieVue
    private val model : ModelePartie

    init {
        this.vue = vue
        this.model = model
    }

    override fun handle(event : ActionEvent){
        model.donnerReponse(model.joueur,"Oui")
        print(model.server.requeteEtatPartie(model.idPartie))
    }
}