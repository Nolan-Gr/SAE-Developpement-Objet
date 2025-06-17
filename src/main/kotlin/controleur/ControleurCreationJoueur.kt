package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Scene
import javafx.scene.control.*
import javafx.scene.layout.*
import javafx.stage.Modality
import javafx.stage.Stage
import modele.JoueurV2
import modele.ModelePartie
import vue.AccueilVue

class ControleurCreationJoueur(vue : AccueilVue, model : ModelePartie) : EventHandler<ActionEvent> {
    private val vue : AccueilVue
    private val model : ModelePartie

    init {
        this.vue = vue
        this.model = model
    }

    override fun handle(event : ActionEvent){
        val nom = vue.nomField.text.trim()
        val prenom = vue.prenomField.text.trim()

        if (nom.isEmpty() || prenom.isEmpty()) {
            showErrorAlert("Erreur", "Veuillez remplir tous les champs (nom et prénom)")
            return
        }

        try {
            val identificationJoueur = model.server.requeteCreationJoueur(nom, prenom)
            model.joueur = JoueurV2(nom, prenom, identificationJoueur)

            afficherInformationsJoueur(nom, prenom, identificationJoueur)

            vue.nomField.clear()
            vue.prenomField.clear()

            println("✅ Joueur créé avec succès: $prenom $nom (ID: ${identificationJoueur.id}, Clé: ${identificationJoueur.cle})")

        } catch (e: Exception) {
            showErrorAlert("Erreur de création", "Impossible de créer le joueur: ${e.message}")
            println("❌ Erreur lors de la création du joueur: ${e.message}")
        }
    }



    private fun afficherInformationsJoueur(nom: String, prenom: String, identificationJoueur: Any) {
        val dialog = Stage()
        dialog.initModality(Modality.APPLICATION_MODAL)
        dialog.title = "Joueur créé avec succès"
        dialog.isResizable = false

        val mainContainer = VBox()
        mainContainer.style = """
            -fx-background-color: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 10);
        """.trimIndent()

        val headerContainer = VBox(15.0)
        headerContainer.padding = Insets(30.0, 40.0, 20.0, 40.0)
        headerContainer.alignment = Pos.CENTER

        val titre = Label("🎉 Joueur créé avec succès !")
        titre.style = """
            -fx-font-size: 24px; 
            -fx-font-weight: bold; 
            -fx-text-fill: white;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 3, 0, 2, 2);
        """.trimIndent()

        headerContainer.children.add(titre)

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

        try {
            val idJoueur = identificationJoueur::class.java.getMethod("getId").invoke(identificationJoueur)
            val cleSecurite = identificationJoueur::class.java.getMethod("getCle").invoke(identificationJoueur)

            val prenomLabel = createInfoLabel("👤 Prénom:", prenom)
            val nomLabel = createInfoLabel("📝 Nom:", nom)
            val idLabel = createInfoLabel("🆔 ID Joueur:", idJoueur.toString())
            val cleLabel = createInfoLabel("🔐 Clé de sécurité:", cleSecurite.toString())

            infoContainer.children.addAll(prenomLabel, nomLabel, idLabel, cleLabel)

            println("🔍 Debug - ID récupéré: $idJoueur, Clé récupérée: $cleSecurite")

        } catch (e: Exception) {
            val errorLabel = Label("❌ Erreur lors de la récupération des informations: ${e.message}")
            errorLabel.style = """
                -fx-font-size: 14px;
                -fx-text-fill: #ff6b6b;
                -fx-font-weight: bold;
            """.trimIndent()
            infoContainer.children.add(errorLabel)

            println("❌ Debug - Erreur récupération infos: ${e.message}")
            println("🔍 Debug - Type de l'objet: ${identificationJoueur::class.java.name}")
            println("🔍 Debug - Méthodes disponibles: ${identificationJoueur::class.java.methods.map { it.name }}")
            println("🔍 Debug - Champs disponibles: ${identificationJoueur::class.java.declaredFields.map { it.name }}")
        }

        val buttonContainer = HBox(20.0)
        buttonContainer.alignment = Pos.CENTER
        buttonContainer.padding = Insets(20.0, 40.0, 30.0, 40.0)

        val btnFermer = Button("✅ Fermer")
        btnFermer.prefWidth = 150.0
        btnFermer.prefHeight = 45.0
        btnFermer.style = """
            -fx-background-color: linear-gradient(45deg, #4ECDC4, #44A08D);
            -fx-text-fill: white;
            -fx-background-radius: 25;
            -fx-font-size: 14px;
            -fx-font-weight: bold;
            -fx-cursor: hand;
            -fx-effect: dropshadow(gaussian, rgba(78,205,196,0.4), 8, 0, 0, 3);
        """.trimIndent()

        btnFermer.setOnMouseEntered {
            btnFermer.style = btnFermer.style + "-fx-scale-x: 1.05; -fx-scale-y: 1.05;"
        }
        btnFermer.setOnMouseExited {
            btnFermer.style = btnFermer.style.replace("-fx-scale-x: 1.05; -fx-scale-y: 1.05;", "")
        }

        btnFermer.setOnAction { dialog.close() }

        buttonContainer.children.add(btnFermer)

        mainContainer.children.addAll(headerContainer, infoContainer, buttonContainer)

        val scene = Scene(mainContainer, 550.0, 500.0)
        dialog.scene = scene
        dialog.showAndWait()
    }

    private fun createInfoLabel(label: String, value: String): VBox {
        val container = VBox(5.0)
        container.alignment = Pos.CENTER_LEFT
        container.padding = Insets(8.0)

        val labelText = Label(label)
        labelText.style = """
            -fx-font-size: 14px;
            -fx-font-weight: bold;
            -fx-text-fill: black;
        """.trimIndent()

        val valueText = Label(value)
        valueText.style = """
            -fx-font-size: 14px;
            -fx-text-fill: black;
            -fx-background-color: rgba(255, 255, 255, 0.8);
            -fx-background-radius: 10;
            -fx-padding: 8 12 8 12;
        """.trimIndent()

        valueText.isWrapText = true
        valueText.maxWidth = 400.0

        container.children.addAll(labelText, valueText)
        return container
    }

    private fun showErrorAlert(title: String, message: String) {
        val alert = Alert(Alert.AlertType.ERROR)
        alert.title = title
        alert.headerText = null
        alert.contentText = message
        alert.showAndWait()
    }
}