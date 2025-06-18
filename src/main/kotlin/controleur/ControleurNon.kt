package controleur

import javafx.application.Platform
import javafx.event.ActionEvent
import javafx.event.EventHandler
import modele.ModelePartie
import vue.PartieVue
import kotlin.concurrent.thread

class ControleurNon(vue : PartieVue, model : ModelePartie) : EventHandler<ActionEvent> {
    private val vue : PartieVue
    private val model : ModelePartie

    init {
        this.vue = vue
        this.model = model
    }

    override fun handle(event : ActionEvent){
        thread(isDaemon = true) {
            model.attendre("ATTENTE_REFLEXION")
            println("thread entré")

            Platform.runLater {
                vue.noButton.isVisible = false
                vue.yesButton.isVisible = false
                vue.guessButton.isVisible = true
                vue.neSaisPasButton.isVisible = true
            }
        }
        model.donnerReponse(model.joueur,"non")
        model.historiqueQuestion.add(model.server.requeteEtatPartie(model.idPartie).questionCourante)
        println(model.server.requeteEtatPartie(model.idPartie))
    }
}