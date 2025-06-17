package vue

import javafx.event.ActionEvent
import javafx.event.EventHandler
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
import java.net.URLEncoder

class PartieVue : HBox() {

    val sendButton = Button("Envoyer")
    val yesButton = Button("Oui")
    val noButton = Button("Non")
    private val guessButton = Button("Devinez personnage")
    private val neSaisPasButton = Button("Je ne sais pas")
    private val historyButton = Button("Voir historique")
    val choixpersonnage = Button("Choisir un personnage")
    private var imagePerso = ImageView(Image("http://172.26.69.145:8080/resources/but1/IUT_Nantes.jpg")).apply {
        fitWidth = 150.0
        fitHeight = 200.0
        isPreserveRatio = true
    }
    private val panneauGauche = VBox()
    private val panneauDroite = VBox()

    val questionField = TextField()
    private val questionBox = TextField()
    val gridPane = GridPane()

    // Ajout d'un label de statut pour informer l'utilisateur
    private val statusLabel = Label("Initialisation...").apply {
        font = Font.font("Arial", FontWeight.BOLD, 14.0)
        textFill = Color.BLUE
    }

    init {
        this.spacing = 75.0
        this.padding = Insets(20.0)
        this.style = "-fx-background-color: #f0f0f0;"
        guessButton.setOnAction {
            updateImagePerso("http://172.26.69.145:8080/resources/but1/LANDREAU_Louison.jpg")
        }

        // Ajouter le label de statut en haut
        panneauDroite.children.add(0, statusLabel)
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
            reponseContainer.children.addAll(yesButton, noButton, choixpersonnage)

            // S'assurer que l'image est à la bonne position (après le label de statut)
            panneauDroite.children.addAll(imagePerso, guessContainer, historyButton, questionBox, reponseContainer)

            this.children.addAll(panneauGauche, panneauDroite)
        }

        // Mettre à jour le statut
        statusLabel.text = "Grille chargée - $personnagesAjoutes personnages"
        statusLabel.textFill = Color.GREEN

        return personnages
    }

    fun updateImagePerso(lien : String) {
        try {
            val newImagePerso = ImageView(Image(lien)).apply {
                fitWidth = 150.0
                fitHeight = 200.0
                isPreserveRatio = true
            }
            // Trouver l'index de l'image dans le panneau droit (après le label de statut)
            val imageIndex = panneauDroite.children.indexOfFirst { it is ImageView }
            if (imageIndex != -1) {
                panneauDroite.children[imageIndex] = newImagePerso
            }
            this.children.setAll(panneauGauche, panneauDroite)
        } catch (e: Exception) {
            println("Erreur lors de la mise à jour de l'image: ${e.message}")
        }
    }

    fun fixeControleurBouton(bouton: Button, action: EventHandler<ActionEvent>) {
        bouton.onAction = action
    }

    fun updateStatus(message: String, color: Color = Color.BLACK) {
        statusLabel.text = message
        statusLabel.textFill = color
    }
}