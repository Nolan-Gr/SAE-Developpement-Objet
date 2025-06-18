import javafx.event.EventHandler
import javafx.scene.Scene
import javafx.scene.input.MouseButton
import javafx.scene.input.MouseEvent
import javafx.scene.layout.GridPane
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import javafx.stage.Stage
import modele.ModelePartie
import vue.PartieVue
import java.net.URLEncoder

class ControleurSelectionnerPerso(vue: PartieVue, model: ModelePartie, nouvScene : Scene, primaryStage : Stage) : EventHandler<MouseEvent> {
    private val vue: PartieVue
    private val model: ModelePartie
    private val nouvScene : Scene
    private val primaryStage : Stage

    init {
        this.vue = vue
        this.model = model
        this.nouvScene = nouvScene
        this.primaryStage = primaryStage
    }

    override fun handle(event: MouseEvent) {
        val idJoueur = model.joueur?.idJoueur?.id?.toInt() ?: 0
        val perso: VBox = event.source as VBox

        val rowIndex: Int = GridPane.getRowIndex(perso)
        val colIndex: Int = GridPane.getColumnIndex(perso)

        if (event.button == MouseButton.PRIMARY && model.server.requeteEtatPartie(model.idPartie).etape.name != "INITIALISATION") {

            val style = """
                            -fx-background-color: rgba(255, 255, 255, 0.2);
                            -fx-background-radius: 15;
                            -fx-border-color: rgba(255, 255, 255, 0.3);
                            -fx-border-radius: 15;
                            -fx-border-width: 1;
                            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);
                        """
            val styleElim = """
                            -fx-background-color: rgba(150, 150, 150, 0.8);
                            -fx-background-radius: 15;
                            -fx-border-color: rgba(255, 255, 255, 0.3);
                            -fx-border-radius: 15;
                            -fx-border-width: 1;
                        """
            if (perso.style == styleElim) {
                perso.style = style
                perso.children[0].opacity = 1.0
            } else {
                perso.style = styleElim
                perso.children[0].opacity = 0.25
            }

        } else if (event.button == MouseButton.SECONDARY && model.server.requeteEtatPartie(model.idPartie).etape.name == "ATTENTE_REFLEXION") {
            perso.style = "-fx-background-color:green"
            model.server.requeteTrouve(
                model.idPartie,
                idJoueur,
                model.joueur?.idJoueur?.cle.toString(),
                rowIndex,
                colIndex
            )
        }

        if (model.server.requeteEtatPartie(model.idPartie).etape.name == "TERMINEE") {
            primaryStage.scene = nouvScene
        }
    }
}