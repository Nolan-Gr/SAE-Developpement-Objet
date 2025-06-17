package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import javafx.scene.Scene
import javafx.stage.Stage
import modele.ModelePartie
import vue.ChargementVue
import vue.FinPartieVue
import vue.PartieVue

class ControleurDeviner(vue : PartieVue, model : ModelePartie, nouvScene : Scene, chargementVue : FinPartieVue, primaryStage : Stage) : EventHandler<ActionEvent> {
    private val vue : PartieVue
    private val model : ModelePartie
    private val nouvScene : Scene
    private val chargementVue : FinPartieVue
    private val primaryStage : Stage

    init {
        this.vue = vue
        this.model = model
        this.nouvScene = nouvScene
        this.chargementVue = chargementVue
        this.primaryStage = primaryStage
    }

    override fun handle(event : ActionEvent){
        val idJoueur = model.joueur?.idJoueur?.id?.toInt() ?: 0
        val xfield = vue.xfield.text.toInt()
        val yfield = vue.yfield.text.toInt()
        model.server.requeteTrouve(model.idPartie,idJoueur,model.joueur?.idJoueur?.cle.toString(),xfield,yfield)
        println(model.server.requeteEtatPartie(model.idPartie))
        if (model.server.requeteEtatPartie(model.idPartie).etape.name == "TERMINEE") {
            primaryStage.scene = nouvScene
        }
    }
}