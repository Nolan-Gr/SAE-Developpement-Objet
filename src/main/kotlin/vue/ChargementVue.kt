package vue

import javafx.event.ActionEvent
import javafx.event.EventHandler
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
    val labelID: Label
    val labelAttente: Label
    val btnAnnuler: Button
    val testAlexis: Button

    init {
        this.chargement = false

        labelTitre = Label("Qui est-ce ?")
        labelTitre.font = Font.font("Arial", FontWeight.BOLD, 48.0)
        labelTitre.textFill = Color.BLACK

        labelSubtitle = Label("Trouve le personnage !")
        labelSubtitle.font = Font.font("Arial", FontWeight.NORMAL, 18.0)
        labelSubtitle.textFill = Color.GRAY

        labelID = Label("ID de la partie : ")
        labelID.font = Font.font("Arial", FontWeight.NORMAL, 18.0)
        labelID.textFill = Color.BLACK
        labelID.padding = Insets(30.0, 00.0, 0.0, 0.0)

        btnAnnuler = Button("Annuler")
        btnAnnuler.prefWidth = 350.0
        btnAnnuler.prefHeight = 50.0
        btnAnnuler.style =
            "-fx-background-color: black; -fx-text-fill: white; -fx-background-radius: 25; -fx-font-size: 16px; -fx-font-weight: bold;"

        testAlexis = Button("Gedagedigeda joooooooh")
        testAlexis.prefWidth = 350.0
        testAlexis.prefHeight = 50.0
        testAlexis.style =
            "-fx-background-color: black; -fx-text-fill: white; -fx-background-radius: 25; -fx-font-size: 16px; -fx-font-weight: bold;"
        
        labelAttente = Label("")
        labelAttente.padding = Insets(150.0, 00.0, 150.0, 0.0)
        labelAttente.font = Font.font("Arial", FontWeight.NORMAL, 28.0)


        padding = Insets(20.0, 20.0, 20.0, 50.0)
        changerEtat()
        children.addAll(labelTitre, labelSubtitle, labelID, labelAttente, btnAnnuler, testAlexis)
        alignment = Pos.CENTER
    }

    fun changerEtat() {
        if (this.chargement) {
            this.labelAttente.text = "Chargement de la partie..."
        } else {
            this.labelAttente.text = "En attente d'un joueur..."
        }
    }

    fun setID(id : Int) {
        this.labelID.text += "$id"
    }

    fun fixeControleurBouton(bouton: Button, action: EventHandler<ActionEvent>) {
        bouton.onAction = action
    }

//    fun setChargement(b: Boolean) {
//        chargement = b
//    }
}