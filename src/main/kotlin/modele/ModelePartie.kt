package modele

import info.but1.sae2025.QuiEstCeClient
import info.but1.sae2025.data.ETAPE
import info.but1.sae2025.data.EtatPartie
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

    fun donnerReponse(joueur: JoueurV2?, reponse: String) {
        val idJoueur = joueur?.idJoueur?.id?.toInt() ?: 0
        val etat = server.requeteEtatPartie(idPartie)
        if (etat.etape.name == "ATTENTE_REPONSE" && etat.idJoueurReponseCourante == idJoueur) {
            server.requeteDonnerReponse(idPartie, idJoueur, joueur?.idJoueur?.cle.toString(), reponse)
        } else {
            throw QuiEstCeException("ce n'est pas à votre tour de répondre")
        }
    }

    fun poserQuestion(joueur: JoueurV2?, question: String) {
        val idJoueur = joueur?.idJoueur?.id?.toInt() ?: 0
        val etat = server.requeteEtatPartie(idPartie)
        if (etat.etape.name == "ATTENTE_QUESTION" && etat.idJoueurQuestionCourante == idJoueur) {
            server.requetePoserQuestion(idPartie, idJoueur, joueur?.idJoueur?.cle.toString(), question)
            historiqueQuestion.add(question)
        } else {
            throw QuiEstCeException("ce n'est pas votre tour de poser des questions")
        }
    }

    fun getHistoQuestion(): MutableList<String> {
        return historiqueQuestion
    }

    fun devinePersonnage(joueur: JoueurV2?, ligne: Int, colonne: Int): Boolean {
        val idJoueur = joueur?.idJoueur?.id?.toInt() ?: 0
        val etat = server.requeteEtatPartie(idPartie)
        println(etat.idJoueurQuestionCourante == joueur?.idJoueur?.id)
        if (ligne > 3 || ligne < 0 || colonne > 5 || colonne < 0) {
            throw IllegalArgumentException("ligne non comprise entre 0 et 3 ou colonne non comprise entre 0 et 5")
        } else if (etat.etape.name == "ATTENTE_REFLEXION" && etat.idJoueurQuestionCourante == joueur?.idJoueur?.id) {
            return server.requeteTrouve(idPartie, idJoueur, joueur.idJoueur.cle, ligne, colonne)
        } else {
            throw QuiEstCeException("pas en attente de réflexion")
        }
    }

    fun attentePersoAdversaire() {
        while (server.requeteEtatPartie(idPartie).etape.name == "INITIALISATION") {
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
        if (etat.etape.name == "INITIALISATION" && grillePersonnage != null) {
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

    fun verifierSelectionPersonnages(): Boolean {
        val etat = server.requeteEtatPartie(idPartie)
        return etat.etape.name != "INITIALISATION"
    }

    fun attendre(msg: String) {
        if (this.isValidState(msg)) {
            var stateReached = false
            var etat: EtatPartie
            while (!stateReached) {
                etat = server.requeteEtatPartie(idPartie)

                // CORRECTION: Attendre JUSQU'À ce que l'état soit atteint
                if (etat.etape.name == msg) {
                    stateReached = true
                }

                Thread.sleep(500)
            }
        }
    }

    fun isValidState(msg: String): Boolean {
        return try {
            ETAPE.valueOf(msg.uppercase())
            true
        } catch (e: IllegalArgumentException) {
            false
        }
    }

    // Nouvelle méthode pour attendre spécifiquement la fin de partie
    fun attendreFinPartie(): Boolean {
        while (true) {
            try {
                val etat = server.requeteEtatPartie(idPartie)
                if (etat.etape.name == "TERMINEE") {
                    return true
                }
                Thread.sleep(1000)
            } catch (e: Exception) {
                println("Erreur lors de l'attente de fin de partie: ${e.message}")
                Thread.sleep(2000)
            }
        }
    }
}