package vue

import javafx.event.ActionEvent
import javafx.event.EventHandler
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.control.Button
import javafx.scene.control.Label
import javafx.scene.layout.*
import javafx.scene.paint.Color
import javafx.scene.paint.CycleMethod
import javafx.scene.paint.LinearGradient
import javafx.scene.paint.Stop
import javafx.scene.text.Font
import javafx.scene.text.FontPosture
import javafx.scene.text.FontWeight

class FinPartieVue : VBox() {
    val boutonMenuPrincipal: Button

    init {
        // Style de fond identique à AccueilVue
        background = Background(BackgroundFill(
            LinearGradient(
                0.0, 0.0, 1.0, 1.0, true, CycleMethod.NO_CYCLE,
                Stop(0.0, Color.web("#667eea")),
                Stop(1.0, Color.web("#764ba2"))
            ), CornerRadii.EMPTY, Insets.EMPTY
        ))

        alignment = Pos.CENTER
        spacing = 30.0
        padding = Insets(40.0)

        val titre = Label("🎉 Fin de la partie").apply {
            font = Font.font("Arial", FontWeight.BOLD, FontPosture.REGULAR, 36.0)
            textFill = Color.WHITE
            style = """
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 5, 0, 0, 2);
            """
        }

        val sousTitre = Label("Le vainqueur est ").apply {
            font = Font.font("Arial", FontWeight.BOLD, FontPosture.REGULAR, 24.0)
            textFill = Color.WHITE
            style = """
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 3, 0, 0, 1);
            """
        }

        val texteAdversaire = Label("Le personnage de l'adversaire était ").apply {
            font = Font.font("Arial", FontWeight.NORMAL, FontPosture.REGULAR, 18.0)
            textFill = Color.WHITE
        }

        // Bouton principal uniquement
        this.boutonMenuPrincipal = Button("🏠 Menu Principal").apply {
            style = actionButtonStyle("#a18cd1", "#fbc2eb")
            prefWidth = 280.0
            prefHeight = 50.0
        }

        // Conteneur pour le contenu principal
        val contentBox = VBox(20.0).apply {
            alignment = Pos.CENTER
            padding = Insets(40.0, 60.0, 40.0, 60.0)
            style = """
                -fx-background-color: rgba(255, 255, 255, 0.15);
                -fx-background-radius: 25;
                -fx-border-color: rgba(255, 255, 255, 0.2);
                -fx-border-radius: 25;
                -fx-border-width: 1;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 15, 0, 0, 5);
            """
            children.addAll(titre, sousTitre, texteAdversaire, boutonMenuPrincipal)
        }

        children.add(contentBox)
    }

    private fun actionButtonStyle(startColor: String, endColor: String): String {
        return """
            -fx-background-color: linear-gradient(to right, $startColor, $endColor);
            -fx-text-fill: white;
            -fx-font-weight: bold;
            -fx-font-size: 16px;
            -fx-padding: 8 25;
            -fx-background-radius: 25;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 8, 0, 0, 3);
            -fx-cursor: hand;
        """
    }

    fun fixeControleurBouton(bouton: Button, action: EventHandler<ActionEvent>) {
        bouton.onAction = action
    }
}