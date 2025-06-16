package modele

import info.but1.sae2025.QuiEstCeClient
import info.but1.sae2025.data.EtatPartie
import info.but1.sae2025.exceptions.QuiEstCeException

// on peut foutre tout en rapport à la game dedans donc Action existe plus et Reponse + Question + Deviner finisse en méthode ici
// je sais pas trop quoi faire de la classe tour
//
//class ModelePartieV2(
//    val server : QuiEstCeClient,
//    var idPartie: Int,
//    var etat: EtatPartie,
//    var grilleAffichee: GrillePersonnageV2,
//    val joueur: Joueur,
//) {
//    fun poserQuestion(joueur : Joueur,question : Question) : Reponse {
//        return Reponse()
//    }
//
//    fun devinePersonnage(joueur :  Joueur,nom : String) : Boolean {
//        return true
//    }
//
//    fun getPersonnageVisibles() : List<Personnage> {
//        return listOf(Personnage("","",""))
//    }
//
//    fun changerTour() {
//
//    }
//
//    fun estTerminee() : Boolean {
//        return true
//    }
//}
