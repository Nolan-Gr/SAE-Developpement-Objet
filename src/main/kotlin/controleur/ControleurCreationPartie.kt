package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import javafx.scene.Scene
import javafx.stage.Stage
import modele.ModelePartie
import vue.AccueilVue
import vue.PartieVue

class ControleurCreationPartie(vue : AccueilVue, model : ModelePartie, nouvScene : Scene, primaryStage : Stage, partievue : PartieVue) : EventHandler<ActionEvent> {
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
        val idJoueur = model.joueur?.idJoueur?.id?.toInt() ?: 0
        try{
            model.idPartie = model.server.requeteCreationPartie(idJoueur,model.joueur?.idJoueur?.cle.toString())
            println(model.idPartie)
            print(idJoueur)
        } catch(e : IllegalArgumentException) {
            print("créer un joueur")
        }
        primaryStage.scene = nouvScene
        model.grillePersonnage = model.server.requeteGrilleJoueur(model.idPartie,idJoueur)
        print(model.server.requeteGrilleJoueur(model.idPartie,idJoueur))
        print(model.grillePersonnage)
        partievue.creerGrille(model.server.requeteGrilleJoueur(model.idPartie,idJoueur))
    }
}