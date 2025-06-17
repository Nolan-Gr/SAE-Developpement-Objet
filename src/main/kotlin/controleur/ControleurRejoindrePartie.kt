package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import javafx.scene.Scene
import javafx.stage.Stage
import modele.ModelePartie
import vue.AccueilVue
import vue.PartieVue

class ControleurRejoindrePartie(vue : AccueilVue, model : ModelePartie, nouvScene : Scene, primaryStage : Stage, partievue : PartieVue) : EventHandler<ActionEvent> {
    private val vue : AccueilVue
    private val model : ModelePartie
    private val nouvScene : Scene
    private val primaryStage : Stage
    private val partievue : PartieVue

    init {
        this.vue = vue
        this.model = model
        this.nouvScene = nouvScene
        this.primaryStage = primaryStage
        this.partievue = partievue
    }

    override fun handle(event : ActionEvent){
        if (model.server.requeteListePartiesCreees().contains(vue.gameIdField.text.toInt())) {
            //model.idPartie = vue.gameIdField.text.toInt()
            val idJoueur = model.joueur?.idJoueur?.id?.toInt() ?: 0
            model.server.requeteRejoindrePartie(vue.gameIdField.text.toInt(),idJoueur,model.joueur?.idJoueur?.cle.toString())
            primaryStage.scene = nouvScene
            model.grillePersonnage = model.server.requeteGrilleJoueur(model.idPartie,idJoueur)
            partievue.creerGrille(model.server.requeteGrilleJoueur(model.idPartie,idJoueur))
            print(model.idPartie)
            print(model.joueur)
            print(model.grillePersonnage)
            print(model.server.requeteEtatPartie(model.idPartie))
        }
    }
}