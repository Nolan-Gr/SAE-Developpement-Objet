package vue

import javafx.geometry.Insets
import javafx.scene.Node
import javafx.scene.control.Button
import javafx.scene.control.TextField
import javafx.scene.image.ImageView
import javafx.scene.layout.*
import javafx.scene.control.Label
import javafx.scene.image.Image

class PartieVue : HBox() {

    private val sendButton = Button("Envoyer")
    private val yesButton = Button("Oui")
    private val noButton = Button("Non")
    private val guessButton = Button("Devinez personnage")
    private val historyButton = Button("Voir historique")

    private val questionField = TextField()
    private val questionBox = TextField()
    val gridPane = GridPane()

    init {
        this.spacing = 75.0
        this.padding = Insets(20.0)
        this.style = "-fx-background-color: #f0f0f0;"
    }

    fun creerGrille(personnages: List<List<info.but1.sae2025.data.Personnage>>): List<List<info.but1.sae2025.data.Personnage>> {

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
        for (i in 0 until 4) {
            for (j in 0 until 6) {
                val personnage = personnages[i][j]
                if (personnage != null) {
                    val imageview = ImageView((Image("http://172.26.69.145:8080/resources/but1/"+personnage.url)))
                    imageview.fitWidth = 100.0
                    imageview.fitHeight = 100.0
                    val container = VBox()
                    container.children.addAll(imageview, Label(personnage.prenom), Label(personnage.nom))
                    gridPane.add(container, j, i)
                }
            }
        }

        this.children.addAll(
            gridPane, sendButton, yesButton, noButton,
            guessButton, historyButton, questionField, questionBox
        )

        return personnages
    }
}
