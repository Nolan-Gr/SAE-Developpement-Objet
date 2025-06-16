package modele

import info.but1.sae2025.QuiEstCeClient
import info.but1.sae2025.data.EtatPartie
import info.but1.sae2025.exceptions.QuiEstCeException
import info.but1.sae2025.data.Personnage
import modele.Joueur

// on peut foutre tout en rapport à la game dedans donc Action existe plus et Reponse + Question + Deviner finisse en méthode ici
// je sais pas trop quoi faire de la classe tour

class ModelePartieV3(
    val server : QuiEstCeClient
) {
    private val joueur : JoueurV2
    val idPartie : Int
    val grillePersonnage : GrillePersonnageV2
    var historiqueQuestion : List<Question>? = null

    init{
        joueur = JoueurV2("nom","prenom",server.requeteCreationJoueur("nom","prenom"),server)
        idPartie = server.requeteCreationPartie(joueur.idJoueur.id,joueur.idJoueur.cle)
        grillePersonnage = GrillePersonnageV2(server.requeteGrilleJoueur(idPartie,joueur.idJoueur.id),server)
    }
    fun poserQuestion(joueur : Joueur,question : Question) : Reponse {
        return Reponse()
    }

    fun devinePersonnage(joueur :  Joueur,nom : String) : Boolean {
        return true
    }

    fun getPersonnageVisibles() : List<Personnage> {
        return listOf(Personnage("","",""))
    }

    fun changerTour() {

    }

    fun estTerminee() : Boolean {
        return true
    }
}
