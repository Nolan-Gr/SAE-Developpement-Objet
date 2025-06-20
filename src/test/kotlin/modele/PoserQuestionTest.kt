package modele

import info.but1.sae2025.QuiEstCeClient
import info.but1.sae2025.data.IdentificationJoueur
import info.but1.sae2025.exceptions.QuiEstCeException
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals

class PoserQuestionTest {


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
    }

    @Test
    fun poserQuestionTC1() { // état "ATTENTE_QUESTION" non atteint
        // joueur2 n'a pas choisi son personnage
        assertThrows<QuiEstCeException> {model.poserQuestion(joueur1, "question")}
    }

    @Test
    fun poserQuestionTC2() { // idJoueurQuestionCourante n'est pas l'id du joueur1
        client.requeteChoixPersonnage(idPartie, idJ2, cleJ2, 2, 2)
        model.poserQuestion(joueur1, "question")
        client.requeteDonnerReponse(idPartie, idJ2, cleJ2, "oui")
        client.requeteChercherEncore(idPartie,idJ1,cleJ1)
        assertThrows<QuiEstCeException> {model.poserQuestion(joueur1, "question")}
    }

    @Test
    fun poserQuestionTC3() { // question bien envoyée au serveur
        client.requeteChoixPersonnage(idPartie, idJ2, cleJ2, 2, 2)
        model.poserQuestion(joueur1, "question")
        val etat = client.requeteEtatPartie(idPartie)
        assertEquals("question", etat.questionCourante)
    }

    @Test
    fun poserQuestionTC4() { // état "ATTENTE_QUESTION" non atteint
        client.requeteChoixPersonnage(idPartie, idJ2, cleJ2, 2, 2)
        assertThrows<IllegalArgumentException> {model.poserQuestion(joueur1, "")}
    }
}