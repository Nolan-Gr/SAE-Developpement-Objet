package modele

import javafx.scene.image.Image
import modele.PersonnageV2
import java.io.File
import kotlin.random.Random

class GrillePersonnageV2 {
    private val grille: MutableList<MutableList<PersonnageV2>> = mutableListOf()
    private val dataFile = "resources/but1.csv" // Chemin vers votre fichier CSV

    init {
        initialiserGrille()
    }

    private fun loadData(): List<Triple<String, String, String>> {
        return File(dataFile).readLines().drop(1).mapNotNull { line ->
            val parts = line.split(",")
            if (parts.size == 3) {
                Triple(parts[0], parts[1], parts[2])
            } else {
                null
            }
        }
    }

    private fun getRandomEntry(data: List<Triple<String, String, String>>): Triple<String, String, String>? {
        if (data.isEmpty()) return null
        return data[Random.nextInt(data.size)]
    }

    private fun initialiserGrille() {
        val dataEntries = loadData()
        for (i in 0 until 4) {
            grille.add(mutableListOf())
            for (j in 0 until 6) {
                val randomEntry = getRandomEntry(dataEntries)
                if (randomEntry != null) {
                    val (nom, prenom, imagePath) = randomEntry
                    val image = Image(File("resources/but1/$imagePath").toURI().toString())
                    grille[i].add(PersonnageV2(nom, prenom, image))
                }
            }
        }
    }

    fun getElement(row: Int, col: Int): PersonnageV2? {
        return if (row in 0 until 4 && col in 0 until 6) {
            grille[row][col]
        } else {
            null
        }
    }
}
