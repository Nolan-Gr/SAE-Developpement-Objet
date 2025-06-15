package modele

import info.but1.sae2025.QuiEstCeClient
import info.but1.sae2025.data.EtatPartie
import info.but1.sae2025.exceptions.QuiEstCeException

// pour afficher la grille de l'adversaire et choper un perso en particulier (pour deviner)

class GrillePersonnageV2(
    var grille: List<List<Personnage>>,
    val serveur: QuiEstCeClient
) {
}