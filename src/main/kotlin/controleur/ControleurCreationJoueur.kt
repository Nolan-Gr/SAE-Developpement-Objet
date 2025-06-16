package controleur

import javafx.event.ActionEvent
import javafx.event.EventHandler
import javafx.scene.control.Alert
import javafx.scene.control.Alert.AlertType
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
        val nom = vue.nomField.text
        val prenom = vue.prenomField.text
        if (nom.isBlank() || prenom.isBlank()) {
            showAlert("Erreur", "Veuillez entrer un nom et un prénom")
            return
        }

        try {
            val idJoueur = model.server.requeteCreationJoueur(nom, prenom)
            model.joueur = JoueurV2(nom, prenom, idJoueur)

            // Afficher l'ID du joueur créé
            val alert = Alert(AlertType.INFORMATION)
            alert.title = "Joueur créé"
            alert.headerText = "Votre compte a été créé avec succès"
            alert.contentText = """
                Nom: $nom
                Prénom: $prenom
                ID Joueur: ${idJoueur.id}
                Clé secrète: ${idJoueur.cle}
                
                Notez bien ces informations, elles vous seront nécessaires pour jouer !
            """.trimIndent()
            alert.showAndWait()
        } catch (e: Exception) {
            showAlert("Erreur", "Erreur lors de la création du joueur: ${e.message}")
        }
    }

    private fun showAlert(title: String, message: String) {
        val alert = Alert(AlertType.ERROR)
        alert.title = title
        alert.headerText = null
        alert.contentText = message
        alert.showAndWait()
    }
}