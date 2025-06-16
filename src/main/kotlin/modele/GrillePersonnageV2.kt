package modele

import info.but1.sae2025.QuiEstCeClient
import info.but1.sae2025.data.EtatPartie
import info.but1.sae2025.exceptions.QuiEstCeException

// pour afficher la grille de l'adversaire et choper un perso en particulier (pour deviner)

class GrillePersonnageV2(
    private var grille: List<List<PersonnageV2>>,
    private val serveur: QuiEstCeClient
) {
    var liste: Array<Array<PersonnageV2>>

    init {
        liste = Array(grille.size) { y ->
            Array(grille[0].size) { x ->
                PersonnageV2(grille[y][x].nom, grille[y][x].prenom, grille[y][x].url)
            }
        }
    }


    fun getGrille(grille, id){

    }
}