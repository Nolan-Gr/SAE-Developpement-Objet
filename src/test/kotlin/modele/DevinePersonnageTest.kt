package modele

import info.but1.sae2025.QuiEstCeClient
import info.but1.sae2025.data.IdentificationJoueur
import info.but1.sae2025.exceptions.QuiEstCeException
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.assertThrows

class DevinePersonnageTest {

    private lateinit var client: QuiEstCeClient
    private lateinit var model : ModelePartie
    private lateinit var joueur1 : JoueurV2
    private var idJ1: Int
    private var idJ2: Int
    private var cleJ1: String
    private var cleJ2: String
    private var idPartie : Int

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
        joueur1 = JoueurV2("nom", "prenom", IdentificationJoueur(idJ1,cleJ1))
        idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        model.idPartie = idPartie
        client.requeteRejoindrePartie(idPartie, idJ2, cleJ2)
        client.requeteGrilleJoueur(idPartie, idJ1)
        client.requeteGrilleJoueur(idPartie, idJ2)
        client.requeteChoixPersonnage(idPartie, idJ1, cleJ1, 1, 1)
        client.requeteChoixPersonnage(idPartie, idJ2, cleJ2, 2, 2)
        client.requetePoserQuestion(idPartie, idJ1, cleJ1, "question")
    }

    @Test
    fun devinePersonnageTC1() { // ligne entrée trop grande
        client.requeteDonnerReponse(idPartie, idJ2, cleJ2, "oui")
        assertThrows<IllegalArgumentException> {model.devinePersonnage(joueur1, 10, 0)}
    }

    @Test
    fun devinePersonnageTC2() { // colonne entrée trop grande
        client.requeteDonnerReponse(idPartie, idJ2, cleJ2, "oui")
        assertThrows<IllegalArgumentException> {model.devinePersonnage(joueur1, 0, 6)}
    }

    @Test
    fun devinePersonnageTC3() { // ligne entrée négative
        client.requeteDonnerReponse(idPartie, idJ2, cleJ2, "oui")
        assertThrows<IllegalArgumentException> {model.devinePersonnage(joueur1, -1, 0)}
    }

    @Test
    fun devinePersonnageTC4() { // colonne entrée négative
        client.requeteDonnerReponse(idPartie, idJ2, cleJ2, "oui")
        assertThrows<IllegalArgumentException> {model.devinePersonnage(joueur1, 0, -1)}
    }

    @Test
    fun devinePersonnageTC5() { // Etat de la partie attendu par devineOersinnage() (ATTENTE_REFLEXION) non atteint
        //
        assertThrows<QuiEstCeException> {model.devinePersonnage(joueur1, 0, 0)}
    }

    @Test
    fun devinePersonnageTC6() { // Ne devine pas le bon personnage
        client.requeteDonnerReponse(idPartie, idJ2, cleJ2, "oui")
        assert(!model.devinePersonnage(joueur1, 0, 0))
    }

    @Test
    fun devinePersonnageTC7() { // Devine le bon personnage
        client.requeteDonnerReponse(idPartie, idJ2, cleJ2, "oui")
        assert(model.devinePersonnage(joueur1, 2, 2))
    }

}