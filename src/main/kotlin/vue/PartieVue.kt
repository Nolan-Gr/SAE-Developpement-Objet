package vue

import javafx.geometry.Insets
import javafx.scene.control.Button
import javafx.scene.control.TextField
import javafx.scene.image.ImageView
import javafx.scene.layout.*
import modele.GrillePersonnageV2
import javafx.scene.control.Label
import javafx.scene.image.Image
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

    init {
        this.spacing = 75.0
        this.padding = Insets(20.0)
        this.style = "-fx-background-color: #f0f0f0;"
        guessButton.setOnAction {
            updateImagePerso("http://172.26.69.145:8080/resources/but1/LANDREAU_Louison.jpg")
        }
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
                    val encode = URLEncoder.encode(personnage.url, "UTF-8");
                    val imageview = ImageView((Image("http://172.26.69.145:8080/resources/but1/"+encode)))
                    imageview.fitWidth = 100.0
                    imageview.fitHeight = 100.0
                    val container = VBox()
                    container.children.addAll(imageview, Label(personnage.prenom), Label(personnage.nom))
                    gridPane.add(container, j, i)
                }
            }
        }
        val questionContainer = HBox()
        questionContainer.children.addAll(questionField,sendButton)
        panneauGauche.children.addAll(gridPane, questionContainer)

        val guessContainer = HBox()
        guessContainer.children.addAll(guessButton, neSaisPasButton)
        val reponseContainer = HBox()
        reponseContainer.children.addAll(yesButton, noButton)
        panneauDroite.children.addAll( imagePerso, guessContainer, historyButton, questionBox, reponseContainer)

        this.children.addAll(panneauGauche, panneauDroite)
//        this.children.add(sendButton)
//        this.children.add(yesButton)
//        this.children.add(noButton)
//        this.children.add(guessButton)
//        this.children.add(historyButton)
//        this.children.add(questionField)
//        this.children.add(questionBox)
        return personnages
    }

    fun updateImagePerso(lien : String) {
        val newImagePerso = ImageView(Image(lien)).apply {
            fitWidth = 150.0
            fitHeight = 200.0
            isPreserveRatio = true
        }
        panneauDroite.children[0] = newImagePerso
        this.children.setAll(panneauGauche, panneauDroite)
    }
}
