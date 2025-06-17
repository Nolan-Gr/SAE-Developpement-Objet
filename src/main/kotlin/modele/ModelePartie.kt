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

    fun devinePersonnage(joueur :  JoueurV2, ligne: Int, colonne: Int) : Boolean {
        val etat = server.requeteEtatPartie(idPartie)
        if (etat.etape.name == "ATTENTE_REFLEXION" && etat.idJoueurQuestionCourante == joueur.idJoueur.id) {
            return server.requeteTrouve(idPartie, joueur.idJoueur.id, joueur.idJoueur.cle, ligne, colonne)
        } else {
            throw QuiEstCeException("pas en attente de réflexion")
        }
    }

    fun attentePersoAdversaire(){ //vérifie si l'adversaire a choisi son perso
        var adversaireChoisi = false
        while (!adversaireChoisi){
            var etat = server.requeteEtatPartie(idPartie)
            if(etat.etape.name != "INITIALISATION"){
                adversaireChoisi = true
            }
            Thread.sleep(1000)
        }
    }

    fun attenteAdversaire(){ //vérifie si un adversaire est trouvé
        var attenteAdversaire = true
        while(attenteAdversaire){
            var etat = server.requeteEtatPartie(idPartie)
            if(etat.idJoueur2 != -1){
                attenteAdversaire = false
            }
            Thread.sleep(1000)
        }
    }

    fun attenteQuestion(){ //Permet de contrôler l'attente question de l'adversaire
        var attenteQuestion = true

        while (attenteQuestion) {
            var etat = server.requeteEtatPartie(idPartie)
            if (etat.etape.name != "ATTENTE_QUESTION") {
                attenteQuestion = false
            }
            Thread.sleep(1000)
        }
    }

    fun attenteReponse(){ //Permet de contrôler l'attente réponse de l'adversaire
        var atttenteReponse = true

        while (atttenteReponse) {
            var etat = server.requeteEtatPartie(idPartie)
            if (etat.etape.name != "ATTENTE_REPONSE") {
                atttenteReponse = false
            }
            Thread.sleep(1000)
        }
    }

    fun attenteAdversaireReflexion() { //Permet de contrôler l'attente réflexion de l'adversaire
        var adversaireReflexion = true

        while (adversaireReflexion) {
            var etat = server.requeteEtatPartie(idPartie)

            if (etat.etape.name != "ATTENTE_REFLEXION") {
                adversaireReflexion = false
            }
            Thread.sleep(1000)
        }
    }

    fun verifTerminee(): Boolean{ //vérifie si la partie est terminée
        var etat = server.requeteEtatPartie(idPartie)
        if (etat.etape.name == "TERMINEE") {
            return true
        }
        return false
    }

    fun choixPersonnage(ligne : Int, colonne: Int) {
        val etat = server.requeteEtatPartie(idPartie)
        val idJoueur = joueur?.idJoueur?.id?.toInt() ?: 0
        if (etat.etape.name == "INITIALISATION") {
            server.requeteChoixPersonnage(idPartie,idJoueur,joueur?.idJoueur?.cle.toString(),ligne,colonne)
        }
    }

    fun recupererGrilleAdversaire(): List<List<Personnage>>? {
        val etat = server.requeteEtatPartie(idPartie)
        if (etat.etape.name != "INITIALISATION") {
            val idAdversaire = if (etat.idJoueur1 == joueur?.idJoueur?.id) etat.idJoueur2 else etat.idJoueur1
            return server.requeteGrilleJoueur(idPartie, idAdversaire)
        }
        return null
    }
}
