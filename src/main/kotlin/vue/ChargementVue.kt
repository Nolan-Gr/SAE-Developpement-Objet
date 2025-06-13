package vue

import javafx.event.ActionEvent
import javafx.event.EventHandler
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
        labelAttente = Label("")

        labelTitre = Label("Qui est-ce ?")
        labelTitre.font = Font.font("Arial", FontWeight.BOLD, 48.0)
        labelTitre.textFill = Color.BLACK

        labelSubtitle = Label("Trouve le personnage !")
        labelSubtitle.font = Font.font("Arial", FontWeight.NORMAL, 18.0)
        labelSubtitle.textFill = Color.GRAY

        btnAnnuler = Button("Annuler")
        btnAnnuler.style =
            "-fx-background-color: black; -fx-text-fill: white; -fx-background-radius: 20; -fx-font-size: 14px;"

        spacing = 100.0
        changerEtat()
        children.addAll(labelTitre, labelSubtitle, labelAttente, btnAnnuler)
    }

    fun changerEtat() {
        if (this.chargement) {
            this.labelAttente.text = "Chargement de la partie"
        } else {
            this.labelAttente.text = "En attente d'un joueur"
        }
    }

    fun fixeControleurBouton(bouton: Button, action: EventHandler<ActionEvent>) {
        bouton.onAction = action
    }

//    fun setChargement(b: Boolean) {
//        chargement = b
//    }
}