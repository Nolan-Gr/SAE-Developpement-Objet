package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Scene
import javafx.scene.control.*
import javafx.scene.layout.*
import javafx.scene.paint.Color
import javafx.scene.shape.Circle
import javafx.scene.text.Font
import javafx.scene.text.FontWeight
import javafx.stage.Modality
import javafx.stage.Stage
import modele.ModelePartie

class ControleurListeJoueurs(
    private val modele: ModelePartie,
    private val primaryStage: Stage
) : EventHandler<ActionEvent> {

    private lateinit var btnActualiser: Button
    private lateinit var btnFermer: Button
    private lateinit var btnRechercher: Button

    override fun handle(event: ActionEvent?) {
        afficherListeJoueurs()
    }

    private fun afficherListeJoueurs() {
        try {
            // Récupération de la liste des joueurs depuis le serveur
            val listeJoueurs = modele.server.requeteJoueurs()

            // Création de la fenêtre modale
            val dialog = Stage()
            dialog.initModality(Modality.WINDOW_MODAL)
            dialog.initOwner(primaryStage)
            dialog.title = "Liste des joueurs"
            dialog.isResizable = false

            // Container principal avec gradient background
            val mainContainer = VBox()
            mainContainer.style = """
                -fx-background-color: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 10);
            """.trimIndent()

            // Header avec titre stylé
            val headerContainer = createHeader()

            // Container central avec contenu
            val contentContainer = VBox(20.0)
            contentContainer.padding = Insets(30.0, 40.0, 30.0, 40.0)
            contentContainer.alignment = Pos.CENTER

            // Barre de recherche moderne
            val searchContainer = createModernSearchBar()

            // Container pour la liste avec style glassmorphism
            val listContainer = VBox(15.0)
            listContainer.style = """
                -fx-background-color: rgba(255, 255, 255, 0.15);
                -fx-background-radius: 20;
                -fx-border-color: rgba(255, 255, 255, 0.2);
                -fx-border-radius: 20;
                -fx-border-width: 1;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 5);
            """.trimIndent()
            listContainer.padding = Insets(20.0)
            listContainer.alignment = Pos.CENTER

            val listTitle = Label("Joueurs connectés")
            listTitle.style = """
                -fx-font-size: 18px; 
                -fx-font-weight: bold; 
                -fx-text-fill: black;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 2, 0, 1, 1);
            """.trimIndent()

            // Liste personnalisée des joueurs
            val playersScrollPane = createPlayersList(listeJoueurs)

            listContainer.children.addAll(listTitle, playersScrollPane)

            // Boutons d'action modernes
            val buttonContainer = createActionButtons(dialog, listeJoueurs, playersScrollPane)

            contentContainer.children.addAll(searchContainer, listContainer, buttonContainer)
            mainContainer.children.addAll(headerContainer, contentContainer)

            // Configuration de la recherche
            val searchField = searchContainer.children[0] as TextField
            btnRechercher = searchContainer.children[1] as Button

            btnRechercher.setOnAction {
                handleSearch(searchField.text, listeJoueurs, playersScrollPane)
            }

            searchField.setOnAction {
                handleSearch(searchField.text, listeJoueurs, playersScrollPane)
            }

            // Création de la scène
            val scene = Scene(mainContainer, 550.0, 700.0)
            dialog.scene = scene
            dialog.showAndWait()

        } catch (e: Exception) {
            showErrorAlert("Erreur", "Impossible de récupérer la liste des joueurs: ${e.message}")
        }
    }

    private fun createHeader(): VBox {
        val headerContainer = VBox(10.0)
        headerContainer.padding = Insets(30.0, 40.0, 10.0, 40.0)
        headerContainer.alignment = Pos.CENTER

        val titre = Label("🎮 Liste des Joueurs")
        titre.style = """
            -fx-font-size: 28px; 
            -fx-font-weight: bold; 
            -fx-text-fill: black;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 3, 0, 2, 2);
        """.trimIndent()

        val subtitle = Label("Découvrez qui est en ligne")
        subtitle.style = """
            -fx-font-size: 14px; 
            -fx-text-fill: black;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 1, 0, 1, 1);
        """.trimIndent()

        headerContainer.children.addAll(titre, subtitle)
        return headerContainer
    }

    private fun createModernSearchBar(): HBox {
        val searchContainer = HBox(15.0)
        searchContainer.alignment = Pos.CENTER

        val searchField = TextField()
        searchField.promptText = "🔍 Rechercher par ID ou nom..."
        searchField.prefWidth = 300.0
        searchField.prefHeight = 45.0
        searchField.style = """
            -fx-background-color: rgba(255, 255, 255, 0.9);
            -fx-background-radius: 25;
            -fx-border-radius: 25;
            -fx-font-size: 14px;
            -fx-padding: 0 20 0 20;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 8, 0, 0, 3);
            -fx-border-color: transparent;
        """.trimIndent()

        btnRechercher = Button("Rechercher")
        btnRechercher.prefHeight = 45.0
        btnRechercher.prefWidth = 120.0
        btnRechercher.style = """
            -fx-background-color: linear-gradient(45deg, #FF6B6B, #FF8E53);
            -fx-text-fill: black;
            -fx-background-radius: 25;
            -fx-font-size: 13px;
            -fx-font-weight: bold;
            -fx-cursor: hand;
            -fx-effect: dropshadow(gaussian, rgba(255,107,107,0.4), 8, 0, 0, 3);
        """.trimIndent()

        // Effet hover pour le bouton de recherche
        btnRechercher.setOnMouseEntered {
            btnRechercher.style = btnRechercher.style + "-fx-scale-x: 1.05; -fx-scale-y: 1.05;"
        }
        btnRechercher.setOnMouseExited {
            btnRechercher.style = btnRechercher.style.replace("-fx-scale-x: 1.05; -fx-scale-y: 1.05;", "")
        }

        searchContainer.children.addAll(searchField, btnRechercher)
        return searchContainer
    }

    private fun createPlayersList(listeJoueurs: List<Int>): ScrollPane {
        val playersContainer = VBox(12.0)
        playersContainer.padding = Insets(10.0)

        updatePlayersList(playersContainer, listeJoueurs)

        val scrollPane = ScrollPane(playersContainer)
        scrollPane.prefHeight = 300.0
        scrollPane.prefWidth = 450.0
        scrollPane.style = """
            -fx-background-color: transparent;
            -fx-background: transparent;
            -fx-border-color: transparent;
        """.trimIndent()
        scrollPane.hbarPolicy = ScrollPane.ScrollBarPolicy.NEVER
        scrollPane.vbarPolicy = ScrollPane.ScrollBarPolicy.AS_NEEDED
        scrollPane.isFitToWidth = true

        return scrollPane
    }

    private fun updatePlayersList(container: VBox, listeJoueurs: List<Int>) {
        container.children.clear()

        if (listeJoueurs.isEmpty()) {
            val noPlayersLabel = Label("😔 Aucun joueur connecté")
            noPlayersLabel.style = """
                -fx-font-size: 16px;
                -fx-text-fill: black;
                -fx-padding: 20;
            """.trimIndent()
            container.children.add(noPlayersLabel)
        } else {
            listeJoueurs.forEachIndexed { index, idJoueur ->
                val playerCard = createPlayerCard(idJoueur, index)
                container.children.add(playerCard)
            }
        }
    }

    private fun createPlayerCard(idJoueur: Int, index: Int): HBox {
        val card = HBox(15.0)
        card.alignment = Pos.CENTER_LEFT
        card.padding = Insets(15.0, 20.0, 15.0, 20.0)

        // Couleurs alternées pour les cartes
        val bgColor = if (index % 2 == 0) "rgba(255, 255, 255, 0.2)" else "rgba(255, 255, 255, 0.15)"

        card.style = """
            -fx-background-color: $bgColor;
            -fx-background-radius: 15;
            -fx-border-color: rgba(255, 255, 255, 0.3);
            -fx-border-radius: 15;
            -fx-border-width: 1;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);
        """.trimIndent()

        // Avatar coloré
        val avatar = Circle(20.0)
        val colors = listOf("#FF6B6B", "#4ECDC4", "#45B7D1", "#96CEB4", "#FECA57", "#FF9FF3", "#54A0FF")
        avatar.fill = Color.web(colors[idJoueur % colors.size])
        avatar.style = "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 4, 0, 0, 2);"

        // Initiales dans l'avatar
        val initialsContainer = StackPane()
        val initials = Label("?")
        initials.style = "-fx-text-fill: black; -fx-font-weight: bold; -fx-font-size: 14px;"
        initialsContainer.children.addAll(avatar, initials)

        // Informations du joueur
        val infoContainer = VBox(5.0)
        try {
            val joueur = modele.server.requeteJoueur(idJoueur)

            val nomLabel = Label("${joueur.prenom} ${joueur.nom}")
            nomLabel.style = """
                -fx-font-size: 16px;
                -fx-font-weight: bold;
                -fx-text-fill: black;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 1, 0, 1, 1);
            """.trimIndent()

            val idLabel = Label("ID: $idJoueur")
            idLabel.style = """
                -fx-font-size: 12px;
                -fx-text-fill: black;
            """.trimIndent()

            // Mettre à jour les initiales
            val firstInitial = if (joueur.prenom.isNotEmpty()) joueur.prenom.first().toString() else ""
            val lastInitial = if (joueur.nom.isNotEmpty()) joueur.nom.first().toString() else ""
            initials.text = "$firstInitial$lastInitial".uppercase()

            infoContainer.children.addAll(nomLabel, idLabel)
        } catch (e: Exception) {
            val errorLabel = Label("Joueur ID: $idJoueur")
            errorLabel.style = """
                -fx-font-size: 14px;
                -fx-text-fill: black;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 1, 0, 1, 1);
            """.trimIndent()

            val errorSubLabel = Label("Erreur de récupération")
            errorSubLabel.style = """
                -fx-font-size: 11px;
                -fx-text-fill: black;
            """.trimIndent()

            initials.text = "!"
            infoContainer.children.addAll(errorLabel, errorSubLabel)
        }

        card.children.addAll(initialsContainer, infoContainer)

        // Espacer le contenu à droite
        val spacer = Region()
        HBox.setHgrow(spacer, Priority.ALWAYS)
        card.children.add(spacer)

        // Effet hover
        card.setOnMouseEntered {
            card.style = card.style.replace(bgColor, "rgba(255, 255, 255, 0.3)")
        }
        card.setOnMouseExited {
            card.style = card.style.replace("rgba(255, 255, 255, 0.3)", bgColor)
        }

        return card
    }

    private fun createActionButtons(dialog: Stage, listeJoueurs: List<Int>, playersScrollPane: ScrollPane): HBox {
        val buttonContainer = HBox(15.0)
        buttonContainer.alignment = Pos.CENTER

        btnActualiser = Button("🔄 Actualiser")
        btnActualiser.prefWidth = 140.0
        btnActualiser.prefHeight = 45.0
        btnActualiser.style = """
            -fx-background-color: linear-gradient(45deg, #4ECDC4, #44A08D);
            -fx-text-fill: black;
            -fx-background-radius: 25;
            -fx-font-size: 13px;
            -fx-font-weight: bold;
            -fx-cursor: hand;
            -fx-effect: dropshadow(gaussian, rgba(78,205,196,0.4), 8, 0, 0, 3);
        """.trimIndent()

        btnFermer = Button("✕ Fermer")
        btnFermer.prefWidth = 140.0
        btnFermer.prefHeight = 45.0
        btnFermer.style = """
            -fx-background-color: linear-gradient(45deg, #FC466B, #3F5EFB);
            -fx-text-fill: black;
            -fx-background-radius: 25;
            -fx-font-size: 13px;
            -fx-font-weight: bold;
            -fx-cursor: hand;
            -fx-effect: dropshadow(gaussian, rgba(252,70,107,0.4), 8, 0, 0, 3);
        """.trimIndent()

        // Effets hover
        btnActualiser.setOnMouseEntered {
            btnActualiser.style = btnActualiser.style + "-fx-scale-x: 1.05; -fx-scale-y: 1.05;"
        }
        btnActualiser.setOnMouseExited {
            btnActualiser.style = btnActualiser.style.replace("-fx-scale-x: 1.05; -fx-scale-y: 1.05;", "")
        }

        btnFermer.setOnMouseEntered {
            btnFermer.style = btnFermer.style + "-fx-scale-x: 1.05; -fx-scale-y: 1.05;"
        }
        btnFermer.setOnMouseExited {
            btnFermer.style = btnFermer.style.replace("-fx-scale-x: 1.05; -fx-scale-y: 1.05;", "")
        }

        btnActualiser.setOnAction {
            try {
                val nouvelleListeJoueurs = modele.server.requeteJoueurs()
                val playersContainer = playersScrollPane.content as VBox
                updatePlayersList(playersContainer, nouvelleListeJoueurs)
            } catch (e: Exception) {
                showErrorAlert("Erreur", "Impossible d'actualiser la liste des joueurs: ${e.message}")
            }
        }

        btnFermer.setOnAction { dialog.close() }

        buttonContainer.children.addAll(btnActualiser, btnFermer)
        return buttonContainer
    }

    private fun handleSearch(searchText: String, listeJoueurs: List<Int>, playersScrollPane: ScrollPane) {
        val playersContainer = playersScrollPane.content as VBox

        if (searchText.isBlank()) {
            updatePlayersList(playersContainer, listeJoueurs)
            return
        }

        val filteredPlayers = mutableListOf<Int>()
        val searchQuery = searchText.lowercase()

        listeJoueurs.forEach { idJoueur ->
            try {
                val joueur = modele.server.requeteJoueur(idJoueur)

                // Vérifier si l'ID contient la recherche (en string)
                if (idJoueur.toString().contains(searchQuery)) {
                    filteredPlayers.add(idJoueur)
                }
                // OU si le prénom ou nom contient la recherche
                else if (joueur.prenom.lowercase().contains(searchQuery) ||
                    joueur.nom.lowercase().contains(searchQuery)) {
                    filteredPlayers.add(idJoueur)
                }
            } catch (e: Exception) {
                // En cas d'erreur de récupération du joueur, on ignore ce joueur
            }
        }

        if (filteredPlayers.isNotEmpty()) {
            updatePlayersList(playersContainer, filteredPlayers)
        } else {
            playersContainer.children.clear()
            val notFoundLabel = Label("🔍 Aucun joueur trouvé avec \"$searchText\"")
            notFoundLabel.style = """
            -fx-font-size: 16px;
            -fx-text-fill: black;
            -fx-padding: 20;
        """.trimIndent()
            playersContainer.children.add(notFoundLabel)
        }
    }

    private fun showErrorAlert(title: String, message: String) {
        val alert = Alert(Alert.AlertType.ERROR)
        alert.title = title
        alert.headerText = null
        alert.contentText = message
        alert.showAndWait()
    }

    private fun showAlert(title: String, message: String) {
        val alert = Alert(Alert.AlertType.INFORMATION)
        alert.title = title
        alert.headerText = null
        alert.contentText = message
        alert.showAndWait()
    }
}