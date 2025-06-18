package controleur

import javafx.application.Platform
import javafx.event.ActionEvent
import javafx.event.EventHandler
import modele.ModelePartie
import vue.PartieVue
import kotlin.concurrent.thread

class ControleurJeSaisPas(vue : PartieVue, model : ModelePartie) : EventHandler<ActionEvent> {
    private val vue : PartieVue
    private val model : ModelePartie

    init {
        this.vue = vue
        this.model = model
    }

    override fun handle(event : ActionEvent){
        thread(isDaemon = true) {
            model.attendre("ATTENTE_QUESTION")
            println("thread entré")

            Platform.runLater {
                vue.guessButton.isVisible = false
                vue.neSaisPasButton.isVisible = false
                vue.sendButton.isVisible = true
                vue.questionField.isVisible = true
            }
        }
        val idJoueur = model.joueur?.idJoueur?.id?.toInt() ?: 0
        model.server.requeteChercherEncore(model.idPartie,idJoueur,model.joueur?.idJoueur?.cle.toString())
        println(model.server.requeteEtatPartie(model.idPartie))
    }
}