package vue

import controleur.ControleurPerdant
import javafx.event.ActionEvent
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

    val sendButton = Button("Envoyer")
    val yesButton = Button("Oui")
    val noButton = Button("Non")
    val guessButton = Button("Devinez personnage")
    val neSaisPasButton = Button("Je ne sais pas")
    val historyButton = Button("Voir historique")
    val getreponse = Button("VoirReponse")
    val getquestion = Button("VoirQuestion")
    var historiquequestion = VBox()
    var labelhistorique = Label("")
    private var imagePerso = ImageView(Image("http://172.26.69.145:8080/resources/but1/IUT_Nantes.jpg")).apply {
        fitWidth = 150.0
        fitHeight = 200.0
        isPreserveRatio = true
    }
    private val panneauGauche = VBox()
    private val panneauDroite = VBox()

    var questionField = TextField()
    val questionBox = TextField()
    val gridPane = GridPane()
    var xfield = TextField()
    val yfield = TextField()

    // Variables pour la gestion de la sélection
    private var selectionMode = true
    private var personnageSelectionne = false
    private var controleurSelection: ((Int, Int) -> Unit)? = null

    // Label pour le statut et les instructions
    private val statusLabel = Label("Initialisation...").apply {
        font = Font.font("Arial", FontWeight.BOLD, 14.0)
        textFill = Color.BLUE
    }

    val instructionLabel = Label("Cliquez sur un personnage pour le sélectionner").apply {
        font = Font.font("Arial", FontWeight.NORMAL, 12.0)
        textFill = Color.DARKBLUE
        padding = Insets(5.0)
    }

    init {
        this.spacing = 75.0
        this.padding = Insets(20.0)
        this.style = "-fx-background-color: #f0f0f0;"

        panneauDroite.children.addAll(statusLabel, instructionLabel)
    }

    fun creerGrille(personnages: List<List<info.but1.sae2025.data.Personnage>>): List<List<info.but1.sae2025.data.Personnage>> {
        // Réinitialiser si en mode jeu
        if (!selectionMode) {
            personnageSelectionne = false
            desactiverClicsGrille()
        }

        gridPane.children.clear()
        gridPane.columnConstraints.clear()
        gridPane.rowConstraints.clear()

        statusLabel.text = if (selectionMode) "Sélectionnez votre personnage" else "Grille chargée"
        statusLabel.textFill = if (selectionMode) Color.BLUE else Color.GREEN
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
                        fitWidth = 100.0
                        fitHeight = 100.0
                    }

                    val container = VBox().apply {
                        children.addAll(imageView, Label(personnage.prenom ?: ""), Label(personnage.nom ?: ""))
                        style = "-fx-border-color: lightgray; -fx-border-width: 2;"

                        if (selectionMode) {
                            onMouseClicked = EventHandler { _ ->
                                if (!personnageSelectionne) {
                                    onPersonnageClick(i, j, personnage, encode)
                                }
                            }
                            onMouseEntered = EventHandler {
                                style = "-fx-border-color: blue; -fx-border-width: 3; -fx-background-color: lightblue;"
                            }
                            onMouseExited = EventHandler {
                                if (!personnageSelectionne) {
                                    style = "-fx-border-color: lightgray; -fx-border-width: 2;"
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
            val questionContainer = HBox(questionField, sendButton)
            panneauGauche.children.addAll(gridPane, questionContainer)
            historiquequestion.children.add(labelhistorique)
            panneauDroite.children.addAll(imagePerso, HBox(guessButton, neSaisPasButton), historyButton, questionBox, xfield, yfield, getreponse, getquestion, historiquequestion, HBox(yesButton, noButton))
            children.addAll(panneauGauche, panneauDroite)
        }

        return personnages
    }

    private fun onPersonnageClick(ligne: Int, colonne: Int, personnage: info.but1.sae2025.data.Personnage, encodedUrl: String) {
        personnageSelectionne = true
        updateImagePerso("http://172.26.69.145:8080/resources/but1/$encodedUrl")
        statusLabel.text = "Personnage sélectionné: ${personnage.prenom} ${personnage.nom}"
        statusLabel.textFill = Color.GREEN
        instructionLabel.text = "En attente de l'adversaire..."
        desactiverClicsGrille()
        controleurSelection?.invoke(ligne, colonne)
    }

    private fun desactiverClicsGrille() {
        gridPane.children.filterIsInstance<VBox>().forEach {
            it.onMouseClicked = null
            it.style = "-fx-border-color: lightgray; -fx-border-width: 1;"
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
        // Désactiver complètement le mode sélection
        selectionMode = false
        personnageSelectionne = true

        // Recréer la grille
        creerGrille(grille)

        // Mettre à jour le statut
        statusLabel.text = "Grille adverse chargée"
        statusLabel.textFill = Color.PURPLE
        instructionLabel.isVisible = false
    }

    fun fixeControleurBouton(bouton: Button, action: EventHandler<ActionEvent>) {
        bouton.onAction = action
    }

    fun fixeControlleurGrille(controleur: EventHandler<MouseEvent>) {
        for (node in gridPane.getChildren()) {
            if (node is VBox) {
                val vbox = node
                vbox.setOnMouseClicked(controleur)
            }
        }
    }
}