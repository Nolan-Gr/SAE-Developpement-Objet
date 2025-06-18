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
import javafx.scene.input.MouseEvent
import javafx.event.EventHandler
import java.net.URLEncoder

class PartieVue : HBox() {
    // Boutons avec nouveaux styles
    val sendButton = Button("Envoyer").apply { style = actionButtonStyle("#4facfe", "#00f2fe") }
    val yesButton = Button("Oui").apply { style = actionButtonStyle("#38ef7d", "#11998e") }
    val noButton = Button("Non").apply { style = actionButtonStyle("#ff758c", "#ff7eb3") }
    val guessButton = Button("Deviner").apply { style = actionButtonStyle("#667eea", "#764ba2") }
    val neSaisPasButton = Button("Je ne sais pas").apply { style = actionButtonStyle("#f6d365", "#fda085") }
    val historyButton = Button("Historique").apply { style = actionButtonStyle("#a18cd1", "#fbc2eb") }
    val getreponse = Button("Voir Réponse").apply { style = actionButtonStyle("#c471f5", "#fa71cd") }
    val getquestion = Button("Voir Question").apply { style = actionButtonStyle("#48c6ef", "#6f86d6") }

    var historiquequestion = VBox().apply {
        style = """
            -fx-background-color: rgba(255, 255, 255, 0.15);
            -fx-background-radius: 15;
            -fx-padding: 15;
            -fx-spacing: 10;
        """
    }

    var labelhistorique = Label("").apply {
        style = """
            -fx-text-fill: white;
            -fx-font-size: 14px;
            -fx-wrap-text: true;
        """
    }

    private var imagePerso = ImageView(Image("http://172.26.69.145:8080/resources/but1/IUT_Nantes.jpg")).apply {
        fitWidth = 250.0
        fitHeight = 300.0
        isPreserveRatio = true
        style = """
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 15, 0, 0, 5);
            -fx-border-radius: 15;
            -fx-background-radius: 15;
        """
    }

    private val panneauGauche = VBox(20.0).apply {
        alignment = Pos.CENTER
        padding = Insets(20.0)
    }

    private val panneauDroite = VBox(20.0).apply {
        alignment = Pos.TOP_CENTER
        padding = Insets(20.0)
    }

    var questionField = TextField().apply {
        style = modernTextFieldStyle()
        promptText = "Posez votre question..."
    }

    val questionBox = TextField().apply {
        style = modernTextFieldStyle()
        isEditable = false
    }

    val gridPane = GridPane().apply {
        style = """
            -fx-background-color: rgba(255, 255, 255, 0.1);
            -fx-background-radius: 20;
            -fx-padding: 15;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 15, 0, 0, 5);
        """
    }

    // Variables pour la gestion de la sélection
    private var selectionMode = true
    private var personnageSelectionne = false
    private var controleurSelection: ((Int, Int) -> Unit)? = null

    // Labels avec nouveaux styles
    private val statusLabel = Label("Initialisation...").apply {
        style = """
            -fx-font-size: 18px;
            -fx-font-weight: bold;
            -fx-text-fill: white;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 5, 0, 0, 1);
        """
    }

    val instructionLabel = Label("Cliquez sur un personnage pour le sélectionner").apply {
        style = """
            -fx-font-size: 14px;
            -fx-text-fill: rgba(255,255,255,0.8);
            -fx-padding: 5 0 10 0;
        """
    }

    init {
        // Style global de la vue
        background = Background(BackgroundFill(
            LinearGradient(0.0, 0.0, 1.0, 1.0, true, CycleMethod.NO_CYCLE,
                Stop(0.0, Color.web("#141e30")),
                Stop(1.0, Color.web("#243b55"))
            ), CornerRadii.EMPTY, Insets.EMPTY
        ))

        spacing = 30.0
        padding = Insets(25.0)
        alignment = Pos.CENTER

        // Configuration des panneaux
        panneauGauche.style = """
            -fx-background-color: rgba(0,0,0,0.2);
            -fx-background-radius: 25;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 5);
        """

        panneauDroite.style = """
            -fx-background-color: rgba(0,0,0,0.2);
            -fx-background-radius: 25;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 5);
        """
        historiquequestion.children.add(labelhistorique)
        // Organisation initiale - Modifié selon les demandes
        panneauDroite.children.addAll(
            statusLabel,
            instructionLabel,
            imagePerso,
            createVerticalButtonColumn(guessButton, neSaisPasButton), // Changé pour vertical
            historyButton,
            questionBox,
            createButtonRow(getreponse, getquestion),
            historiquequestion,
            createButtonRow(yesButton, noButton)
        )

        panneauGauche.children.addAll(
            gridPane,
            HBox(10.0, questionField, sendButton).apply {
                alignment = Pos.CENTER
            }
        )

        children.addAll(panneauGauche, panneauDroite)
    }

    private fun createButtonRow(vararg buttons: Button): HBox {
        return HBox(15.0, *buttons).apply {
            alignment = Pos.CENTER
            padding = Insets(10.0)
        }
    }

    private fun createVerticalButtonColumn(vararg buttons: Button): VBox {
        return VBox(10.0, *buttons).apply {
            alignment = Pos.CENTER
            padding = Insets(10.0)
        }
    }

    private fun actionButtonStyle(startColor: String, endColor: String): String {
        return """
            -fx-background-color: linear-gradient(to right, $startColor, $endColor);
            -fx-text-fill: white;
            -fx-font-weight: bold;
            -fx-font-size: 14px;
            -fx-padding: 8 20;
            -fx-background-radius: 25;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 8, 0, 0, 2);
            -fx-cursor: hand;
        """
    }

    private fun modernTextFieldStyle(): String {
        return """
            -fx-background-color: rgba(255, 255, 255, 0.9);
            -fx-background-radius: 25;
            -fx-border-radius: 25;
            -fx-font-size: 14px;
            -fx-padding: 8 20;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);
        """
    }

    // ... (le reste du code reste inchangé)
    fun creerGrille(personnages: List<List<info.but1.sae2025.data.Personnage>>): List<List<info.but1.sae2025.data.Personnage>> {
        gridPane.children.clear()
        gridPane.columnConstraints.clear()
        gridPane.rowConstraints.clear()

        statusLabel.text = if (selectionMode) "Sélectionnez votre personnage" else "Partie en cours"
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
                        style = "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);"
                    }

                    val container = VBox(5.0).apply {
                        alignment = Pos.CENTER
                        children.addAll(
                            imageView,
                            Label(personnage.prenom ?: "").apply { style = "-fx-text-fill: white; -fx-font-size: 12px;" },
                            Label(personnage.nom ?: "").apply { style = "-fx-text-fill: white; -fx-font-size: 12px;" }
                        )
                        style = """
                            -fx-background-color: rgba(255, 255, 255, 0.1);
                            -fx-background-radius: 10;
                            -fx-border-color: rgba(255, 255, 255, 0.2);
                            -fx-border-radius: 10;
                            -fx-border-width: 1;
                            -fx-padding: 5;
                            -fx-cursor: hand;
                        """

                        if (selectionMode) {
                            onMouseClicked = EventHandler { _ ->
                                if (!personnageSelectionne) {
                                    onPersonnageClick(i, j, personnage, encode)
                                }
                            }
                            onMouseEntered = EventHandler {
                                style = """
                                    -fx-background-color: rgba(255, 255, 255, 0.2);
                                    -fx-border-color: rgba(255, 255, 255, 0.4);
                                    -fx-border-width: 2;
                                    -fx-effect: dropshadow(gaussian, rgba(255,255,255,0.3), 10, 0, 0, 3);
                                """
                            }
                            onMouseExited = EventHandler {
                                if (!personnageSelectionne) {
                                    style = """
                                        -fx-background-color: rgba(255, 255, 255, 0.1);
                                        -fx-border-color: rgba(255, 255, 255, 0.2);
                                        -fx-border-width: 1;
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

        return personnages
    }

    private fun onPersonnageClick(ligne: Int, colonne: Int, personnage: info.but1.sae2025.data.Personnage, encodedUrl: String) {
        personnageSelectionne = true
        updateImagePerso("http://172.26.69.145:8080/resources/but1/$encodedUrl")
        statusLabel.text = "Personnage sélectionné: ${personnage.prenom} ${personnage.nom}"
        instructionLabel.text = "En attente de l'adversaire..."
        desactiverClicsGrille()
        controleurSelection?.invoke(ligne, colonne)
    }

    private fun desactiverClicsGrille() {
        gridPane.children.filterIsInstance<VBox>().forEach {
            it.onMouseClicked = null
            it.style = """
                -fx-background-color: rgba(255, 255, 255, 0.05);
                -fx-border-color: rgba(255, 255, 255, 0.1);
                -fx-border-width: 1;
                -fx-opacity: 0.8;
            """
        }
    }

    fun activerModeJeu() {
        selectionMode = false
        instructionLabel.isVisible = false
        statusLabel.text = "Partie en cours"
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

    fun updateStatus(message: String, purple: Color) {
        statusLabel.text = message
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

    fun setTourActif(actif: Boolean) {
        guessButton.isDisable = !actif
        neSaisPasButton.isDisable = !actif
        updateStatus(if (actif) "À vous de jouer!" else "Attente adversaire...", Color.PURPLE)
    }

    fun resetQuestionField() {
        questionField.text = ""
        questionField.isVisible = true
        sendButton.isVisible = true
    }
}