package controleur

import vue.PartieVue
import javafx.event.ActionEvent
import javafx.event.EventHandler
import modele.JoueurV2
import modele.ModelePartie
import vue.AccueilVue
import javafx.application.Platform
import kotlin.concurrent.thread

class ControleurEnvoyerQuestion(vue : PartieVue, model : ModelePartie) : EventHandler<ActionEvent> {
    private val vue : PartieVue
    private val model : ModelePartie

    init {
        this.vue = vue
        this.model = model
    }

    override fun handle(event : ActionEvent){
        thread(isDaemon = true) {
            model.attendre("ATTENTE_REPONSE")
            println("thread entré")

            Platform.runLater {
                vue.noButton.isVisible = true
                vue.yesButton.isVisible = true
                vue.questionField.isVisible = false
                vue.sendButton.isVisible = false
            }
        }
        val question = vue.questionField.text
        model.poserQuestion(model.joueur, question)
        vue.questionBox.text = question
        println(model.historiqueQuestion)
        println(model.server.requeteEtatPartie(model.idPartie))
    }
}