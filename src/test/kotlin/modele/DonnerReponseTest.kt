package modele

import info.but1.sae2025.QuiEstCeClient
import info.but1.sae2025.data.IdentificationJoueur
import info.but1.sae2025.exceptions.QuiEstCeException
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals

class DonnerReponseTest {

    private lateinit var client: QuiEstCeClient
    private lateinit var model: ModelePartie
    private lateinit var joueur1: JoueurV2
    private var idJ1: Int
    private var idJ2: Int
    private var cleJ1: String
    private var cleJ2: String
    private var idPartie: Int

    init {
        idJ1 = 297164235
        idJ2 = 1595861368
        cleJ1 = "1bd241b9bb01f6d0c23c5898e1753efa"
        cleJ2 = "bd830f3130f0439e8e3a9776b401a827"
        idPartie = -1
    }

    @BeforeEach
    fun initialisationPartie() {
        client = QuiEstCeClient("172.26.69.145", 8080)
        model = ModelePartie(client)
        joueur1 = JoueurV2("nom", "prenom", IdentificationJoueur(idJ1, cleJ1))
        idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        model.idPartie = idPartie
        client.requeteRejoindrePartie(idPartie, idJ2, cleJ2)
        client.requeteGrilleJoueur(idPartie, idJ1)
        client.requeteGrilleJoueur(idPartie, idJ2)
        client.requeteChoixPersonnage(idPartie, idJ1, cleJ1, 1, 1)
        client.requeteChoixPersonnage(idPartie, idJ2, cleJ2, 2, 2)
    }

    @Test
    fun donnerReponseTC1() { // état "ATTENTE_REPONSE" non atteint
        model.poserQuestion(joueur1, "question")
        client.requeteDonnerReponse(idPartie, idJ2, cleJ2, "oui")
        client.requeteChercherEncore(idPartie,idJ1,cleJ1)
        // joueur2 n'a pas encore posé sa quuestion
        assertThrows<QuiEstCeException> {model.donnerReponse(joueur1, "oui")}
    }

    @Test
    fun donnerReponseTC2() { // idJoueurReponseCourante n'est pas l'id du joueur1
        model.poserQuestion(joueur1, "question")
        assertThrows<QuiEstCeException> {model.donnerReponse(joueur1, "oui")}
    }

    @Test
    fun donnerReponseTC3() { // la réponse donné n'est pas oui ou non
        model.poserQuestion(joueur1, "question")
        client.requeteDonnerReponse(idPartie, idJ2, cleJ2, "oui")
        client.requeteChercherEncore(idPartie,idJ1,cleJ1)
        client.requetePoserQuestion(idPartie,idJ2,cleJ2,"question")
        assertThrows<IllegalArgumentException> {model.donnerReponse(joueur1, "truc")}
    }

    @Test
    fun donnerReponseTC4() { // réponse bien envoyée au serveur
        model.poserQuestion(joueur1, "question")
        client.requeteDonnerReponse(idPartie, idJ2, cleJ2, "oui")
        client.requeteChercherEncore(idPartie,idJ1,cleJ1)
        client.requetePoserQuestion(idPartie,idJ2,cleJ2,"question")
        model.donnerReponse(joueur1, "oui")
        val etat = client.requeteEtatPartie(idPartie)
        assertEquals("oui", etat.reponseCourante)
    }

    @Test
    fun donnerReponseTC5() { // la réponse donnée est une chaîne vide
        model.poserQuestion(joueur1, "question")
        client.requeteDonnerReponse(idPartie, idJ2, cleJ2, "oui")
        client.requeteChercherEncore(idPartie,idJ1,cleJ1)
        client.requetePoserQuestion(idPartie,idJ2,cleJ2,"question")
        assertThrows<IllegalArgumentException> {model.donnerReponse(joueur1, "")}
    }
}