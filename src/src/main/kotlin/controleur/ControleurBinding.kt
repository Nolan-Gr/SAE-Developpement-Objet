package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import modele.ModelePartie
import vue.AccueilVue
import vue.FinPartieVue

class ControleurBindingAccueil(vue : AccueilVue, model : ModelePartie) {
    private val vue : AccueilVue
    private val model : ModelePartie

    init {
        this.vue = vue
        this.model = model
    }

    fun BindModelVue(){
        val textnom = vue.nomField.textProperty()
        val textprenom = vue.prenomField.textProperty()

    }
}