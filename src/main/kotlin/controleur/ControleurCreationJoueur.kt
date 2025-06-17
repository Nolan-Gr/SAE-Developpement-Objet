package controleur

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
import javafx.stage.Modality
import javafx.stage.Stage
import javafx.stage.StageStyle
import modele.JoueurV2
import modele.ModelePartie
import vue.AccueilVue

class ControleurCreationJoueur(private val vue: AccueilVue, private val model: ModelePartie) : EventHandler<ActionEvent> {

    override fun handle(event: ActionEvent) {
        val nom = vue.nomField.text.trim()
        val prenom = vue.prenomField.text.trim()

        if (nom.isEmpty() || prenom.isEmpty()) {
            showStyledErrorAlert("Champs manquants", "Veuillez remplir tous les champs (nom et prénom)")
            return
        }

        try {
            val identificationJoueur = model.server.requeteCreationJoueur(nom, prenom)
            model.joueur = JoueurV2(nom, prenom, identificationJoueur)

            showSuccessDialog(nom, prenom, identificationJoueur)
            clearFields()

            println("✅ Joueur créé: $prenom $nom (ID: ${identificationJoueur.id}, Clé: ${identificationJoueur.cle})")
        } catch (e: Exception) {
            showStyledErrorAlert("Erreur de création", "Impossible de créer le joueur: ${e.message}")
            println("❌ Erreur création joueur: ${e.stackTraceToString()}")
        }
    }

    private fun showSuccessDialog(nom: String, prenom: String, identificationJoueur: Any) {
        val dialog = Stage().apply {
            initModality(Modality.APPLICATION_MODAL)
            initStyle(StageStyle.UTILITY)
            title = "Création de joueur réussie"
            isResizable = false
            minWidth = 700.0
            minHeight = 620.0
        }

        val gradient = LinearGradient(
            0.0, 0.0, 1.0, 1.0, true, CycleMethod.NO_CYCLE,
            Stop(0.0, Color.web("#667eea")),
            Stop(1.0, Color.web("#764ba2"))
        )

        val root = VBox(25.0).apply {
            background = Background(BackgroundFill(gradient, CornerRadii.EMPTY, Insets.EMPTY))
            padding = Insets(40.0, 50.0, 40.0, 50.0)
            alignment = Pos.CENTER
            prefWidth = 600.0
        }

        val header = VBox(15.0).apply {
            alignment = Pos.CENTER
            padding = Insets(0.0, 0.0, 20.0, 0.0)
            children.addAll(
                Label("🎉 Joueur créé avec succès !").apply {
                    style = """
                        -fx-font-size: 32px;
                        -fx-font-weight: bold;
                        -fx-text-fill: white;
                        -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 5, 0, 0, 1);
                    """
                },
                Label("Voici vos informations de connexion").apply {
                    style = """
                        -fx-font-size: 18px;
                        -fx-text-fill: rgba(255,255,255,0.9);
                    """
                }
            )
        }

        val infoCard = VBox(20.0).apply {
            alignment = Pos.CENTER_LEFT
            padding = Insets(30.0, 40.0, 30.0, 40.0)
            style = """
                -fx-background-color: rgba(255, 255, 255, 0.15);
                -fx-background-radius: 25;
                -fx-border-color: rgba(255, 255, 255, 0.3);
                -fx-border-radius: 25;
                -fx-border-width: 1;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 15, 0, 0, 5);
            """
            prefWidth = 550.0
        }

        try {
            val id = identificationJoueur::class.java.getMethod("getId").invoke(identificationJoueur)
            val cle = identificationJoueur::class.java.getMethod("getCle").invoke(identificationJoueur)

            val grid = GridPane().apply {
                hgap = 25.0
                vgap = 20.0
                alignment = Pos.CENTER
                padding = Insets(10.0)
            }

            listOf(
                Pair("👤 Prénom:", prenom),
                Pair("📝 Nom:", nom),
                Pair("🆔 ID Joueur:", id.toString()),
                Pair("🔐 Clé de sécurité:", cle.toString())
            ).forEachIndexed { index, (icon, value) ->
                grid.add(Label(icon).apply {
                    style = """
                        -fx-font-size: 18px;
                        -fx-text-fill: white;
                        -fx-font-weight: bold;
                    """
                }, 0, index)

                val valueLabel = Label(value).apply {
                    style = """
                        -fx-font-size: 16px;
                        -fx-text-fill: white;
                        -fx-background-color: rgba(255,255,255,0.2);
                        -fx-background-radius: 10;
                        -fx-padding: 8 15 8 15;
                        -fx-max-width: 300px;
                        -fx-wrap-text: true;
                    """
                    if (icon.contains("Clé")) {
                        isWrapText = true
                        maxWidth = 300.0
                        prefWidth = 300.0
                    }
                }

                grid.add(valueLabel, 1, index)
            }

            infoCard.children.add(grid)
        } catch (e: Exception) {
            infoCard.children.add(Label("❌ Erreur d'affichage des informations").apply {
                style = "-fx-text-fill: #ff6b6b; -fx-font-weight: bold; -fx-font-size: 16px;"
            })
            println("⚠️ Erreur affichage infos: ${e.stackTraceToString()}")
        }

        val buttonBox = HBox(30.0).apply {
            alignment = Pos.CENTER
            padding = Insets(30.0, 0.0, 0.0, 0.0)
        }

        val closeButton = Button("Fermer").apply {
            style = """
                -fx-background-color: linear-gradient(to right, #4ECDC4, #44A08D);
                -fx-text-fill: white;
                -fx-font-weight: bold;
                -fx-font-size: 16px;
                -fx-background-radius: 30;
                -fx-padding: 12 35 12 35;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 8, 0, 0, 3);
                -fx-cursor: hand;
            """
            setOnAction { dialog.close() }
            setupHoverEffects()
        }

        buttonBox.children.add(closeButton)
        root.children.addAll(header, infoCard, buttonBox)

        dialog.scene = Scene(root)
        dialog.sizeToScene()
        dialog.showAndWait()
    }

    private fun createInfoRow(icon: String, value: String): HBox {
        return HBox(20.0).apply {
            alignment = Pos.CENTER_LEFT
            padding = Insets(12.0, 20.0, 12.0, 20.0)
            style = "-fx-background-color: rgba(255,255,255,0.1); -fx-background-radius: 12;"

            children.addAll(
                Label(icon).apply {
                    style = """
                        -fx-font-size: 20px;
                        -fx-text-fill: white;
                        -fx-padding: 0 15 0 0;
                    """
                },
                Label(value).apply {
                    style = """
                        -fx-font-size: 16px;
                        -fx-text-fill: white;
                        -fx-font-weight: bold;
                        -fx-wrap-text: true;
                        -fx-max-width: 350px;
                    """
                }
            )
        }
    }

    private fun Button.setupHoverEffects() {
        setOnMouseEntered {
            style += """
                -fx-scale-x: 1.05;
                -fx-scale-y: 1.05;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 10, 0, 0, 4);
            """
        }
        setOnMouseExited {
            style = style.replace("-fx-scale-x: 1.05; -fx-scale-y: 1.05; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 10, 0, 0, 4);", "")
        }
    }

    private fun clearFields() {
        vue.nomField.clear()
        vue.prenomField.clear()
    }

    private fun showStyledErrorAlert(title: String, message: String) {
        val alert = Alert(Alert.AlertType.ERROR).apply {
            this.title = title
            headerText = null
            contentText = message
        }

        val dialogPane = alert.dialogPane
        dialogPane.style = """
            -fx-background-color: linear-gradient(to bottom, #FF6B6B, #FF8E53);
            -fx-text-fill: white;
            -fx-pref-width: 400px;
        """

        dialogPane.lookup(".content.label").style = "-fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 15px;"
        dialogPane.lookup(".button").style = """
            -fx-background-color: white;
            -fx-text-fill: #FF6B6B;
            -fx-font-weight: bold;
            -fx-background-radius: 15;
            -fx-padding: 8 20 8 20;
        """

        alert.showAndWait()
    }
}