package vue

import javafx.event.ActionEvent
import javafx.event.EventHandler
import javafx.geometry.Pos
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

        this.alignment = Pos.CENTER
        this.spacing = 30.0

        val titre = Label("Fin de la partie")
        titre.font = Font.font("Arial", FontWeight.BOLD, FontPosture.REGULAR, 24.0)
        titre.textFill = Color.BLACK

        val sousTitre = Label("Le vainqueur est ")
        sousTitre.font = Font.font("Arial", FontWeight.NORMAL, FontPosture.REGULAR, 18.0)
        sousTitre.textFill = Color.BLACK

        val texteAdversaire = Label("Le joueur de l'adversaire était ")
        texteAdversaire.font = Font.font("Arial", FontWeight.NORMAL, FontPosture.REGULAR, 14.0)
        texteAdversaire.textFill = Color.BLACK

        this.boutonRejouerAdversaire = Button("Rejouer avec l'adversaire")
        this.boutonMenuPrincipal = Button("Menu Principal")

        this.boutonRejouerAdversaire.prefWidth = 250.0
        this.boutonRejouerAdversaire.prefHeight = 40.0
        this.boutonRejouerAdversaire.style = "-fx-background-color: black; -fx-text-fill: white; -fx-background-radius: 20;"

        this.boutonMenuPrincipal.prefWidth = 250.0
        this.boutonMenuPrincipal.prefHeight = 40.0
        this.boutonMenuPrincipal.style = "-fx-background-color: black; -fx-text-fill: white; -fx-background-radius: 20;"

        val hboxBoutons = HBox()
        hboxBoutons.alignment = Pos.CENTER
        hboxBoutons.spacing = 20.0
        hboxBoutons.children.addAll(this.boutonRejouerAdversaire, this.boutonMenuPrincipal)

        this.children.addAll(titre, sousTitre, texteAdversaire, hboxBoutons)

    }

    fun fixeControleurBouton(bouton: Button, action: EventHandler<ActionEvent>) {
        bouton.onAction = action
    }
}