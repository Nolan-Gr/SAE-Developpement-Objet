package modele

import java.io.File
import kotlin.random.Random

class GrillePersonnageV2(
    private var grille: List<List<Personnage>>,
) {
    var liste: Array<Array<Personnage>>
    private val imageFolder = "resources/but1"
    private var imageFiles = mutableListOf<File>()
    private var randomizedImages = mutableListOf<File>()

    init {
        val lignes = grille.size
        val colonnes = grille[0].size

        liste = Array(lignes) { i -> Array(colonnes) { j -> Personnage("", "", "") } }

        for (i in 0 until lignes) {
            for (j in 0 until colonnes) {
                val case = grille[i][j]
                liste[i][j] = Personnage(
                    nom = case.getNom(),
                    prenom = case.getPrenom(),
                    photoUrl = case.getPhotoUrl()
                )
            }
        }
    }

    private fun setPerso(row: Int, column: Int, nom: String, prenom: String, url: String) {
        var case = liste[row][column]
        case.setNom(nom)
        case.setPrenom(prenom)
        case.setPhotoUrl(url)
    }

    fun createRandom() {
        val folder = File(imageFolder)
        if (folder.exists() && folder.isDirectory) {
            imageFiles = folder.listFiles { file ->
                file.isFile && file.name.lowercase().endsWith(".jpg") ||
                        file.name.lowercase().endsWith(".png") ||
                        file.name.lowercase().endsWith(".jpeg")
            }?.toMutableList() ?: mutableListOf()
        } else {
            println("Dossier d'images non trouvé: $imageFolder")
        }
        // Créer une copie mélangée de la liste d'images
        randomizedImages = imageFiles.shuffled(Random.Default).toMutableList()
        println("Images mélangées: ${randomizedImages.size} images trouvées")

        // Afficher les noms des fichiers pour debug (optionnel)
        randomizedImages.forEachIndexed { index, file ->
            println("Position $index: ${file.name}")
        }
        var imageIndex = 0
        for (row in 0 until 4) {
            for (col in 0 until 6) {
                var urlImage: String = randomizedImages[imageIndex].toString()
                val (namePart1, namePart2) = if (imageIndex < randomizedImages.size) {
                    splitFilename(randomizedImages[imageIndex].nameWithoutExtension)
                } else {
                    Pair("Inconnu", "")
                }
                this.setPerso(row, col, namePart1, namePart2, urlImage)
                imageIndex++
            }
        }
    }

    private fun splitFilename(filename: String): Pair<String, String> {
        val parts = filename.split("_", limit = 2)
        return when (parts.size) {
            1 -> Pair(parts[0], "")
            2 -> Pair(parts[0], parts[1])
            else -> Pair(filename, "")
        }
    }

    fun getGrille(): Array<Array<Personnage>> {
        return liste
    }

    fun getListeGrille(): List<List<Personnage>> {
        return grille
    }

    fun getPerso(perso: Personnage): Personnage? {
        for (i in 0 until grille.size) {
            for (j in 0 until grille[0].size) {
                if (liste[i][j] == perso) {
                    return liste[i][j]
                }
            }
        }
        return null
    }
}