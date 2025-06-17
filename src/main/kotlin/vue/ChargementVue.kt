package vue

import javafx.event.ActionEvent
import javafx.event.EventHandler
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.control.Button
import javafx.scene.control.Label
import javafx.scene.control.ProgressIndicator
import javafx.scene.layout.Background
import javafx.scene.layout.BackgroundFill
import javafx.scene.layout.CornerRadii
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import javafx.scene.paint.CycleMethod
import javafx.scene.paint.LinearGradient
import javafx.scene.paint.Stop
import javafx.scene.text.Font
import javafx.scene.text.FontWeight

class ChargementVue : VBox() {

    var chargement: Boolean
    val labelTitre: Label
    val labelSubtitle: Label
    val labelID: Label
    val labelAttente: Label
    val btnAnnuler: Button
    val progressIndicator: ProgressIndicator

    init {
        // Arrière-plan avec gradient similaire à AccueilVue
        val mainGradient = LinearGradient(
            0.0, 0.0, 1.0, 1.0, true, CycleMethod.NO_CYCLE,
            Stop(0.0, Color.web("#667eea")),
            Stop(1.0, Color.web("#764ba2"))
        )
        background = Background(BackgroundFill(mainGradient, CornerRadii.EMPTY, Insets.EMPTY))

        this.chargement = false
        spacing = 20.0
        alignment = Pos.CENTER
        padding = Insets(40.0)

        // Titre principal avec style moderne
        labelTitre = Label("🎭 Qui est-ce ?")
        labelTitre.style = """
            -fx-font-size: 52px;
            -fx-font-weight: bold;
            -fx-text-fill: black;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 4, 0, 3, 3);
        """

        // Sous-titre
        labelSubtitle = Label("Trouve le personnage mystère et remporte la victoire !")
        labelSubtitle.style = """
            -fx-font-size: 18px;
            -fx-text-fill: black;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 2, 0, 1, 1);
        """

        // Container pour les informations de partie
        val infoContainer = VBox(15.0)
        infoContainer.alignment = Pos.CENTER
        infoContainer.padding = Insets(30.0, 40.0, 30.0, 40.0)
        infoContainer.style = """
            -fx-background-color: rgba(255, 255, 255, 0.15);
            -fx-background-radius: 25;
            -fx-border-color: rgba(255, 255, 255, 0.2);
            -fx-border-radius: 25;
            -fx-border-width: 1;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 5);
        """

        labelID = Label("ID de la partie : ")
        labelID.style = """
            -fx-font-size: 18px;
            -fx-font-weight: bold;
            -fx-text-fill: black;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 2, 0, 1, 1);
        """

        // Indicateur de progression
        progressIndicator = ProgressIndicator()
        progressIndicator.style = """
            -fx-progress-color: white;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 8, 0, 0, 3);
        """
        progressIndicator.setPrefSize(80.0, 80.0)

        labelAttente = Label("")
        labelAttente.style = """
            -fx-font-size: 24px;
            -fx-font-weight: bold;
            -fx-text-fill: black;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 2, 0, 1, 1);
        """

        // Bouton Annuler avec style moderne
        btnAnnuler = Button("✖ Annuler")
        btnAnnuler.prefWidth = 350.0
        btnAnnuler.prefHeight = 50.0
        btnAnnuler.style = """
            -fx-background-color: rgba(255, 255, 255, 0.9);
            -fx-background-radius: 25;
            -fx-text-fill: black;
            -fx-font-size: 16px;
            -fx-font-weight: bold;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 8, 0, 0, 3);
        """

        // Effet hover sur le bouton
        btnAnnuler.setOnMouseEntered {
            btnAnnuler.style = """
                -fx-background-color: rgba(255, 255, 255, 0.7);
                -fx-background-radius: 25;
                -fx-text-fill: black;
                -fx-font-size: 16px;
                -fx-font-weight: bold;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 8, 0, 0, 3);
            """
        }
        btnAnnuler.setOnMouseExited {
            btnAnnuler.style = """
                -fx-background-color: rgba(255, 255, 255, 0.9);
                -fx-background-radius: 25;
                -fx-text-fill: black;
                -fx-font-size: 16px;
                -fx-font-weight: bold;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 8, 0, 0, 3);
            """
        }

        infoContainer.children.addAll(labelID, progressIndicator, labelAttente, btnAnnuler)
        children.addAll(labelTitre, labelSubtitle, infoContainer)

        changerEtat()
    }

    fun changerEtat() {
        if (this.chargement) {
            this.labelAttente.text = "Chargement de la partie..."
        } else {
            this.labelAttente.text = "En attente d'un joueur..."
        }
    }

    fun setID(id: Int) {
        this.labelID.text = "🎮 ID de la partie : $id"
    }

    fun fixeControleurBouton(bouton: Button, action: EventHandler<ActionEvent>) {
        bouton.onAction = action
    }
}