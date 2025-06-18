package controleur

import vue.PartieVue
import javafx.event.ActionEvent
import javafx.event.EventHandler
import modele.JoueurV2
import modele.ModelePartie
import vue.AccueilVue

class ControleurEnvoyerQuestion(vue : PartieVue, model : ModelePartie) : EventHandler<ActionEvent> {
    private val vue : PartieVue
    private val model : ModelePartie

    init {
        this.vue = vue
        this.model = model
    }

    override fun handle(event : ActionEvent){
        val question = vue.questionField.text
        val idJoueur = model.joueur?.idJoueur?.id?.toInt() ?: 0
        model.server.requetePoserQuestion(model.idPartie,idJoueur,model.joueur?.idJoueur?.cle.toString(),question)
        model.historiqueQuestion.add(model.server.requeteEtatPartie(model.idPartie).questionCourante)
        model.historiqueQuestion.add(model.server.requeteEtatPartie(model.idPartie).reponseCourante)
        vue.questionBox.text = question
        println(model.historiqueQuestion)
        println(model.server.requeteEtatPartie(model.idPartie))
    }
}