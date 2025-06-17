package modele

import info.but1.sae2025.QuiEstCeClient
import info.but1.sae2025.data.Personnage
import info.but1.sae2025.exceptions.QuiEstCeException

class ModelePartie(
    val server: QuiEstCeClient
) {
    //la val joueur est temporaire elle est nécessaire pour ne pas avoir d'erreurs
    var joueur: JoueurV2? = null
    var idPartie: Int = null ?: 0
    var grillePersonnage : List<List<Personnage>>? = null

    var historiqueQuestion: MutableList<String> = mutableListOf()

    fun donnerReponse(joueur: JoueurV2, reponse: String) {
        val etat = server.requeteEtatPartie(idPartie)
        if (etat.etape.name == "ATTENTE_REPONSE" && etat.idJoueurReponseCourante == joueur.idJoueur.id) {
            server.requeteDonnerReponse(idPartie, joueur.idJoueur.id, joueur.idJoueur.cle, reponse)
        } else {
            throw QuiEstCeException("ce n'est pas à votre tour de répondre")
        }
    }

    fun poserQuestion(joueur: JoueurV2, question: String) {
        val etat = server.requeteEtatPartie(idPartie)
        if (etat.etape.name == "ATTENTE_QUESTION" && etat.idJoueurQuestionCourante == joueur.idJoueur.id) {
            server.requetePoserQuestion(idPartie, joueur.idJoueur.id, joueur.idJoueur.cle, question)
            historiqueQuestion.add(question)
        } else {
            throw QuiEstCeException("ce n'est pas votre tour de poser des questions")
        }
    }

    fun getHistoQuestion(): MutableList<String> {
        return historiqueQuestion
    }

    /**fun devinePersonnage(joueur :  JoueurV2,nom : String) : Boolean {
    val etat = server.requeteEtatPartie(idPartie)
    if (etat.etape.name == "ATTENTE_REFLEXION" && etat.idJoueurQuestionCourante == joueur.idJoueur.id) {
    val coord = grillePersonnage?.getGrille()

    return server.requeteTrouve(idPartie, joueur.idJoueur.id, joueur.idJoueur.cle,ligne,colonne)
    } else {
    throw QuiEstCeException("pas en attente de réflexion")
    }

    }**/

//ptet faire des fonctions pour attendre certaines actions du joueur2 (plutôt du bonus)
}
