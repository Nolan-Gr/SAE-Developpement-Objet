package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Scene
import javafx.scene.control.*
import javafx.scene.input.MouseEvent
import javafx.scene.layout.*
import javafx.scene.paint.Color
import javafx.scene.shape.Circle
import javafx.scene.text.Font
import javafx.scene.text.FontWeight
import javafx.stage.Modality
import javafx.stage.Stage
import modele.ModelePartie
import modele.JoueurV2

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

            val instructionLabel = Label("💡 Double-cliquez sur un joueur pour vous connecter")
            instructionLabel.style = """
                -fx-font-size: 12px; 
                -fx-text-fill: black;
                -fx-font-style: italic;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 1, 0, 1, 1);
            """.trimIndent()

            // Liste personnalisée des joueurs
            val playersScrollPane = createPlayersList(listeJoueurs, dialog)

            listContainer.children.addAll(listTitle, instructionLabel, playersScrollPane)

            // Boutons d'action modernes
            val buttonContainer = createActionButtons(dialog, listeJoueurs, playersScrollPane)

            contentContainer.children.addAll(searchContainer, listContainer, buttonContainer)
            mainContainer.children.addAll(headerContainer, contentContainer)

            // Configuration de la recherche
            val searchField = searchContainer.children[0] as TextField
            btnRechercher = searchContainer.children[1] as Button

            btnRechercher.setOnAction {
                handleSearch(searchField.text, listeJoueurs, playersScrollPane, dialog)
            }

            searchField.setOnAction {
                handleSearch(searchField.text, listeJoueurs, playersScrollPane, dialog)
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

    private fun createPlayersList(listeJoueurs: List<Int>, dialog: Stage): ScrollPane {
        val playersContainer = VBox(12.0)
        playersContainer.padding = Insets(10.0)

        updatePlayersList(playersContainer, listeJoueurs, dialog)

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

    private fun updatePlayersList(container: VBox, listeJoueurs: List<Int>, dialog: Stage) {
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
                val playerCard = createPlayerCard(idJoueur, index, dialog)
                container.children.add(playerCard)
            }
        }
    }

    private fun createPlayerCard(idJoueur: Int, index: Int, dialog: Stage): HBox {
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
            -fx-cursor: hand;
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

            // Utilisation des propriétés Kotlin au lieu de la réflexion
            val nom = joueur.nom
            val prenom = joueur.prenom

            val nomLabel = Label("$prenom $nom")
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
            val firstInitial = if (prenom.isNotEmpty()) prenom.first().toString() else ""
            val lastInitial = if (nom.isNotEmpty()) nom.first().toString() else ""
            initials.text = "$firstInitial$lastInitial".uppercase()

            infoContainer.children.addAll(nomLabel, idLabel)

            // Gestionnaire de double-clic pour ouvrir la fenêtre de connexion
            card.setOnMouseClicked { event ->
                if (event.clickCount == 2) {
                    ouvrirFenetreConnexion(nom, prenom, idJoueur, dialog)
                }
            }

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

            // Même pour les joueurs en erreur, on peut essayer de se connecter avec l'ID
            card.setOnMouseClicked { event ->
                if (event.clickCount == 2) {
                    ouvrirFenetreConnexion("Inconnu", "Inconnu", idJoueur, dialog)
                }
            }
        }

        card.children.addAll(initialsContainer, infoContainer)

        // Espacer le contenu à droite
        val spacer = Region()
        HBox.setHgrow(spacer, Priority.ALWAYS)
        card.children.add(spacer)

        val connectIcon = Label("🔗")
        connectIcon.style = """
            -fx-font-size: 16px;
            -fx-text-fill: black;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 2, 0, 1, 1);
        """.trimIndent()
        card.children.add(connectIcon)

        card.setOnMouseEntered {
            card.style = card.style.replace(bgColor, "rgba(255, 255, 255, 0.3)")
        }
        card.setOnMouseExited {
            card.style = card.style.replace("rgba(255, 255, 255, 0.3)", bgColor)
        }

        return card
    }

    private fun ouvrirFenetreConnexion(nom: String, prenom: String, idJoueur: Int, parentDialog: Stage) {
        // Création de la fenêtre de connexion
        val connexionDialog = Stage()
        connexionDialog.initModality(Modality.APPLICATION_MODAL)
        connexionDialog.initOwner(parentDialog)
        connexionDialog.title = "Connexion au joueur"
        connexionDialog.isResizable = false

        // Container principal avec style moderne
        val mainContainer = VBox()
        mainContainer.style = """
            -fx-background-color: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 10);
        """.trimIndent()

        // Header avec titre stylé
        val headerContainer = VBox(15.0)
        headerContainer.padding = Insets(30.0, 40.0, 20.0, 40.0)
        headerContainer.alignment = Pos.CENTER

        val titre = Label("🔐 Connexion sécurisée")
        titre.style = """
            -fx-font-size: 24px; 
            -fx-font-weight: bold; 
            -fx-text-fill: black;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 3, 0, 2, 2);
        """.trimIndent()

        val subtitle = Label("Entrez la clé de sécurité du joueur")
        subtitle.style = """
            -fx-font-size: 14px; 
            -fx-text-fill: black;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 1, 0, 1, 1);
        """.trimIndent()

        headerContainer.children.addAll(titre, subtitle)

        // Container pour les informations avec effet glassmorphism
        val infoContainer = VBox(20.0)
        infoContainer.padding = Insets(30.0, 40.0, 30.0, 40.0)
        infoContainer.alignment = Pos.CENTER
        infoContainer.style = """
            -fx-background-color: rgba(255, 255, 255, 0.15);
            -fx-background-radius: 20;
            -fx-border-color: rgba(255, 255, 255, 0.2);
            -fx-border-radius: 20;
            -fx-border-width: 1;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 5);
        """.trimIndent()

        // Informations du joueur
        val joueurInfoLabel = Label("Connexion à: $prenom $nom (ID: $idJoueur)")
        joueurInfoLabel.style = """
            -fx-font-size: 16px;
            -fx-font-weight: bold;
            -fx-text-fill: black;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 2, 0, 1, 1);
        """.trimIndent()

        // Champ pour la clé de sécurité
        val cleField = TextField()
        cleField.promptText = "🔑 Clé de sécurité"
        cleField.prefWidth = 300.0
        cleField.prefHeight = 50.0
        cleField.style = """
            -fx-background-color: rgba(255, 255, 255, 0.9);
            -fx-background-radius: 25;
            -fx-border-radius: 25;
            -fx-font-size: 16px;
            -fx-padding: 0 25 0 25;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 8, 0, 0, 3);
            -fx-border-color: transparent;
            -fx-alignment: center;
        """.trimIndent()

        infoContainer.children.addAll(joueurInfoLabel, cleField)

        // Container pour les boutons
        val buttonContainer = HBox(20.0)
        buttonContainer.alignment = Pos.CENTER
        buttonContainer.padding = Insets(20.0, 40.0, 30.0, 40.0)

        val btnConnexion = Button("🔗 Se connecter")
        btnConnexion.prefWidth = 150.0
        btnConnexion.prefHeight = 45.0
        btnConnexion.style = """
            -fx-background-color: linear-gradient(45deg, #11998e, #38ef7d);
            -fx-text-fill: black;
            -fx-background-radius: 25;
            -fx-font-size: 14px;
            -fx-font-weight: bold;
            -fx-cursor: hand;
            -fx-effect: dropshadow(gaussian, rgba(17,153,142,0.4), 8, 0, 0, 3);
        """.trimIndent()

        val btnAnnuler = Button("❌ Annuler")
        btnAnnuler.prefWidth = 150.0
        btnAnnuler.prefHeight = 45.0
        btnAnnuler.style = """
            -fx-background-color: linear-gradient(45deg, #FC466B, #3F5EFB);
            -fx-text-fill: black;
            -fx-background-radius: 25;
            -fx-font-size: 14px;
            -fx-font-weight: bold;
            -fx-cursor: hand;
            -fx-effect: dropshadow(gaussian, rgba(252,70,107,0.4), 8, 0, 0, 3);
        """.trimIndent()

        // Effets hover
        btnConnexion.setOnMouseEntered {
            btnConnexion.style = btnConnexion.style + "-fx-scale-x: 1.05; -fx-scale-y: 1.05;"
        }
        btnConnexion.setOnMouseExited {
            btnConnexion.style = btnConnexion.style.replace("-fx-scale-x: 1.05; -fx-scale-y: 1.05;", "")
        }

        btnAnnuler.setOnMouseEntered {
            btnAnnuler.style = btnAnnuler.style + "-fx-scale-x: 1.05; -fx-scale-y: 1.05;"
        }
        btnAnnuler.setOnMouseExited {
            btnAnnuler.style = btnAnnuler.style.replace("-fx-scale-x: 1.05; -fx-scale-y: 1.05;", "")
        }

        // Gestion des événements
        btnConnexion.setOnAction {
            val cleSecurite = cleField.text.trim()
            if (cleSecurite.isEmpty()) {
                showErrorAlert("Erreur", "Veuillez entrer la clé de sécurité")
                return@setOnAction
            }

            try {
                // Création de l'IdentificationJoueur avec la clé telle quelle (peut être numérique ou alphanumérique)
                val identificationJoueur = info.but1.sae2025.data.IdentificationJoueur(idJoueur, cleSecurite)

                // Création du joueur avec les informations complètes
                modele.joueur = JoueurV2(nom, prenom, identificationJoueur)

                // Message de succès dans le terminal
                println("✅ Connexion réussie au joueur: $prenom $nom")
                println("   - ID: $idJoueur")
                println("   - Clé de sécurité: $cleSecurite")

                // Fermeture des fenêtres
                connexionDialog.close()
                parentDialog.close()

                // Affichage du message de succès
                showAlert("Connexion réussie", "Vous êtes maintenant connecté en tant que $prenom $nom")

            } catch (e: Exception) {
                showErrorAlert("Erreur de connexion", "Impossible de se connecter au joueur:\n${e.message}")
                println("❌ Erreur lors de la connexion: ${e.message}")
            }
        }

        btnAnnuler.setOnAction {
            connexionDialog.close()
            println("🚫 Connexion annulée pour le joueur: $prenom $nom (ID: $idJoueur)")
        }

        // Permet de valider avec Entrée
        cleField.setOnAction { btnConnexion.fire() }

        buttonContainer.children.addAll(btnConnexion, btnAnnuler)
        mainContainer.children.addAll(headerContainer, infoContainer, buttonContainer)

        // Création de la scène
        val scene = Scene(mainContainer, 450.0, 350.0)
        connexionDialog.scene = scene

        // Focus sur le champ de texte
        cleField.requestFocus()

        connexionDialog.showAndWait()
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
                updatePlayersList(playersContainer, nouvelleListeJoueurs, dialog)
            } catch (e: Exception) {
                showErrorAlert("Erreur", "Impossible d'actualiser la liste des joueurs: ${e.message}")
            }
        }

        btnFermer.setOnAction { dialog.close() }

        buttonContainer.children.addAll(btnActualiser, btnFermer)
        return buttonContainer
    }

    private fun handleSearch(searchText: String, listeJoueurs: List<Int>, playersScrollPane: ScrollPane, dialog: Stage) {
        val playersContainer = playersScrollPane.content as VBox

        if (searchText.isBlank()) {
            updatePlayersList(playersContainer, listeJoueurs, dialog)
            return
        }

        val filteredPlayers = mutableListOf<Int>()
        val searchQuery = searchText.lowercase()

        listeJoueurs.forEach { idJoueur ->
            try {
                val joueur = modele.server.requeteJoueur(idJoueur)

                // Utilisation des propriétés Kotlin au lieu de la réflexion
                val nom = joueur.nom
                val prenom = joueur.prenom

                if (idJoueur.toString().contains(searchQuery)) {
                    filteredPlayers.add(idJoueur)
                }
                else if (prenom.lowercase().contains(searchQuery) ||
                    nom.lowercase().contains(searchQuery)) {
                    filteredPlayers.add(idJoueur)
                }
            } catch (e: Exception) {
                // Inclusion par ID même en cas d'erreur
                if (idJoueur.toString().contains(searchQuery)) {
                    filteredPlayers.add(idJoueur)
                }
            }
        }

        if (filteredPlayers.isNotEmpty()) {
            updatePlayersList(playersContainer, filteredPlayers, dialog)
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