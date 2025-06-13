package vue

import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.control.Button
import javafx.scene.control.Label
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import javafx.scene.text.Font
import javafx.scene.text.FontWeight

class ChargementVue : VBox() {

    var chargement: Boolean
    val labelTitre: Label
    val labelSubtitle: Label
    val labelAttente: Label
    val btnAnnuler: Button

    init {
        this.chargement = false

        labelTitre = Label("Qui est-ce ?")
        labelTitre.font = Font.font("Arial", FontWeight.BOLD, 48.0)
        labelTitre.textFill = Color.BLACK
        labelTitre.alignment = Pos.CENTER

        labelSubtitle = Label("Trouve le personnage !")
        labelSubtitle.font = Font.font("Arial", FontWeight.NORMAL, 18.0)
        labelSubtitle.textFill = Color.GRAY
        labelSubtitle.alignment = Pos.CENTER


        btnAnnuler = Button("Annuler")
        btnAnnuler.style =
            "-fx-background-color: black; -fx-text-fill: white; -fx-background-radius: 20; -fx-font-size: 14px;"

        labelAttente = Label("")
        labelAttente.padding = Insets(150.0, 00.0, 150.0, 0.0)
        labelAttente.font = Font.font("Arial", FontWeight.NORMAL, 28.0)


        padding = Insets(20.0, 20.0, 20.0, 50.0)
        changerEtat()
        children.addAll(labelTitre, labelSubtitle, labelAttente, btnAnnuler)
    }

    fun changerEtat() {
        if (this.chargement) {
            this.labelAttente.text = "Chargement de la partie..."
        } else {
            this.labelAttente.text = "En attente d'un joueur..."
        }
    }

//    fun setChargement(b: Boolean) {
//        chargement = b
//    }
}