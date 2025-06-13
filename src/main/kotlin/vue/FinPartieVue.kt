package vue

import javafx.scene.control.Button
import javafx.scene.control.Label
import javafx.scene.layout.HBox
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import javafx.scene.text.Font
import javafx.scene.text.FontPosture
import javafx.scene.text.FontWeight

class FinPartieVue: VBox() {
    val boutonRejouerAdversaire: Button
    val boutonMenuPrincipal: Button

    init{
        this.boutonMenuPrincipal = Button("Menu Principal")
        this.boutonRejouerAdversaire = Button("Rejouer avec l'adversaire")

        val HboxBottom = HBox()
        val titre = Label("")
        titre.font = Font.font("Arial", FontWeight.BOLD, FontPosture.REGULAR, 20.0)
        titre.textFill = Color.BLACK
    }
}