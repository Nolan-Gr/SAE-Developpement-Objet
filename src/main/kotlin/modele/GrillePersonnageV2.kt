package modele

import javafx.scene.image.Image
import java.io.File
import java.net.URLEncoder
import kotlin.random.Random

class GrillePersonnageV2 {
    private val grille: MutableList<MutableList<PersonnageV2>> = mutableListOf()
    private val dataFile = "resources/but1.csv" // Chemin vers votre fichier CSV

    init {
        initialiserGrille()
    }

    private fun loadData(): List<Triple<String, String, String>> {
        val dataEntries = mutableSetOf<Triple<String, String, String>>()
        try {
            File(dataFile).readLines().drop(1).forEach { line ->
                val parts = line.split(",")
                if (parts.size == 3) {
                    dataEntries.add(Triple(parts[0], parts[1], parts[2]))
                }
            }
        } catch (e: Exception) {
            println("Erreur lors de la lecture du fichier CSV : ${e.message}")
        }
        return dataEntries.toList()
    }

    private fun initialiserGrille() {
        val dataEntries = loadData().toMutableList()
        val usedEntries = mutableSetOf<Triple<String, String, String>>()

        for (i in 0 until 4) {
            grille.add(mutableListOf())
            for (j in 0 until 6) {
                if (dataEntries.isNotEmpty()) {
                    val randomIndex = Random.nextInt(dataEntries.size)
                    val randomEntry = dataEntries[randomIndex]

                    if (!usedEntries.contains(randomEntry)) {
                        val (nom, prenom, imagePath) = randomEntry
                        try {
                            val image = Image("http://172.26.69.145:8080/resources/but1/${URLEncoder.encode(imagePath, "UTF-8")}")
                            grille[i].add(PersonnageV2(nom, prenom, image))
                            usedEntries.add(randomEntry)
                        } catch (e: Exception) {
                            println("Erreur lors du chargement de l'image : ${e.message}")
                        }
                    }
                    dataEntries.removeAt(randomIndex)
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
