package vue

import javafx.application.Application
import javafx.event.ActionEvent
import javafx.event.EventHandler
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Scene
import javafx.scene.control.*
import javafx.scene.layout.*
import javafx.scene.paint.Color
import javafx.scene.paint.CycleMethod
import javafx.scene.paint.LinearGradient
import javafx.scene.paint.Stop
import javafx.scene.text.Font
import javafx.scene.text.FontWeight
import javafx.stage.Stage

class AccueilVue : BorderPane() {

    // Déclaration des boutons comme propriétés de classe
    val connexionBtn = Button("🎮 Créer joueur")
    val creerPartieBtn = Button("🎯 Créer une partie")
    val rejoindrePartieBtn = Button("🚀 Rejoindre une partie")
    val listeJoueursBtn = Button("👥 Liste des joueurs")
    val actualiserPartiesBtn = Button("🔄 Actualiser") // Nouveau bouton
    val gameIdField = TextField()
    val nomField = TextField()
    val prenomField = TextField()

    // Container pour les parties (ajouté)
    private lateinit var gamesListContainer: VBox
    private lateinit var gamesScrollPane: ScrollPane

    init {
        // Arrière-plan principal avec gradient
        val mainGradient = LinearGradient(
            0.0, 0.0, 1.0, 1.0, true, CycleMethod.NO_CYCLE,
            Stop(0.0, Color.web("#667eea")),
            Stop(1.0, Color.web("#764ba2"))
        )
        this.background = Background(BackgroundFill(mainGradient, CornerRadii.EMPTY, Insets.EMPTY))
        this.style = "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 10);"

        val topSection = createTopSection()
        val centerContainer = createCenterContainer()

        this.top = topSection
        this.center = centerContainer
    }

    private fun createTopSection(): VBox {
        val container = VBox(25.0)
        container.alignment = Pos.CENTER
        container.padding = Insets(50.0, 20.0, 30.0, 20.0)

        // Titre principal avec effet de texte
        val title = Label("🎭 Qui est-ce ?")
        title.style = """
            -fx-font-size: 52px;
            -fx-font-weight: bold;
            -fx-text-fill: black;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 4, 0, 3, 3);
        """

        val subtitle = Label("Trouve le personnage mystère et remporte la victoire !")
        subtitle.style = """
            -fx-font-size: 18px;
            -fx-text-fill: black;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 2, 0, 1, 1);
        """

        // Container pour les champs de saisie avec effet glassmorphism
        val inputContainer = VBox(20.0)
        inputContainer.alignment = Pos.CENTER
        inputContainer.padding = Insets(30.0, 40.0, 30.0, 40.0)
        inputContainer.style = """
            -fx-background-color: rgba(255, 255, 255, 0.15);
            -fx-background-radius: 25;
            -fx-border-color: rgba(255, 255, 255, 0.2);
            -fx-border-radius: 25;
            -fx-border-width: 1;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 5);
        """

        val inputTitle = Label("✨ Informations du joueur")
        inputTitle.style = """
            -fx-font-size: 18px;
            -fx-font-weight: bold;
            -fx-text-fill: black;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 2, 0, 1, 1);
        """

        val textFieldContainer = HBox(15.0)
        textFieldContainer.alignment = Pos.CENTER

        // Stylisation des champs de texte
        nomField.prefWidth = 200.0
        nomField.prefHeight = 45.0
        nomField.promptText = "📝 Nom"
        nomField.style = """
            -fx-background-color: rgba(255, 255, 255, 0.9);
            -fx-background-radius: 25;
            -fx-border-radius: 25;
            -fx-font-size: 14px;
            -fx-padding: 0 20 0 20;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 8, 0, 0, 3);
            -fx-border-color: transparent;
        """

        prenomField.prefWidth = 200.0
        prenomField.prefHeight = 45.0
        prenomField.promptText = "✍️ Prénom"
        prenomField.style = """
            -fx-background-color: rgba(255, 255, 255, 0.9);
            -fx-background-radius: 25;
            -fx-border-radius: 25;
            -fx-font-size: 14px;
            -fx-padding: 0 20 0 20;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 8, 0, 0, 3);
            -fx-border-color: transparent;
        """
        textFieldContainer.children.addAll(nomField, prenomField)

        val buttonContainer = HBox(15.0)
        buttonContainer.alignment = Pos.CENTER

        // Stylisation des boutons principaux
        setupButtonStyle(connexionBtn, "#FF6B6B", "#FF8E53", 13.0, 180.0, 45.0)
        setupButtonStyle(listeJoueursBtn, "#4ECDC4", "#44A08D", 13.0, 180.0, 45.0)

        // Ajout des événements
        connexionBtn.setOnAction {
            showAlert("Connexion", "Fonctionnalité de connexion à implémenter")
        }

        listeJoueursBtn.setOnAction {
            if (nomField.text.isBlank() || prenomField.text.isBlank()) {
                showAlert("Erreur", "Veuillez entrer votre nom et prénom avant de voir la liste des joueurs")
            } else {
                showAlert("Liste des joueurs", "Fonctionnalité de liste des joueurs à implémenter")
            }
        }

        buttonContainer.children.addAll(connexionBtn, listeJoueursBtn)
        inputContainer.children.addAll(inputTitle, textFieldContainer, buttonContainer)

        container.children.addAll(title, subtitle, inputContainer)
        return container
    }

    private fun createCenterContainer(): HBox {
        val container = HBox(30.0)
        container.padding = Insets(20.0, 40.0, 40.0, 40.0)
        container.alignment = Pos.TOP_CENTER

        val leftSection = createJoinableGamesSection()
        val rightSection = createGameActionsSection()

        leftSection.prefHeight = 400.0
        rightSection.prefHeight = 400.0
        leftSection.prefWidth = 450.0
        rightSection.prefWidth = 450.0

        container.children.addAll(leftSection, rightSection)
        return container
    }

    private fun createJoinableGamesSection(): VBox {
        val container = VBox(20.0)
        container.alignment = Pos.CENTER

        // Container principal avec glassmorphism
        val gamesContainer = VBox(20.0)
        gamesContainer.style = """
            -fx-background-color: rgba(255, 255, 255, 0.15);
            -fx-background-radius: 25;
            -fx-border-color: rgba(255, 255, 255, 0.2);
            -fx-border-radius: 25;
            -fx-border-width: 1;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 5);
        """
        gamesContainer.padding = Insets(25.0)
        gamesContainer.alignment = Pos.CENTER

        // Header avec titre et bouton actualiser
        val headerContainer = HBox(20.0)
        headerContainer.alignment = Pos.CENTER_LEFT

        val title = Label("🎮 Parties disponibles")
        title.style = """
            -fx-font-size: 22px;
            -fx-font-weight: bold;
            -fx-text-fill: black;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 2, 0, 1, 1);
        """

        // Stylisation du bouton actualiser
        setupButtonStyle(actualiserPartiesBtn, "#17a2b8", "#138496", 12.0, 120.0, 35.0)

        val spacer = Region()
        HBox.setHgrow(spacer, Priority.ALWAYS)
        headerContainer.children.addAll(title, spacer, actualiserPartiesBtn)

        gamesScrollPane = ScrollPane()
        gamesListContainer = VBox(12.0)
        gamesListContainer.padding = Insets(10.0)

        // Initialisation avec des parties par défaut (sera remplacé par les vraies données)
        initialiserPartiesParDefaut()

        gamesScrollPane.content = gamesListContainer
        gamesScrollPane.prefHeight = 280.0
        gamesScrollPane.style = """
            -fx-background-color: transparent;
            -fx-background: transparent;
            -fx-border-color: transparent;
        """
        gamesScrollPane.hbarPolicy = ScrollPane.ScrollBarPolicy.NEVER
        gamesScrollPane.vbarPolicy = ScrollPane.ScrollBarPolicy.AS_NEEDED
        gamesScrollPane.isFitToWidth = true

        gamesContainer.children.addAll(headerContainer, gamesScrollPane)
        container.children.add(gamesContainer)
        return container
    }

    private fun initialiserPartiesParDefaut() {
        val parties = listOf(
            GameInfo("Partie n°43", "1/2 Joueurs", "Alice"),
            GameInfo("Partie n°75", "1/2 Joueurs", "Bob"),
            GameInfo("Partie n°173", "2/2 Joueurs", "Charlie"),
            GameInfo("Partie n°215", "1/2 Joueurs", "Diana")
        )

        parties.forEachIndexed { index, partie ->
            val gameRow = createModernGameRow(partie, index)
            gamesListContainer.children.add(gameRow)
        }
    }

    // Nouvelle méthode pour mettre à jour les parties disponibles
    fun mettreAJourPartiesDisponibles(partiesIds: List<Int>) {
        gamesListContainer.children.clear()

        if (partiesIds.isEmpty()) {
            val messageVide = Label("Aucune partie disponible pour le moment")
            messageVide.style = """
                -fx-font-size: 16px;
                -fx-text-fill: black;
                -fx-font-style: italic;
                -fx-padding: 20;
            """
            gamesListContainer.children.add(messageVide)
        } else {
            partiesIds.forEachIndexed { index, partieId ->
                // On crée des parties avec les vrais IDs
                val gameInfo = GameInfo(
                    "Partie n°$partieId",
                    "En attente...", // On pourrait ajouter une requête pour connaître le nombre de joueurs
                    "Inconnu" // On pourrait ajouter une requête pour connaître le créateur
                )
                val gameRow = createModernGameRow(gameInfo, index, partieId)
                gamesListContainer.children.add(gameRow)
            }
        }
    }

    private fun createModernGameRow(game: GameInfo, index: Int, partieId: Int? = null): VBox {
        val card = VBox(15.0)
        card.alignment = Pos.CENTER
        card.padding = Insets(20.0)

        // Couleurs alternées avec transparence
        val bgColor = if (index % 2 == 0) "rgba(255, 255, 255, 0.2)" else "rgba(255, 255, 255, 0.15)"

        card.style = """
            -fx-background-color: $bgColor;
            -fx-background-radius: 15;
            -fx-border-color: rgba(255, 255, 255, 0.3);
            -fx-border-radius: 15;
            -fx-border-width: 1;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);
        """

        val topRow = HBox(15.0)
        topRow.alignment = Pos.CENTER_LEFT

        val gameInfo = VBox(5.0)
        val gameName = Label(game.name)
        gameName.style = """
            -fx-font-size: 16px;
            -fx-font-weight: bold;
            -fx-text-fill: black;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 1, 0, 1, 1);
        """

        val playerCount = Label("👥 ${game.playerCount}")
        playerCount.style = """
            -fx-font-size: 12px;
            -fx-text-fill: black;
        """

        gameInfo.children.addAll(gameName, playerCount)

        val creator = Label("Créé par \"${game.creator}\"")
        creator.style = """
            -fx-font-size: 11px;
            -fx-text-fill: black;
        """

        topRow.children.addAll(gameInfo, creator)
        val spacer = Region()
        HBox.setHgrow(spacer, Priority.ALWAYS)
        topRow.children.add(1, spacer)

        val joinButton = Button("🚀 REJOINDRE")
        setupButtonStyle(joinButton, "#FC466B", "#3F5EFB", 12.0, 350.0, 35.0)

        joinButton.setOnAction {
            val idPartie = partieId ?: extractPartieIdFromName(game.name)
            gameIdField.text = idPartie.toString()
            showAlert("Rejoindre partie", "ID de la partie $idPartie ajouté dans le champ")
        }

        card.children.addAll(topRow, joinButton)

        // Effet hover sur la carte
        card.setOnMouseEntered {
            card.style = card.style.replace(bgColor, "rgba(255, 255, 255, 0.25)")
        }
        card.setOnMouseExited {
            card.style = card.style.replace("rgba(255, 255, 255, 0.25)", bgColor)
        }

        return card
    }

    private fun extractPartieIdFromName(name: String): Int {
        return name.substringAfter("n°").toIntOrNull() ?: 0
    }

    private fun createGameActionsSection(): VBox {
        val container = VBox(20.0)
        container.alignment = Pos.CENTER

        // Container principal avec glassmorphism
        val actionsContainer = VBox(25.0)
        actionsContainer.style = """
            -fx-background-color: rgba(255, 255, 255, 0.15);
            -fx-background-radius: 25;
            -fx-border-color: rgba(255, 255, 255, 0.2);
            -fx-border-radius: 25;
            -fx-border-width: 1;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 5);
        """
        actionsContainer.padding = Insets(30.0)
        actionsContainer.alignment = Pos.CENTER

        val title = Label("⚡ Actions de jeu")
        title.style = """
            -fx-font-size: 22px;
            -fx-font-weight: bold;
            -fx-text-fill: black;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 2, 0, 1, 1);
        """

        // Stylisation des boutons
        setupButtonStyle(creerPartieBtn, "#11998e", "#38ef7d", 16.0, 380.0, 55.0)
        setupButtonStyle(rejoindrePartieBtn, "#667eea", "#764ba2", 16.0, 380.0, 55.0)

        // Stylisation du champ ID
        gameIdField.promptText = "🔢 ID de la partie"
        gameIdField.prefWidth = 380.0
        gameIdField.prefHeight = 50.0
        gameIdField.style = """
            -fx-background-color: rgba(255, 255, 255, 0.9);
            -fx-background-radius: 25;
            -fx-border-radius: 25;
            -fx-font-size: 16px;
            -fx-padding: 0 25 0 25;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 8, 0, 0, 3);
            -fx-border-color: transparent;
            -fx-alignment: center;
        """

        // Ajout des événements
        creerPartieBtn.setOnAction {
            showAlert("Créer une partie", "Fonctionnalité de création de partie à implémenter")
        }

        rejoindrePartieBtn.setOnAction {
            val gameId = gameIdField.text
            if (gameId.isNotBlank()) {
                showAlert("Rejoindre une partie", "Tentative de rejoindre la partie: $gameId")
            } else {
                showAlert("Erreur", "Veuillez entrer un ID de partie")
            }
        }

        actionsContainer.children.addAll(title, creerPartieBtn, gameIdField, rejoindrePartieBtn)
        container.children.add(actionsContainer)
        return container
    }

    private fun setupButtonStyle(button: Button, startColor: String, endColor: String, fontSize: Double, width: Double, height: Double) {
        val gradient = LinearGradient(
            0.0, 0.0, 1.0, 1.0, true, CycleMethod.NO_CYCLE,
            Stop(0.0, Color.web(startColor)),
            Stop(1.0, Color.web(endColor))
        )

        button.background = Background(BackgroundFill(gradient, CornerRadii(25.0), Insets.EMPTY))
        button.textFill = Color.BLACK
        button.font = Font.font("System", FontWeight.BOLD, fontSize)
        button.prefWidth = width
        button.prefHeight = height
        button.style = """
            -fx-cursor: hand;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 8, 0, 0, 3);
        """
    }

    private fun setupButtonHoverEffects(button: Button) {
        button.setOnMouseEntered {
            button.scaleX = 1.05
            button.scaleY = 1.05
        }
        button.setOnMouseExited {
            button.scaleX = 1.0
            button.scaleY = 1.0
        }
    }

    private fun showAlert(title: String, message: String) {
        val alert = Alert(Alert.AlertType.INFORMATION)
        alert.title = title
        alert.headerText = null
        alert.contentText = message

        // Stylisation de l'alerte pour rester cohérent
        val dialogPane = alert.dialogPane
        dialogPane.style = """
            -fx-background-color: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            -fx-text-fill: white;
        """

        alert.showAndWait()
    }

    fun fixeControleurBouton(bouton: Button, action: EventHandler<ActionEvent>) {
        bouton.onAction = action
    }

    data class GameInfo(
        val name: String,
        val playerCount: String,
        val creator: String
    )
}