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
import modele.ModelePartie

class ControleurListeJoueurs(
    private val modele: ModelePartie,
    private val primaryStage: Stage
) : EventHandler<ActionEvent> {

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
            dialog.title = "Liste des joueurs connectés"
            dialog.isResizable = false

            // Création du contenu de la fenêtre
            val container = VBox(15.0)
            container.padding = Insets(20.0)
            container.alignment = Pos.CENTER

            // Titre
            val titre = Label("Joueurs connectés")
            titre.style = "-fx-font-size: 18px; -fx-font-weight: bold;"

            // Barre de recherche
            val searchContainer = HBox(10.0)
            searchContainer.alignment = Pos.CENTER

            val searchField = TextField()
            searchField.promptText = "Rechercher par ID joueur"
            searchField.prefWidth = 200.0

            val searchButton = Button("Rechercher")
            searchButton.style = "-fx-background-color: #2196F3; -fx-text-fill: white;"

            searchContainer.children.addAll(searchField, searchButton)

            // Liste des joueurs
            val listView = ListView<String>()
            listView.prefWidth = 300.0
            listView.prefHeight = 200.0

            // Fonction pour mettre à jour la liste
            fun updateList(joueurs: List<Int>) {
                listView.items.clear()
                if (joueurs.isEmpty()) {
                    listView.items.add("Aucun joueur connecté")
                } else {
                    joueurs.forEach { idJoueur ->
                        listView.items.add("Joueur ID: $idJoueur")
                    }
                }
            }

            updateList(listeJoueurs)

            // Gestion de la recherche
            searchButton.setOnAction {
                val searchText = searchField.text
                if (searchText.isNotBlank()) {
                    try {
                        val id = searchText.toInt()
                        if (listeJoueurs.contains(id)) {
                            listView.items.clear()
                            listView.items.add("Joueur ID: $id (trouvé)")
                        } else {
                            updateList(listeJoueurs)
                            showAlert("Non trouvé", "Aucun joueur avec l'ID $id n'a été trouvé")
                        }
                    } catch (e: NumberFormatException) {
                        showAlert("Erreur", "Veuillez entrer un ID valide (nombre entier)")
                    }
                } else {
                    updateList(listeJoueurs)
                }
            }

            // Bouton fermer
            val btnFermer = Button("Fermer")
            btnFermer.prefWidth = 100.0
            btnFermer.style = "-fx-background-color: #2196F3; -fx-text-fill: white; -fx-background-radius: 5;"
            btnFermer.setOnAction { dialog.close() }

            // Bouton actualiser
            val btnActualiser = Button("Actualiser")
            btnActualiser.prefWidth = 100.0
            btnActualiser.style = "-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-background-radius: 5;"
            btnActualiser.setOnAction {
                try {
                    val nouvelleListeJoueurs = modele.server.requeteJoueurs()
                    updateList(nouvelleListeJoueurs)
                } catch (e: Exception) {
                    showErrorAlert("Erreur", "Impossible d'actualiser la liste des joueurs: ${e.message}")
                }
            }

            // Conteneur pour les boutons
            val buttonContainer = HBox(10.0)
            buttonContainer.alignment = Pos.CENTER
            buttonContainer.children.addAll(btnActualiser, btnFermer)

            // Ajout des éléments au conteneur principal
            container.children.addAll(titre, searchContainer, listView, buttonContainer)

            // Création de la scène et affichage
            val scene = Scene(container, 350.0, 350.0)
            dialog.scene = scene
            dialog.showAndWait()

        } catch (e: Exception) {
            showErrorAlert("Erreur", "Impossible de récupérer la liste des joueurs: ${e.message}")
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