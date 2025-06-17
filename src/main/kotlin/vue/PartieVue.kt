package vue

import javafx.event.ActionEvent
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.control.Button
import javafx.scene.control.TextField
import javafx.scene.image.ImageView
import javafx.scene.layout.*
import javafx.scene.control.Label
import javafx.scene.image.Image
import javafx.scene.paint.Color
import javafx.scene.paint.CycleMethod
import javafx.scene.paint.LinearGradient
import javafx.scene.paint.Stop
import javafx.scene.text.Font
import javafx.scene.text.FontWeight
import javafx.scene.input.MouseEvent
import javafx.event.EventHandler
import java.net.URLEncoder

class PartieVue : HBox() {

    val sendButton = Button("Envoyer").apply { setupButtonStyle("#4ECDC4", "#44A08D", 14.0, 120.0, 40.0) }
    val yesButton = Button("Oui").apply { setupButtonStyle("#11998e", "#38ef7d", 14.0, 100.0, 40.0) }
    val noButton = Button("Non").apply { setupButtonStyle("#FF6B6B", "#FF8E53", 14.0, 100.0, 40.0) }
    val guessButton = Button("Devinez").apply { setupButtonStyle("#667eea", "#764ba2", 14.0, 150.0, 40.0) }
    val neSaisPasButton = Button("Je ne sais pas").apply { setupButtonStyle("#FC466B", "#3F5EFB", 14.0, 150.0, 40.0) }
    private val historyButton = Button("Historique").apply { setupButtonStyle("#4ECDC4", "#44A08D", 14.0, 120.0, 40.0) }
    val getreponse = Button("Voir Réponse").apply { setupButtonStyle("#11998e", "#38ef7d", 14.0, 150.0, 40.0) }
    val getquestion = Button("Voir Question").apply { setupButtonStyle("#667eea", "#764ba2", 14.0, 150.0, 40.0) }

    private var imagePerso = ImageView(Image("http://172.26.69.145:8080/resources/but1/IUT_Nantes.jpg")).apply {
        fitWidth = 250.0
        fitHeight = 300.0
        isPreserveRatio = true
        style = """
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 15, 0, 0, 5);
            -fx-background-radius: 15;
            -fx-border-radius: 15;
        """
    }

    private val panneauGauche = VBox(20.0).apply {
        alignment = Pos.CENTER
        padding = Insets(20.0)
    }

    private val panneauDroite = VBox(20.0).apply {
        alignment = Pos.CENTER
        padding = Insets(20.0)
    }

    var questionField = TextField().apply {
        promptText = "Posez votre question..."
        setupTextFieldStyle(300.0, 50.0)
    }
    val questionBox = TextField().apply {
        isEditable = false
        setupTextFieldStyle(300.0, 50.0)
    }
    val gridPane = GridPane().apply {
        style = """
            -fx-background-color: rgba(255, 255, 255, 0.15);
            -fx-background-radius: 25;
            -fx-border-color: rgba(255, 255, 255, 0.2);
            -fx-border-radius: 25;
            -fx-border-width: 1;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 5);
            -fx-padding: 15;
        """
    }
    var xfield = TextField().apply { setupTextFieldStyle(100.0, 40.0) }
    val yfield = TextField().apply { setupTextFieldStyle(100.0, 40.0) }

    // Variables pour la gestion de la sélection
    private var selectionMode = true
    private var personnageSelectionne = false
    private var controleurSelection: ((Int, Int) -> Unit)? = null

    // Label pour le statut et les instructions
    private val statusLabel = Label("Initialisation...").apply {
        style = """
            -fx-font-size: 18px;
            -fx-font-weight: bold;
            -fx-text-fill: black;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 2, 0, 1, 1);
        """
    }

    private val instructionLabel = Label("Cliquez sur un personnage pour le sélectionner").apply {
        style = """
            -fx-font-size: 14px;
            -fx-text-fill: black;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 1, 0, 1, 1);
            -fx-padding: 5 0 10 0;
        """
    }

    init {
        // Arrière-plan principal avec gradient
        val mainGradient = LinearGradient(
            0.0, 0.0, 1.0, 1.0, true, CycleMethod.NO_CYCLE,
            Stop(0.0, Color.web("#667eea")),
            Stop(1.0, Color.web("#764ba2"))
        )
        this.background = Background(BackgroundFill(mainGradient, CornerRadii.EMPTY, Insets.EMPTY))
        this.style = "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 10);"

        this.spacing = 40.0
        this.padding = Insets(30.0)
        this.alignment = Pos.CENTER

        // Conteneur pour l'image du personnage
        val imageContainer = VBox(10.0).apply {
            alignment = Pos.CENTER
            children.add(Label("Personnage Mystère").apply {
                style = """
                    -fx-font-size: 20px;
                    -fx-font-weight: bold;
                    -fx-text-fill: black;
                    -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 2, 0, 1, 1);
                """
            })
            children.add(imagePerso)
        }

        // Section des boutons d'action
        val actionButtons = VBox(15.0).apply {
            alignment = Pos.CENTER
            children.addAll(
                HBox(10.0, guessButton, neSaisPasButton).apply { alignment = Pos.CENTER },
                HBox(10.0, yesButton, noButton).apply { alignment = Pos.CENTER },
                historyButton,
                HBox(10.0, getquestion, getreponse).apply { alignment = Pos.CENTER }
            )
        }

        // Section des champs de texte
        val textFields = VBox(15.0).apply {
            alignment = Pos.CENTER
            children.addAll(
                questionField,
                HBox(10.0, sendButton).apply { alignment = Pos.CENTER },
                questionBox,
                HBox(10.0, xfield, yfield).apply { alignment = Pos.CENTER }
            )
        }

        panneauDroite.children.addAll(
            statusLabel,
            instructionLabel,
            imageContainer,
            actionButtons,
            textFields
        )

        children.addAll(panneauGauche, panneauDroite)
    }

    fun creerGrille(personnages: List<List<info.but1.sae2025.data.Personnage>>): List<List<info.but1.sae2025.data.Personnage>> {
        if (!selectionMode) {
            personnageSelectionne = false
            desactiverClicsGrille()
        }

        gridPane.children.clear()
        gridPane.columnConstraints.clear()
        gridPane.rowConstraints.clear()

        statusLabel.text = if (selectionMode) "Sélectionnez votre personnage" else "Grille chargée"
        statusLabel.textFill = if (selectionMode) Color.BLACK else Color.BLACK
        instructionLabel.isVisible = selectionMode

        // Configuration de la grille
        for (i in 0 until 6) {
            gridPane.columnConstraints.add(ColumnConstraints().apply { percentWidth = 100.0 / 6 })
        }
        for (i in 0 until 4) {
            gridPane.rowConstraints.add(RowConstraints().apply { percentHeight = 100.0 / 4 })
        }

        // Remplissage de la grille
        for (i in personnages.indices) {
            for (j in personnages[i].indices) {
                val personnage = personnages[i][j]
                try {
                    val encode = URLEncoder.encode(personnage.url, "UTF-8")
                    val imageView = ImageView(Image("http://172.26.69.145:8080/resources/but1/$encode")).apply {
                        fitWidth = 80.0
                        fitHeight = 80.0
                        style = "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);"
                    }

                    val nameLabel = Label(personnage.prenom ?: "").apply {
                        style = """
                            -fx-font-size: 12px;
                            -fx-text-fill: black;
                            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 1, 0, 1, 1);
                        """
                    }

                    val container = VBox(5.0).apply {
                        alignment = Pos.CENTER
                        children.addAll(imageView, nameLabel)
                        padding = Insets(10.0)
                        style = """
                            -fx-background-color: rgba(255, 255, 255, 0.2);
                            -fx-background-radius: 15;
                            -fx-border-color: rgba(255, 255, 255, 0.3);
                            -fx-border-radius: 15;
                            -fx-border-width: 1;
                            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);
                        """

                        if (selectionMode) {
                            onMouseClicked = EventHandler { _ ->
                                if (!personnageSelectionne) {
                                    onPersonnageClick(i, j, personnage, encode)
                                }
                            }
                            onMouseEntered = EventHandler {
                                style = """
                                    -fx-background-color: rgba(255, 255, 255, 0.3);
                                    -fx-border-color: rgba(100, 200, 255, 0.8);
                                    -fx-border-width: 2;
                                    -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 8, 0, 0, 3);
                                """
                            }
                            onMouseExited = EventHandler {
                                if (!personnageSelectionne) {
                                    style = """
                                        -fx-background-color: rgba(255, 255, 255, 0.2);
                                        -fx-border-color: rgba(255, 255, 255, 0.3);
                                        -fx-border-radius: 15;
                                        -fx-border-width: 1;
                                        -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);
                                    """
                                }
                            }
                        }
                    }

                    gridPane.add(container, j, i)
                } catch (e: Exception) {
                    println("Erreur chargement image: ${e.message}")
                }
            }
        }

        if (panneauGauche.children.isEmpty()) {
            panneauGauche.children.add(gridPane)
        }

        return personnages
    }

    private fun onPersonnageClick(ligne: Int, colonne: Int, personnage: info.but1.sae2025.data.Personnage, encodedUrl: String) {
        personnageSelectionne = true
        updateImagePerso("http://172.26.69.145:8080/resources/but1/$encodedUrl")
        statusLabel.text = "Personnage sélectionné: ${personnage.prenom} ${personnage.nom}"
        statusLabel.textFill = Color.BLACK
        instructionLabel.text = "En attente de l'adversaire..."
        desactiverClicsGrille()
        controleurSelection?.invoke(ligne, colonne)
    }

    private fun desactiverClicsGrille() {
        gridPane.children.filterIsInstance<VBox>().forEach {
            it.onMouseClicked = null
            it.style = """
                -fx-background-color: rgba(255, 255, 255, 0.15);
                -fx-border-color: rgba(255, 255, 255, 0.2);
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 3, 0, 0, 1);
            """
        }
    }

    fun activerModeJeu() {
        selectionMode = false
        instructionLabel.isVisible = false
        statusLabel.text = "Partie en cours"
        statusLabel.textFill = Color.BLACK
        desactiverClicsGrille()
    }

    fun setControleurSelection(controleur: (Int, Int) -> Unit) {
        this.controleurSelection = controleur
    }

    fun updateImagePerso(lien: String) {
        try {
            imagePerso.image = Image(lien)
        } catch (e: Exception) {
            println("Erreur mise à jour image: ${e.message}")
        }
    }

    fun updateStatus(message: String, color: Color = Color.BLACK) {
        statusLabel.text = message
        statusLabel.textFill = color
    }

    fun resetSelection() {
        personnageSelectionne = false
        selectionMode = true
        instructionLabel.text = "Cliquez sur un personnage pour le sélectionner"
    }

    fun afficherGrilleAdversaire(grille: List<List<info.but1.sae2025.data.Personnage>>) {
        selectionMode = false
        personnageSelectionne = true
        creerGrille(grille)
        statusLabel.text = "Grille adverse chargée"
        statusLabel.textFill = Color.BLACK
        instructionLabel.isVisible = false
    }

    fun fixeControleurBouton(bouton: Button, action: EventHandler<ActionEvent>) {
        bouton.onAction = action
    }

    private fun Button.setupButtonStyle(startColor: String, endColor: String, fontSize: Double, width: Double, height: Double) {
        val gradient = LinearGradient(
            0.0, 0.0, 1.0, 1.0, true, CycleMethod.NO_CYCLE,
            Stop(0.0, Color.web(startColor)),
            Stop(1.0, Color.web(endColor))
        )

        background = Background(BackgroundFill(gradient, CornerRadii(25.0), Insets.EMPTY))
        textFill = Color.BLACK
        font = Font.font("System", FontWeight.BOLD, fontSize)
        prefWidth = width
        prefHeight = height
        style = """
            -fx-cursor: hand;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 8, 0, 0, 3);
        """

        // Effet hover
        setOnMouseEntered {
            scaleX = 1.05
            scaleY = 1.05
        }
        setOnMouseExited {
            scaleX = 1.0
            scaleY = 1.0
        }
    }

    private fun TextField.setupTextFieldStyle(width: Double, height: Double) {
        prefWidth = width
        prefHeight = height
        style = """
            -fx-background-color: rgba(255, 255, 255, 0.9);
            -fx-background-radius: 25;
            -fx-border-radius: 25;
            -fx-font-size: 14px;
            -fx-padding: 0 20 0 20;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 8, 0, 0, 3);
            -fx-border-color: transparent;
        """
    }
}