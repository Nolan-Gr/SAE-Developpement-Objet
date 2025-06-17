package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import modele.ModelePartie
import vue.PartieVue

class ControleurJeSaisPas(vue : PartieVue, model : ModelePartie) : EventHandler<ActionEvent> {
    private val vue : PartieVue
    private val model : ModelePartie

    init {
        this.vue = vue
        this.model = model
    }

    override fun handle(event : ActionEvent){
        val question = vue.questionField.text
        val idJoueur = model.joueur?.idJoueur?.id?.toInt() ?: 0
        model.devinePersonnage(model.joueur,0,0)
        print(model.server.requeteEtatPartie(model.idPartie))
    }
}