package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import javafx.scene.Scene
import javafx.stage.Stage
import modele.JoueurV2
import modele.ModelePartie
import vue.AccueilVue

class ControleurCreationJoueur(vue : AccueilVue, model : ModelePartie) : EventHandler<ActionEvent> {
    private val vue : AccueilVue
    private val model : ModelePartie

    init {
        this.vue = vue
        this.model = model
    }

    override fun handle(event : ActionEvent){
        val nom = vue.nomField.text
        val prenom = vue.prenomField.text
        model.joueur = JoueurV2(nom,prenom,model.server.requeteCreationJoueur(nom,prenom))
        print(model.joueur)
    }
}