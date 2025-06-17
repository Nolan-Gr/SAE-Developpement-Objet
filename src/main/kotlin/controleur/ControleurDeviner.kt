package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import modele.ModelePartie
import vue.PartieVue

class ControleurDeviner(vue : PartieVue, model : ModelePartie) : EventHandler<ActionEvent> {
    private val vue : PartieVue
    private val model : ModelePartie

    init {
        this.vue = vue
        this.model = model
    }

    override fun handle(event : ActionEvent){
        val idJoueur = model.joueur?.idJoueur?.id?.toInt() ?: 0
        val xfield = vue.xfield.text.toInt()
        val yfield = vue.yfield.text.toInt()
        model.server.requeteTrouve(model.idPartie,idJoueur,model.joueur?.idJoueur?.cle.toString(),xfield,yfield)
        println(model.server.requeteEtatPartie(model.idPartie))
    }
}