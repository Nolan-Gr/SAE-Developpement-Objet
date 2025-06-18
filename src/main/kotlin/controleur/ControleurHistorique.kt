package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import javafx.scene.control.Label
import modele.ModelePartie
import vue.PartieVue

class ControleurHistorique(vue : PartieVue, model : ModelePartie) : EventHandler<ActionEvent> {
    private val vue : PartieVue
    private val model : ModelePartie

    init {
        this.vue = vue
        this.model = model
    }

    override fun handle(event : ActionEvent){
        vue.labelhistorique.text = ""
        for (i in 0 until model.historiqueQuestion.size){
            vue.labelhistorique.text = model.idPartie.toString() + " : " + vue.labelhistorique.text + model.historiqueQuestion[i] + "\n"
        } 
        println(model.server.requeteEtatPartie(model.idPartie))
    }
}