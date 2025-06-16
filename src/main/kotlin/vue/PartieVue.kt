package vue

import javafx.geometry.Insets
import javafx.scene.Node
import javafx.scene.control.Button
import javafx.scene.control.TextField
import javafx.scene.image.ImageView
import javafx.scene.layout.*
import modele.GrillePersonnageV2
import javafx.scene.control.Label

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

    fun creerGrille(): GrillePersonnageV2 {

        val grille = GrillePersonnageV2()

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

        // Ajouter des images aléatoires dans la grille
        for (i in 0 until 4) {
            for (j in 0 until 6) {
                val personnage = grille.getElement(i, j)
                if (personnage != null) {
                    val imageView = ImageView(personnage.image)
                    imageView.fitWidth = 100.0
                    imageView.fitHeight = 100.0
                    val container = VBox()
                    container.children.addAll(imageView, Label(personnage.prenom), Label(personnage.nom))
                    gridPane.add(container, j, i)
                }
            }
        }
        this.children.add(gridPane)
        this.children.add(sendButton)
        this.children.add(yesButton)
        this.children.add(noButton)
        this.children.add(guessButton)
        this.children.add(historyButton)
        this.children.add(questionField)
        this.children.add(questionBox)
        return grille
    }
}
