import javafx.application.Application
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Scene
import javafx.scene.control.*
import javafx.scene.layout.*
import javafx.scene.paint.Color
import javafx.scene.shape.Circle
import javafx.scene.text.Font
import javafx.scene.text.FontWeight
import javafx.stage.Stage

class PartieVue : Application() {

    private val sendButton = Button("Envoyer")
    private val yesButton = Button("Oui")
    private val noButton = Button("Non")
    private val guessButton = Button("Devinez personnage")
    private val historyButton = Button("Voir historique")

    private val questionField = TextField()
    private val questionBox = TextField()

    override fun start(primaryStage: Stage) {
        primaryStage.title = "Trouve le personnage"

        val mainContainer = HBox()
        mainContainer.spacing = 10.0
        mainContainer.padding = Insets(20.0)
        mainContainer.style = "-fx-background-color: #f0f0f0;"

        val leftSection = createLeftSection()
        val rightSection = createRightSection()

        mainContainer.children.addAll(leftSection, rightSection)

        val scene = Scene(mainContainer, 1200.0, 800.0)
        primaryStage.scene = scene
        primaryStage.show()

        setupButtonEvents()
    }

    private fun setupButtonEvents() {
        sendButton.setOnAction {
            println("Question envoyée: ${questionField.text}")
        }

        yesButton.setOnAction {
            println("Réponse: Oui")
        }

        noButton.setOnAction {
            println("Réponse: Non")
        }

        guessButton.setOnAction {
            println("Tentative de deviner le personnage")
        }

        historyButton.setOnAction {
            println("Affichage de l'historique")
        }
    }

    private fun createLeftSection(): VBox {
        val leftSection = VBox()
        leftSection.spacing = 20.0
        leftSection.alignment = Pos.CENTER // Centré verticalement et horizontalement

        // Titre centré
        val title = Label("Trouve le personnage")
        title.font = Font.font("Arial", FontWeight.BOLD, 32.0)
        title.style = "-fx-text-fill: #333333;"

        // Grille de personnages (6x4) - seulement la grande grille
        val charactersGrid = createCharactersGrid()

        // Section pour poser une question
        val questionSection = createQuestionSection()

        leftSection.children.addAll(title, charactersGrid, questionSection)
        return leftSection
    }

    private fun createCharactersGrid(): GridPane {
        val grid = GridPane()
        grid.hgap = 8.0
        grid.vgap = 8.0
        grid.padding = Insets(10.0)
        grid.style = "-fx-border-color: #333333; -fx-border-width: 2px;"

        // Créer une grille 6x4 de personnages
        for (row in 0 until 4) {
            for (col in 0 until 6) {
                val characterCard = createCharacterCard("Prénom")
                grid.add(characterCard, col, row)
            }
        }

        return grid
    }

    private fun createCharacterCard(name: String): VBox {
        val card = VBox()
        card.spacing = 5.0
        card.alignment = Pos.CENTER
        card.padding = Insets(8.0)
        card.style = "-fx-border-color: #333333; -fx-border-width: 1px; -fx-background-color: white;"
        card.prefWidth = 90.0
        card.prefHeight = 110.0

        // Icône de personnage (cercle simple)
        val personIcon = Circle(28.0, Color.LIGHTGRAY)
        personIcon.stroke = Color.BLACK
        personIcon.strokeWidth = 2.0

        // Nom du personnage
        val nameLabel = Label(name)
        nameLabel.font = Font.font("Arial", 10.0)

        card.children.addAll(personIcon, nameLabel)

        // Effet de clic
        card.setOnMouseClicked {
            if (card.style.contains("-fx-background-color: #ffcccc;")) {
                card.style = "-fx-border-color: #333333; -fx-border-width: 1px; -fx-background-color: white;"
            } else {
                card.style = "-fx-border-color: #333333; -fx-border-width: 1px; -fx-background-color: #ffcccc;"
            }
        }

        return card
    }

    private fun createSmallCharacterGrid(): HBox {
        val container = HBox()
        container.alignment = Pos.CENTER_RIGHT

        val smallGrid = GridPane()
        smallGrid.hgap = 6.0
        smallGrid.vgap = 6.0
        smallGrid.padding = Insets(10.0)
        smallGrid.style = "-fx-border-color: #333333; -fx-border-width: 2px;"

        for (row in 0 until 4) {
            for (col in 0 until 6) {
                val smallCard = createSmallCharacterCard()
                smallGrid.add(smallCard, col, row)
            }
        }

        container.children.add(smallGrid)
        return container
    }

    private fun createSmallCharacterCard(): StackPane {
        val card = StackPane()
        card.prefWidth = 25.0
        card.prefHeight = 25.0
        card.style = "-fx-border-color: #333333; -fx-border-width: 1px; -fx-background-color: white;"

        val icon = Circle(8.0, Color.LIGHTGRAY)
        icon.stroke = Color.BLACK
        icon.strokeWidth = 1.0

        card.children.add(icon)
        return card
    }

    private fun createQuestionSection(): HBox {
        val questionSection = HBox()
        questionSection.spacing = 0.0
        questionSection.alignment = Pos.CENTER_LEFT
        questionSection.padding = Insets(10.0, 0.0, 0.0, 0.0)

        // Configuration du champ de question
        questionField.promptText = "Poser une question"
        questionField.style = "-fx-background-radius: 30; -fx-border-radius: 30; -fx-background-color: #e0e0e0;"

        val spacer = Region()

        // Configuration du bouton d'envoi
        sendButton.style = "-fx-background-color: #333333; -fx-text-fill: white; -fx-background-radius: 30;"

        val gridWidth = 580.0
        questionField.prefWidth = gridWidth * 0.7
        questionField.prefHeight = 50.0
        spacer.prefWidth = gridWidth * 0.1
        sendButton.prefWidth = gridWidth * 0.25
        sendButton.prefHeight = 50.0

        questionSection.children.addAll(questionField, spacer, sendButton)
        return questionSection
    }

    private fun createRightSection(): VBox {
        val rightSection = VBox()
        rightSection.spacing = 20.0
        rightSection.alignment = Pos.TOP_RIGHT
        rightSection.padding = Insets(40.0, 20.0, 0.0, 0.0)

        // Personnage mystère (grand cercle noir)
        val mysteryCharacter = createMysteryCharacter()

        // Petite grille de personnages
        val smallGrid = createSmallCharacterGrid()

        // Question de l'adversaire
        val questionBoxContainer = createQuestionBox()

        // Boutons Oui/Non
        val responseButtons = createResponseButtons()

        // Boutons d'action
        val actionButtons = createActionButtons()

        rightSection.children.addAll(smallGrid, mysteryCharacter, questionBoxContainer, responseButtons, actionButtons)
        return rightSection
    }

    private fun createMysteryCharacter(): HBox {
        val container = HBox()
        container.alignment = Pos.CENTER_LEFT

        val characterContainer = VBox()
        characterContainer.spacing = 10.0
        characterContainer.alignment = Pos.CENTER

        // Cadre avec personnage mystère
        val frame = StackPane()
        frame.prefWidth = 150.0
        frame.prefHeight = 150.0
        frame.style = "-fx-border-color: #333333; -fx-border-width: 3px; -fx-background-color: white; "

        // Label "Prénom"
        val nameLabel = Label("Prénom")
        nameLabel.font = Font.font("Arial", FontWeight.BOLD, 16.0)

        characterContainer.children.addAll(frame, nameLabel)
        container.children.add(characterContainer)
        return container
    }

    private fun createQuestionBox(): TextField {
        // Configuration de la zone de question de l'adversaire
        questionBox.promptText = "Question de l'adversaire"
        questionBox.prefWidth = 250.0
        questionBox.prefHeight = 40.0
        questionBox.style = "-fx-background-radius: 10; -fx-border-radius: 10; -fx-background-color: #f0f0f0; -fx-border-color: #cccccc;"
        questionBox.isEditable = false
        return questionBox
    }

    private fun createResponseButtons(): HBox {
        val buttonsContainer = HBox()
        buttonsContainer.spacing = 10.0
        buttonsContainer.alignment = Pos.CENTER

        // Configuration du bouton Oui (vert)
        yesButton.prefWidth = 120.0
        yesButton.prefHeight = 40.0
        yesButton.style = "-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-background-radius: 20; -fx-font-size: 14px;"

        // Configuration du bouton Non (rouge)
        noButton.prefWidth = 120.0
        noButton.prefHeight = 40.0
        noButton.style = "-fx-background-color: #f44336; -fx-text-fill: white; -fx-background-radius: 20; -fx-font-size: 14px;"

        buttonsContainer.children.addAll(yesButton, noButton)
        return buttonsContainer
    }

    private fun createActionButtons(): VBox {
        val actionContainer = VBox()
        actionContainer.spacing = 10.0
        actionContainer.alignment = Pos.CENTER

        // Configuration du bouton "Devinez personnage"
        guessButton.prefWidth = 180.0
        guessButton.prefHeight = 35.0
        guessButton.style = "-fx-background-color: #333333; -fx-text-fill: white; -fx-background-radius: 15;"

        // Configuration du bouton "Voir historique"
        historyButton.prefWidth = 180.0
        historyButton.prefHeight = 35.0
        historyButton.style = "-fx-background-color: #333333; -fx-text-fill: white; -fx-background-radius: 15;"

        actionContainer.children.addAll(guessButton, historyButton)
        return actionContainer
    }
}

fun main() {
    Application.launch(PartieVue::class.java)
}