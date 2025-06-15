package modele

import info.but1.sae2025.QuiEstCeClient
import info.but1.sae2025.data.EtatPartie
import info.but1.sae2025.exceptions.QuiEstCeException

// on peut foutre tout en rapport à la game dedans donc Action existe plus et Reponse + Question + Deviner finisse en méthode ici
// je sais pas trop quoi faire de la classe tour

class ModelePartieV2(
    var idPartie: Int,
    var etat: EtatPartie,
    var grilleAffichee: GrillePersonnage,
    val joueur: Joueur,
    val server : QuiEstCeClient
) {

}
