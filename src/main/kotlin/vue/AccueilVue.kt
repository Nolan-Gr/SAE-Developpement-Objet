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
import javafx.scene.text.Font
import javafx.scene.text.FontWeight
import javafx.stage.Stage

class AccueilVue : BorderPane(){

    // Déclaration des boutons comme propriétés de classe
    val inscriptionBtn = Button("S'inscrire")
    val connexionBtn = Button("Se connecter")
    val creerPartieBtn = Button("Créer une partie")
    val rejoindrePartieBtn = Button("Rejoindre une partie")
    val gameIdField = TextField()

    init{
        this.style = "-fx-background-color: #f5f5f5;"
        val topSection = createTopSection()
        val leftSection = createJoinableGamesSection()
        val rightSection = createGameActionsSection()

        this.top = topSection

        val bottomContainer = HBox(20.0)
        bottomContainer.padding = Insets(20.0)
        bottomContainer.alignment = Pos.TOP_CENTER

        leftSection.prefHeight = 350.0
        rightSection.prefHeight = 350.0
        leftSection.prefWidth = 400.0
        rightSection.prefWidth = 400.0

        bottomContainer.children.addAll(leftSection, rightSection)
        this.center = bottomContainer
    }

    private fun createTopSection(): VBox {
        val container = VBox(20.0)
        container.alignment = Pos.CENTER
        container.padding = Insets(40.0, 20.0, 20.0, 20.0)

        val title = Label("Qui est-ce ?")
        title.font = Font.font("Arial", FontWeight.BOLD, 48.0)
        title.textFill = Color.BLACK

        val subtitle = Label("Trouve le personnage !")
        subtitle.font = Font.font("Arial", FontWeight.NORMAL, 18.0)
        subtitle.textFill = Color.GRAY

        val characterSelection = VBox(10.0)
        characterSelection.alignment = Pos.CENTER

        val buttonContainer = HBox(10.0)
        buttonContainer.alignment = Pos.CENTER

        // Configuration des boutons déclarés comme propriétés
        inscriptionBtn.prefWidth = 200.0
        inscriptionBtn.prefHeight = 40.0
        inscriptionBtn.style = "-fx-background-color: black; -fx-text-fill: white; -fx-background-radius: 20; -fx-font-size: 14px;"

        connexionBtn.prefWidth = 200.0
        connexionBtn.prefHeight = 40.0
        connexionBtn.style = "-fx-background-color: black; -fx-text-fill: white; -fx-background-radius: 20; -fx-font-size: 14px;"

        // Ajout des événements
        inscriptionBtn.setOnAction {
            showInscriptionDialog()
        }

        connexionBtn.setOnAction {
            showConnexionDialog()
        }

        buttonContainer.children.addAll(inscriptionBtn, connexionBtn)
        characterSelection.children.add(buttonContainer)

        container.children.addAll(title, subtitle, characterSelection)
        return container
    }

    private fun createJoinableGamesSection(): VBox {
        val container = VBox(15.0)
        container.prefWidth = 400.0
        container.alignment = Pos.CENTER
        container.prefHeight = 350.0

        val gamesContainer = VBox(10.0)
        gamesContainer.style = "-fx-border-color: black; -fx-border-width: 2; -fx-border-radius: 10; -fx-background-color: white; -fx-background-radius: 10;"
        gamesContainer.padding = Insets(15.0)
        gamesContainer.alignment = Pos.CENTER

        val title = Label("Partie joignables")
        title.font = Font.font("Arial", FontWeight.BOLD, 20.0)
        title.textFill = Color.BLACK

        val parties = listOf(
            GameInfo("Partie n°43", "1/2 Joueurs", "Pseudo"),
            GameInfo("Partie n°75", "1/2 Joueurs", "Pseudo"),
            GameInfo("Partie n°173", "2/2 Joueurs", "Pseudo"),
            GameInfo("Partie n°215", "1/2 Joueurs", "Pseudo")
        )

        gamesContainer.children.add(title)

        parties.forEach { partie ->
            val gameRow = createGameRow(partie)
            gamesContainer.children.add(gameRow)
        }

        container.children.add(gamesContainer)
        return container
    }

    private fun createGameRow(game: GameInfo): HBox {
        val row = HBox(15.0)
        row.alignment = Pos.CENTER_LEFT
        row.padding = Insets(8.0)

        val gameInfo = VBox(2.0)
        val gameName = Label(game.name)
        gameName.font = Font.font("Arial", FontWeight.BOLD, 14.0)
        val playerCount = Label(game.playerCount)
        playerCount.font = Font.font("Arial", FontWeight.NORMAL, 12.0)
        playerCount.textFill = Color.GRAY
        gameInfo.children.addAll(gameName, playerCount)

        // Création d'un bouton local pour chaque partie (c'est acceptable ici car chaque partie a son propre bouton)
        val joinButton = Button("REJOINDRE PARTIE")
        joinButton.prefWidth = 150.0
        joinButton.prefHeight = 30.0
        joinButton.style = "-fx-background-color: black; -fx-text-fill: white; -fx-background-radius: 15; -fx-font-weight: bold; -fx-font-size: 10px;"

        joinButton.setOnAction {
            showAlert("Rejoindre partie", "Rejoindre ${game.name} créée par ${game.creator}")
        }

        val creator = Label("Créé par\n\"${game.creator}\"")
        creator.font = Font.font("Arial", FontWeight.NORMAL, 10.0)
        creator.textFill = Color.GRAY
        creator.alignment = Pos.CENTER

        row.children.addAll(gameInfo, joinButton, creator)
        HBox.setHgrow(gameInfo, Priority.ALWAYS)

        return row
    }

    private fun createGameActionsSection(): VBox {
        val container = VBox(20.0)
        container.prefWidth = 400.0
        container.alignment = Pos.CENTER
        container.prefHeight = 350.0

        // Configuration des boutons déclarés comme propriétés
        creerPartieBtn.prefWidth = 350.0
        creerPartieBtn.prefHeight = 50.0
        creerPartieBtn.style = "-fx-background-color: black; -fx-text-fill: white; -fx-background-radius: 25; -fx-font-size: 16px; -fx-font-weight: bold;"

        gameIdField.promptText = "ID de la partie"
        gameIdField.prefWidth = 350.0
        gameIdField.prefHeight = 40.0
        gameIdField.style = "-fx-background-color: #d3d3d3; -fx-background-radius: 20; -fx-font-size: 14px;"
        gameIdField.alignment = Pos.CENTER

        rejoindrePartieBtn.prefWidth = 350.0
        rejoindrePartieBtn.prefHeight = 50.0
        rejoindrePartieBtn.style = "-fx-background-color: black; -fx-text-fill: white; -fx-background-radius: 25; -fx-font-size: 16px; -fx-font-weight: bold;"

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

        container.children.addAll(creerPartieBtn, gameIdField, rejoindrePartieBtn)
        return container
    }

    private fun showInscriptionDialog() {
        val dialog = Dialog<Pair<String, String>>()

        dialog.title = "Inscription"
        dialog.headerText = "Créer un nouveau compte joueur"

        // Définir les types de boutons
        val inscriptionButtonType = ButtonType("S'inscrire", ButtonBar.ButtonData.OK_DONE)
        dialog.dialogPane.buttonTypes.addAll(inscriptionButtonType, ButtonType.CANCEL)

        // Créer les champs de saisie
        val grid = GridPane()
        grid.hgap = 10.0
        grid.vgap = 10.0
        grid.padding = Insets(20.0, 150.0, 10.0, 10.0)

        val prenomField = TextField()
        prenomField.promptText = "Prénom"
        prenomField.prefWidth = 200.0

        val nomField = TextField()
        nomField.promptText = "Nom"
        nomField.prefWidth = 200.0

        grid.add(Label("Prénom:"), 0, 0)
        grid.add(prenomField, 1, 0)
        grid.add(Label("Nom:"), 0, 1)
        grid.add(nomField, 1, 1)

        // Désactiver le bouton d'inscription si les champs sont vides
        val inscriptionButton = dialog.dialogPane.lookupButton(inscriptionButtonType)
        inscriptionButton.isDisable = true

        // Validation en temps réel
        val validation = {
            inscriptionButton.isDisable = prenomField.text.trim().isEmpty() || nomField.text.trim().isEmpty()
        }

        prenomField.textProperty().addListener { _, _, _ -> validation() }
        nomField.textProperty().addListener { _, _, _ -> validation() }

        dialog.dialogPane.content = grid

        // Focus sur le premier champ
        prenomField.requestFocus()

        // Convertir le résultat quand le bouton OK est pressé
        dialog.setResultConverter { dialogButton ->
            if (dialogButton == inscriptionButtonType) {
                Pair(prenomField.text.trim(), nomField.text.trim())
            } else null
        }

        val result = dialog.showAndWait()

        if (result.isPresent) {
            val (prenom, nom) = result.get()
            showAlert("Inscription réussie", "Compte créé pour: $prenom $nom\n\nVotre inscription a été enregistrée avec succès!")
        }
    }

    private fun showConnexionDialog() {
        val dialog = Dialog<Pair<String, String>>()

        dialog.title = "Connexion"
        dialog.headerText = "Connectez-vous à votre compte"

        // Définir les types de boutons
        val connexionButtonType = ButtonType("Se connecter", ButtonBar.ButtonData.OK_DONE)
        dialog.dialogPane.buttonTypes.addAll(connexionButtonType, ButtonType.CANCEL)

        // Créer les champs de saisie
        val grid = GridPane()
        grid.hgap = 10.0
        grid.vgap = 10.0
        grid.padding = Insets(20.0, 150.0, 10.0, 10.0)

        val idField = TextField()
        idField.promptText = "ID du joueur"
        idField.prefWidth = 200.0

        val cleField = PasswordField()
        cleField.promptText = "Clé du joueur"
        cleField.prefWidth = 200.0

        grid.add(Label("ID du joueur:"), 0, 0)
        grid.add(idField, 1, 0)
        grid.add(Label("Clé du joueur:"), 0, 1)
        grid.add(cleField, 1, 1)

        // Désactiver le bouton de connexion si les champs sont vides
        val connexionButton = dialog.dialogPane.lookupButton(connexionButtonType)
        connexionButton.isDisable = true

        // Validation en temps réel
        val validation = {
            connexionButton.isDisable = idField.text.trim().isEmpty() || cleField.text.trim().isEmpty()
        }

        idField.textProperty().addListener { _, _, _ -> validation() }
        cleField.textProperty().addListener { _, _, _ -> validation() }

        dialog.dialogPane.content = grid

        // Focus sur le premier champ
        idField.requestFocus()

        // Convertir le résultat quand le bouton OK est pressé
        dialog.setResultConverter { dialogButton ->
            if (dialogButton == connexionButtonType) {
                Pair(idField.text.trim(), cleField.text.trim())
            } else null
        }

        val result = dialog.showAndWait()

        if (result.isPresent) {
            val (id, cle) = result.get()
            showAlert("Connexion", "Tentative de connexion avec:\nID: $id\nClé: $cle\n\nConnexion en cours...")
        }
    }

    private fun showAlert(title: String, message: String) {
        val alert = Alert(Alert.AlertType.INFORMATION)
        alert.title = title
        alert.headerText = null
        alert.contentText = message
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