import javafx.application.Application
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Scene
import javafx.scene.control.*
import javafx.scene.layout.*
import javafx.scene.paint.Color
import javafx.scene.shape.Rectangle
import javafx.scene.shape.Circle
import javafx.scene.text.Font
import javafx.scene.text.FontWeight
import javafx.scene.image.Image
import javafx.scene.image.ImageView
import javafx.stage.Stage
import java.io.File
import kotlin.random.Random

class PartieVue : Application() {

    private val sendButton = Button("Envoyer")
    private val yesButton = Button("Oui")
    private val noButton = Button("Non")
    private val guessButton = Button("Devinez personnage")
    private val historyButton = Button("Voir historique")

    private val questionField = TextField()
    private val questionBox = TextField()

    // Dossier contenant les images des personnages
    private val imageFolder = "resources/but1"
    private var imageFiles = mutableListOf<File>()
    private var randomizedImages = mutableListOf<File>()

    override fun start(primaryStage: Stage) {
        primaryStage.title = "Trouve le personnage"

        // Charger les images du dossier et les mélanger aléatoirement
        loadImagesFromFolder()
        randomizeImages()

        val mainContainer = HBox()
        mainContainer.spacing = 75.0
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

    private fun loadImagesFromFolder() {
        val folder = File(imageFolder)
        if (folder.exists() && folder.isDirectory) {
            imageFiles = folder.listFiles { file ->
                file.isFile && file.name.lowercase().endsWith(".jpg") ||
                        file.name.lowercase().endsWith(".png") ||
                        file.name.lowercase().endsWith(".jpeg")
            }?.toMutableList() ?: mutableListOf()
        } else {
            println("Dossier d'images non trouvé: $imageFolder")
        }
    }

    private fun randomizeImages() {
        // Créer une copie mélangée de la liste d'images
        randomizedImages = imageFiles.shuffled(Random.Default).toMutableList()
        println("Images mélangées: ${randomizedImages.size} images trouvées")

        // Afficher les noms des fichiers pour debug (optionnel)
        randomizedImages.forEachIndexed { index, file ->
            println("Position $index: ${file.name}")
        }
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

        var imageIndex = 0
        for (row in 0 until 4) {
            for (col in 0 until 6) {
                val (namePart1, namePart2) = if (imageIndex < randomizedImages.size) {
                    splitFilename(randomizedImages[imageIndex].nameWithoutExtension)
                } else {
                    Pair("Inconnu", "")
                }
                val characterCard = createCharacterCard(namePart1, namePart2, imageIndex)
                grid.add(characterCard, col, row)
                imageIndex++
            }
        }

        return grid
    }

    private fun splitFilename(filename: String): Pair<String, String> {
        val parts = filename.split("_", limit = 2)
        return when (parts.size) {
            1 -> Pair(parts[0], "")
            2 -> Pair(parts[0], parts[1])
            else -> Pair(filename, "")
        }
    }

    private fun createCharacterCard(namePart1: String, namePart2: String, imageIndex: Int): VBox {
        val card = VBox()
        card.spacing = 5.0
        card.alignment = Pos.CENTER
        card.padding = Insets(8.0)
        card.style = "-fx-border-color: #333333; -fx-border-width: 1px; -fx-background-color: white;"
        card.prefWidth = 110.0
        card.prefHeight = 160.0

        val imageContainer = StackPane()
        imageContainer.prefWidth = 80.0
        imageContainer.prefHeight = 100.0

        if (imageIndex < randomizedImages.size) {
            try {
                val imageFile = randomizedImages[imageIndex]
                val image = Image(imageFile.toURI().toString())
                val imageView = ImageView(image)

                imageView.fitWidth = 76.0
                imageView.fitHeight = 96.0
                imageView.isPreserveRatio = false

                imageContainer.children.add(imageView)
            } catch (e: Exception) {
                println("Erreur lors du chargement de l'image: ${e.message}")
                val fallbackRect = Rectangle(76.0, 96.0)
                fallbackRect.fill = Color.LIGHTGRAY
                imageContainer.children.add(fallbackRect)
            }
        } else {
            val placeholderRect = Rectangle(76.0, 96.0)
            placeholderRect.fill = Color.LIGHTGRAY
            imageContainer.children.add(placeholderRect)
        }

        val nameLabel1 = Label(namePart1)
        nameLabel1.font = Font.font("Arial", 10.0)

        val nameLabel2 = Label(namePart2)
        nameLabel2.font = Font.font("Arial", FontWeight.BOLD, 10.0)
        nameLabel2.style = "-fx-text-fill: #555555;"

        val nameContainer = VBox(2.0, nameLabel2, nameLabel1)
        nameContainer.alignment = Pos.CENTER

        card.children.addAll(imageContainer, nameContainer)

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

        questionField.promptText = "Poser une question"
        questionField.style = "-fx-background-radius: 30; -fx-border-radius: 30; -fx-background-color: #e0e0e0;"

        val spacer = Region()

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

        val mysteryCharacter = createMysteryCharacter()
        val smallGrid = createSmallCharacterGrid()
        val questionBoxContainer = createQuestionBox()
        val responseButtons = createResponseButtons()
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

        val frame = StackPane()
        frame.prefWidth = 200.0
        frame.prefHeight = 200.0
        frame.style = "-fx-border-color: #333333; -fx-border-width: 3px; -fx-background-color: white; "

        val nameLabel = Label("Personnage Mystère")
        nameLabel.font = Font.font("Arial", FontWeight.BOLD, 16.0)

        characterContainer.children.addAll(frame, nameLabel)
        container.children.add(characterContainer)
        return container
    }

    private fun createQuestionBox(): TextField {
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

        yesButton.prefWidth = 120.0
        yesButton.prefHeight = 40.0
        yesButton.style = "-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-background-radius: 20; -fx-font-size: 14px;"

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

        guessButton.prefWidth = 180.0
        guessButton.prefHeight = 35.0
        guessButton.style = "-fx-background-color: #333333; -fx-text-fill: white; -fx-background-radius: 15;"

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