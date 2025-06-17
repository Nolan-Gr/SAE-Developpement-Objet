package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import modele.ModelePartie
import vue.PartieVue

class ControleurGetReponse(vue : PartieVue, model : ModelePartie) : EventHandler<ActionEvent> {
    private val vue : PartieVue
    private val model : ModelePartie

    init {
        this.vue = vue
        this.model = model
    }

    override fun handle(event : ActionEvent){
        vue.questionBox.text = model.server.requeteEtatPartie(model.idPartie).reponseCourante
        println(model.historiqueQuestion)
        println(model.server.requeteEtatPartie(model.idPartie))
    }
}