package vue

import javafx.geometry.Insets
import javafx.scene.control.Button
import javafx.scene.control.TextField
import javafx.scene.image.ImageView
import javafx.scene.layout.*
import javafx.scene.control.Label
import javafx.scene.image.Image
import javafx.scene.paint.Color
import javafx.scene.text.Font
import javafx.scene.text.FontWeight
import javafx.scene.input.MouseEvent
import javafx.event.EventHandler
import java.net.URLEncoder

class PartieVue : HBox() {

    private val sendButton = Button("Envoyer")
    private val yesButton = Button("Oui")
    private val noButton = Button("Non")
    private val guessButton = Button("Devinez personnage")
    private val neSaisPasButton = Button("Je ne sais pas")
    private val historyButton = Button("Voir historique")
    private var imagePerso = ImageView(Image("http://172.26.69.145:8080/resources/but1/IUT_Nantes.jpg")).apply {
        fitWidth = 150.0
        fitHeight = 200.0
        isPreserveRatio = true
    }
    private val panneauGauche = VBox()
    private val panneauDroite = VBox()

    private val questionField = TextField()
    private val questionBox = TextField()
    val gridPane = GridPane()

    // Variables pour la gestion de la sélection
    private var selectionMode = true
    private var personnageSelectionne = false
    private var controleurSelection: ((Int, Int) -> Unit)? = null

    // Ajout d'un label de statut pour informer l'utilisateur
    private val statusLabel = Label("Initialisation...").apply {
        font = Font.font("Arial", FontWeight.BOLD, 14.0)
        textFill = Color.BLUE
    }

    // Label pour les instructions de sélection
    private val instructionLabel = Label("Cliquez sur un personnage pour le sélectionner").apply {
        font = Font.font("Arial", FontWeight.NORMAL, 12.0)
        textFill = Color.DARKBLUE
        padding = Insets(5.0)
    }

    init {
        this.spacing = 75.0
        this.padding = Insets(20.0)
        this.style = "-fx-background-color: #f0f0f0;"

        // Ajouter les labels de statut et d'instruction en haut
        panneauDroite.children.addAll(statusLabel, instructionLabel)
    }

    fun creerGrille(personnages: List<List<info.but1.sae2025.data.Personnage>>): List<List<info.but1.sae2025.data.Personnage>> {

        // Nettoyer la grille existante
        gridPane.children.clear()
        gridPane.columnConstraints.clear()
        gridPane.rowConstraints.clear()

        // Mettre à jour le statut
        statusLabel.text = "Chargement de la grille..."
        statusLabel.textFill = Color.ORANGE

        // Définir les contraintes pour 6 colonnes et 4 lignes
        for (i in 0 until 6) {
            val columnConstraints = ColumnConstraints()
            columnConstraints.percentWidth = 100.0 / 6
            gridPane.columnConstraints.add(columnConstraints)
        }

        for (i in 0 until 4) {
            val rowConstraints = RowConstraints()
            rowConstraints.percentHeight = 100.0 / 4
            gridPane.rowConstraints.add(rowConstraints)
        }

        // Ajouter des images dans la grille
        var personnagesAjoutes = 0
        for (i in 0 until 4) {
            for (j in 0 until 6) {
                if (i < personnages.size && j < personnages[i].size) {
                    val personnage = personnages[i][j]
                    if (personnage != null) {
                        try {
                            val encode = URLEncoder.encode(personnage.url, "UTF-8")
                            val imageview = ImageView(Image("http://172.26.69.145:8080/resources/but1/"+encode))
                            imageview.fitWidth = 100.0
                            imageview.fitHeight = 100.0

                            val container = VBox()
                            container.children.addAll(
                                imageview,
                                Label(personnage.prenom ?: ""),
                                Label(personnage.nom ?: "")
                            )

                            // Ajouter la gestion du clic pour la sélection
                            if (selectionMode) {
                                container.style = "-fx-border-color: lightgray; -fx-border-width: 2; -fx-cursor: hand;"
                                container.onMouseClicked = EventHandler<MouseEvent> { event ->
                                    onPersonnageClick(i, j, personnage, encode)
                                }

                                // Effet de survol
                                container.onMouseEntered = EventHandler<MouseEvent> {
                                    container.style = "-fx-border-color: blue; -fx-border-width: 3; -fx-cursor: hand; -fx-background-color: lightblue;"
                                }
                                container.onMouseExited = EventHandler<MouseEvent> {
                                    if (!personnageSelectionne) {
                                        container.style = "-fx-border-color: lightgray; -fx-border-width: 2; -fx-cursor: hand;"
                                    }
                                }
                            }

                            gridPane.add(container, j, i)
                            personnagesAjoutes++
                        } catch (e: Exception) {
                            println("Erreur lors du chargement de l'image pour ${personnage.prenom} ${personnage.nom}: ${e.message}")
                        }
                    }
                }
            }
        }

        // Construire l'interface seulement si ce n'est pas déjà fait
        if (panneauGauche.children.isEmpty()) {
            val questionContainer = HBox()
            questionContainer.children.addAll(questionField, sendButton)
            panneauGauche.children.addAll(gridPane, questionContainer)

            val guessContainer = HBox()
            guessContainer.children.addAll(guessButton, neSaisPasButton)
            val reponseContainer = HBox()
            reponseContainer.children.addAll(yesButton, noButton)

            // S'assurer que l'image est à la bonne position (après les labels)
            panneauDroite.children.addAll(imagePerso, guessContainer, historyButton, questionBox, reponseContainer)

            this.children.addAll(panneauGauche, panneauDroite)
        }

        // Mettre à jour le statut
        if (selectionMode) {
            statusLabel.text = "Sélectionnez votre personnage"
            statusLabel.textFill = Color.BLUE
            instructionLabel.isVisible = true
        } else {
            statusLabel.text = "Grille chargée - $personnagesAjoutes personnages"
            statusLabel.textFill = Color.GREEN
            instructionLabel.isVisible = false
        }

        return personnages
    }

    private fun onPersonnageClick(ligne: Int, colonne: Int, personnage: info.but1.sae2025.data.Personnage, encodedUrl: String) {
        if (!personnageSelectionne && selectionMode) {
            // Marquer comme sélectionné
            personnageSelectionne = true

            // Mettre à jour l'image principale
            updateImagePerso("http://172.26.69.145:8080/resources/but1/$encodedUrl")

            // Mettre à jour le statut
            statusLabel.text = "Personnage sélectionné: ${personnage.prenom} ${personnage.nom}"
            statusLabel.textFill = Color.GREEN
            instructionLabel.text = "En attente de l'adversaire..."

            // Désactiver tous les clics sur la grille
            desactiverClicsGrille()

            // Appeler le contrôleur pour notifier la sélection
            controleurSelection?.invoke(ligne, colonne)

            println("Personnage sélectionné: ${personnage.prenom} ${personnage.nom} (${ligne}, ${colonne})")
        }
    }

    private fun desactiverClicsGrille() {
        for (node in gridPane.children) {
            if (node is VBox) {
                node.onMouseClicked = null
                node.onMouseEntered = null
                node.onMouseExited = null
                node.style = "-fx-border-color: lightgray; -fx-border-width: 1;"
            }
        }
    }

    fun activerModeJeu() {
        selectionMode = false
        instructionLabel.isVisible = false
        statusLabel.text = "Partie en cours"
        statusLabel.textFill = Color.GREEN
        desactiverClicsGrille()
    }

    fun setControleurSelection(controleur: (Int, Int) -> Unit) {
        this.controleurSelection = controleur
    }

    fun afficherAttenteAdversaire() {
        statusLabel.text = "En attente de l'adversaire..."
        statusLabel.textFill = Color.ORANGE
        instructionLabel.text = "L'adversaire sélectionne son personnage..."
    }

    fun updateImagePerso(lien : String) {
        try {
            val newImagePerso = ImageView(Image(lien)).apply {
                fitWidth = 150.0
                fitHeight = 200.0
                isPreserveRatio = true
            }
            // Trouver l'index de l'image dans le panneau droit
            val imageIndex = panneauDroite.children.indexOfFirst { it is ImageView }
            if (imageIndex != -1) {
                panneauDroite.children[imageIndex] = newImagePerso
                imagePerso = newImagePerso
            }
        } catch (e: Exception) {
            println("Erreur lors de la mise à jour de l'image: ${e.message}")
        }
    }

    fun updateStatus(message: String, color: Color = Color.BLACK) {
        statusLabel.text = message
        statusLabel.textFill = color
    }

    fun isPersonnageSelectionne(): Boolean {
        return personnageSelectionne
    }

    fun resetSelection() {
        personnageSelectionne = false
        selectionMode = true
    }
}