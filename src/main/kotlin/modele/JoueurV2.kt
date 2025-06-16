package modele

import info.but1.sae2025.QuiEstCeClient
import info.but1.sae2025.data.EtatPartie
import info.but1.sae2025.data.IdentificationJoueur
import info.but1.sae2025.exceptions.QuiEstCeException

// pour choisir son perso et créer/rejoindre une partie

class JoueurV2(
    val nom: String,
    val prenom: String,
    val idJoueur: IdentificationJoueur,
    val serveur: QuiEstCeClient
) {

}