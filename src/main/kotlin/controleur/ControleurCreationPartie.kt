package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import javafx.scene.Scene
import javafx.stage.Stage
import modele.ModelePartie
import vue.AccueilVue

class ControleurCreationPartie(vue : AccueilVue, model : ModelePartie, nouvScene : Scene, primaryStage : Stage) : EventHandler<ActionEvent> {
    private val vue : AccueilVue
    private val model : ModelePartie
    private val nouvScene : Scene
    private val primaryStage : Stage

    init {
        this.vue = vue
        this.model = model
        this.nouvScene = nouvScene
        this.primaryStage = primaryStage
    }

    override fun handle(event : ActionEvent){
        val idJoueur = model.joueur?.idJoueur?.id?.toInt() ?: 0
        try{
            model.idPartie = model.server.requeteCreationPartie(idJoueur,model.joueur?.idJoueur?.cle.toString())
            println(model.idPartie)
            print(idJoueur)
        } catch(e : IllegalArgumentException) {
            print("créer un joueur")
        }
        primaryStage.scene = nouvScene
    }
}