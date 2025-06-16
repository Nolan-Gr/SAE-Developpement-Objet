package modele

import info.but1.sae2025.QuiEstCeClient

// on peut foutre tout en rapport à la game dedans donc Action existe plus et Reponse + Question + Deviner finisse en méthode ici
// je sais pas trop quoi faire de la classe tour

class ModelePartie(
    val server : QuiEstCeClient
) {
    //la val joueur est temporaire elle est nécessaire pour ne pas avoir d'erreurs
    private val joueur : JoueurV2
    val idPartie : Int
    val grillePersonnage : GrillePersonnageV2? = null
    var historiqueQuestion : List<String>? = null

    init{
        joueur = JoueurV2("nom","prenom",server.requeteCreationJoueur("nom","prenom"),server)
        idPartie = server.requeteCreationPartie(joueur.idJoueur.id,joueur.idJoueur.cle)

    }

    fun donnerReponse(joueur: JoueurV2, reponse: String) : String {
        server.requeteDonnerReponse(idPartie,joueur.idJoueur.id,joueur.idJoueur.cle,reponse)
        return reponse
    }

    fun poserQuestion(joueur : JoueurV2,question : String) {
        server.requetePoserQuestion(idPartie, joueur.idJoueur.id,joueur.idJoueur.cle,question)
    }

    fun devinePersonnage(joueur :  JoueurV2,nom : String) : Boolean {
        return server.requeteTrouve(idPartie,joueur.idJoueur.id,joueur.idJoueur.cle,0,0)
    }

    fun estTerminee() : Boolean {
        if (idPartie in server.requeteListePartiesTerminees()){
            return true
        }
        return false
    }
}
