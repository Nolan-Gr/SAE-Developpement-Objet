import info.but1.sae2025.QuiEstCeClient
import info.but1.sae2025.exceptions.QuiEstCeException
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.util.network.UnresolvedAddressException
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.net.ConnectException
import kotlin.test.assertEquals
import kotlin.test.assertNotNull


class TestLib {

    private lateinit var client: QuiEstCeClient
    private var idJ1: Int
    private var idJ2: Int
    private var cleJ1: String
    private var cleJ2: String
    private var prenomJ1: String
    private var nomJ1: String

    init {
        idJ1 = 297164235
        idJ2 = 1595861368
        cleJ1 = "1bd241b9bb01f6d0c23c5898e1753efa"
        cleJ2 = "bd830f3130f0439e8e3a9776b401a827"
        prenomJ1 = "testprenom1"
        nomJ1 = "testnom1"
    }


    @BeforeEach
    fun lancementServ() {
        client = QuiEstCeClient("172.26.69.145", 8080)
    }

    
    /**-----------TEST CONSTRUCTEUR-----------**/

    @Test
    fun ConstructeurExceptionsTC1() { //hote incorrect
        assertThrows<UnresolvedAddressException> {
            QuiEstCeClient("coucou", 8080)
        }
    }

    @Test
    fun ConstructeurExceptionsTC2() { //connexion impossible (hôte injoignable)
        assertThrows<UnresolvedAddressException> {
            QuiEstCeClient("coucou.com", 8080)
        }
    }

    @Test
    fun ConstructeurExceptionsTC3() { //connexion impossible (IP inconnue)
        assertThrows<ConnectTimeoutException> {
            QuiEstCeClient("172.26.69.0", 8080)
        }
    }

    @Test
    fun ConstructeurExceptionsTC4() { //connexion impossible (port d'écoute déjà réservé)
        assertThrows<ConnectException> {
            QuiEstCeClient("172.26.69.145", 47)
        }
    }

    @Test
    fun ConstructeurCorrect() { //client est correctement configuré
        assertNotNull(client)
    }


    /**-----------TEST SUR LA CREATION DE JOUEUR-----------**/

    @Test
    fun CreaJoueurExceptions() {
        assertThrows<IllegalArgumentException> { //champs vides
            client.requeteCreationJoueur("", "")
        }

        assertThrows<IllegalArgumentException> { //prenom vide
            client.requeteCreationJoueur("Grillet", "")
        }

        assertThrows<IllegalArgumentException> { //nom vide
            client.requeteCreationJoueur("", "Nono")
        }

        assertThrows<QuiEstCeException> { //joueur déjà existant
            client.requeteCreationJoueur("Grillet", "Nolan")
        }
    }


    //-----------TEST SUR LA REQUETE DE JOUEUR-----------

    @Test
    fun RequeteJoueurTC1prenom() { //test prenom
        val idJoueur = client.requeteJoueur(idJ1)
        assertEquals(prenomJ1, idJoueur.prenom)
    }

    @Test
    fun RequeteJoueurTC1nom() { //test nom
        val idJoueur = client.requeteJoueur(idJ1)
        assertEquals(nomJ1, idJoueur.nom)
    }

    @Test
    fun RequeteJoueurTC2() { //id négative
        assertThrows<IllegalArgumentException> {
            client.requeteJoueur(-1)
        }
    }

    @Test
    fun RequeteJoueurTC3() { //id incorrect
        assertThrows<QuiEstCeException> {
            client.requeteJoueur(1111111)
        }
    }


    //-----------TEST SUR LA REQUETE ESSAI-----------

    @Test
    fun RequeteEssaiTC1() { //regarde si requeteEssai() fonctionne
        assertEquals("Prêt à jouer à Qui-est-ce ?", client.requeteEssai())
    }

    @Test
    fun RequeteEssaiTC2() { //simule une panne serveur
        val clientMock = mockk<QuiEstCeClient>()
        every { clientMock.requeteEssai() } throws QuiEstCeException("Serveur injoignable")
        assertThrows<QuiEstCeException> {
            clientMock.requeteEssai()
        }
    }


    //-----------TEST SUR LA CREATION PARTIE-----------

    @Test
    fun CreaPartieTC1() { //id négative
        assertThrows<IllegalArgumentException> {
            client.requeteCreationPartie(-1, cleJ1)
        }
    }

    @Test
    fun CreaPartieTC2() { //clé trop courte
        assertThrows<IllegalArgumentException> {
            client.requeteCreationPartie(idJ1, "coucou")
        }
    }

    @Test
    fun CreaPartieTC3() { //id incorrecte
        assertThrows<QuiEstCeException> {
            client.requeteCreationPartie(1111111, cleJ1)
        }
    }

    @Test
    fun CreaPartieTC4() { //clé incorrecte
        assertThrows<IllegalArgumentException> {
            client.requeteCreationPartie(idJ1, "a".repeat(31))
        }
    }

    @Test
    fun CreaPartieTC5() { //vérifie si la partie est bien créée
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        assertNotNull(idPartie)
    }


    //-----------TEST SUR LA REQUETE DE l'ETAT D'UNE PARTIE-----------

    @Test
    fun RequeteEtatPartieTC1() { //id négative
        assertThrows<IllegalArgumentException> {
            client.requeteEtatPartie(-1)
        }
    }

    @Test
    fun RequeteEtatPartieTC2() { //id partie incorrect
        assertThrows<QuiEstCeException> {
            client.requeteEtatPartie(1239010)
        }
    }

    @Test
    fun RequeteEtatPartieTC3() { //id partie bien lancée
        val partie = client.requeteCreationPartie(idJ1, cleJ1)
        val etat = client.requeteEtatPartie(partie)
        assertNotNull(etat)
    }

    
    //-----------TEST SUR LA REQUETE REJOINDRE PARTIE-----------

    @Test
    fun RequeteRejoindrePartieTC1() { //id partie négative
        assertThrows<IllegalArgumentException> {
            client.requeteRejoindrePartie(-1, idJ1, cleJ1)
        }
    }

    @Test
    fun RequeteRejoindrePartieTC2() { //id joueur négative
        assertThrows<IllegalArgumentException> {
            client.requeteRejoindrePartie(10, -1, cleJ1)
        }
    }

    @Test
    fun RequeteRejoindrePartieTC3() { //clé longueur pas respectée
        assertThrows<IllegalArgumentException> {
            client.requeteRejoindrePartie(10, idJ1, "coucou")
        }
    }

    @Test
    fun RequeteRejoindrePartieTC4() { //id partie incorrect
        assertThrows<QuiEstCeException> {
            client.requeteRejoindrePartie(123451243, idJ1, cleJ1)
        }
    }

    @Test
    fun RequeteRejoindrePartieTC5() { //clé joueur incorrect
        assertThrows<IllegalArgumentException> {
            client.requeteRejoindrePartie(10, idJ1, "j".repeat(31))
        }
    }

    @Test
    fun RequeteRejoindrePartieTC6() { //simule une panne serveur
        val clientMock = mockk<QuiEstCeClient>()
        every {
            clientMock.requeteRejoindrePartie(
                10, idJ1, cleJ1
            )
        } throws QuiEstCeException("Serveur injoignable")

        assertThrows<QuiEstCeException> {
            clientMock.requeteRejoindrePartie(10, idJ1, cleJ1)
        }
    }

    @Test
    fun RequeteRejoindrePartieTC7() { //partie bien lancée
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        val partieStart = client.requeteRejoindrePartie(idPartie, idJ2, cleJ2)
        assertNotNull(partieStart)
    }


    //-----------TEST SUR LA REQUETE CHOIX PERSONNAGE-----------

    @Test
    fun RequeteChoixPersoTC1() { //clé joueur incorrect
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        client.requeteRejoindrePartie(idPartie, idJ2, cleJ2)
        assertThrows<IllegalArgumentException> {
            client.requeteChoixPersonnage(idPartie, idJ1, "j".repeat(31), 1, 1)
        }
    }

    @Test
    fun RequeteChoixPersoTC2() { //id négative
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        client.requeteRejoindrePartie(idPartie, idJ2, cleJ2)
        assertThrows<IllegalArgumentException> {
            client.requeteChoixPersonnage(-1, idJ1, cleJ1, 1, 1)
        }
    }

    @Test
    fun RequeteChoixPersoTC3() { //clé longueur incorrect
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        client.requeteRejoindrePartie(idPartie, idJ2, cleJ2)
        assertThrows<IllegalArgumentException> {
            client.requeteChoixPersonnage(idPartie, idJ1, "coucou", 1, 1)
        }
    }

    @Test
    fun RequeteChoixPersoTC4() { //ligne pas entre 0 et 3
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        client.requeteRejoindrePartie(idPartie, idJ2, cleJ2)
        assertThrows<IllegalArgumentException> {
            client.requeteChoixPersonnage(idPartie, idJ1, cleJ1, 100, 1)
        }
    }

    @Test
    fun RequeteChoixPersoTC5() { //colonne pas entre 0 et 5
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        client.requeteRejoindrePartie(idPartie, idJ2, cleJ2)
        assertThrows<IllegalArgumentException> {
            client.requeteChoixPersonnage(idPartie, idJ1, cleJ1, 1, 100)
        }
    }

    @Test
    fun RequeteChoixPersoTC6() { //tout va bien
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        client.requeteRejoindrePartie(idPartie, idJ2, cleJ2)
        assertNotNull(client.requeteChoixPersonnage(idPartie, idJ1, cleJ1, 1, 1))
    }


    //-----------TEST SUR LA REQUETE GRILLE JOUEUR-----------

    @Test
    fun RequeteGrilleJoueurTC1() {
        assertThrows<IllegalArgumentException> { // idPartie est négative
            client.requeteGrilleJoueur(-1, idJ1)
        }
    }

    @Test
    fun RequeteGrilleJoueurTC2() { // idJoueur est négative
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        assertThrows<IllegalArgumentException> {
            client.requeteGrilleJoueur(idPartie, -1)
        }
    }

    @Test
    fun RequeteGrilleJoueurTC3() { // l'idJoueur n'existe pas sur le serveur
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        assertThrows<QuiEstCeException> {
            client.requeteGrilleJoueur(idPartie, 1111111)
        }
    }

    @Test
    fun RequeteGrilleJoueurTC4() { // Test correct (qui ne renvoi par rien) avec l'id du joueur 1
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        assertNotNull(client.requeteGrilleJoueur(idPartie, idJ1))
    }

    @Test
    fun RequeteGrilleJoueurTC5() { // Test correct (qui ne renvoi par rien) avec l'id du joueur 2
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        client.requeteRejoindrePartie(idPartie, idJ2, cleJ2)
        assertNotNull(client.requeteGrilleJoueur(idPartie, idJ2))
    }

    @Test
    fun RequeteGrilleJoueurTC6() { // Test correct (qui ne renvoi par rien) avec l'id du joueur 2
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        client.requeteRejoindrePartie(idPartie, idJ2, cleJ2)
        assert(client.requeteGrilleJoueur(idPartie, idJ2).size == 4)
    }

    @Test
    fun RequeteGrilleJoueurTC7() { // Test correct (qui ne renvoi par rien) avec l'id du joueur 2
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        client.requeteRejoindrePartie(idPartie, idJ2, cleJ2)
        assert(client.requeteGrilleJoueur(idPartie, idJ2)[0].size == 6)
    }

    //-----------TEST SUR LA REQUETE JOUEURS-----------

    @Test
    fun RequeteJoueursTC1() { // Test correct (qui ne renvoi par rien)
        assertNotNull(client.requeteJoueurs())
    }

    @Test
    fun RequeteJoueursTC2() { // Test correct (qui ne renvoi pas une liste vide)
        assert(client.requeteJoueurs().isNotEmpty())
    }


    //-----------TEST SUR LA LISTE PARTIES-----------

    @Test
    fun RequeteListePartiesTC1() { // Test correct (qui ne renvoi par rien)
        assertNotNull(client.requeteListeParties())
    }

    @Test
    fun RequeteListePartiesTC2() { // Test correct (qui ne renvoi pas une liste vide)
        assert(client.requeteListeParties().isNotEmpty())
    }


    //-----------TEST SUR LA LISTE PARTIES CREES-----------

    @Test
    fun RequeteListePartiesTermineesTC1() { // Test correct (qui ne renvoi pas rien)
        assertNotNull(client.requeteListePartiesTerminees())
    }

    @Test
    fun RequeteListePartiesTermineesTC2() { // Test correct (qui ne renvoi pas une liste vide)
        assert(client.requeteListePartiesTerminees().isNotEmpty())
    }

    @Test
    fun RequeteListePartiesTermineesTC3() { // il y a moins de parties terminées que de parties créées et en attente d'être rejointes
        assert(client.requeteListePartiesTerminees().size < client.requeteListeParties().size)
    }


    //-----------TEST SUR LA LISTE PARTIES CREES-----------

    @Test
    fun RequeteListePartiesCreesTC1() { // Test correct (qui ne renvoi pas rien)
        assertNotNull(client.requeteListePartiesCreees())
    }

    @Test
    fun RequeteListePartiesCreesTC2() { // Test correct (qui ne renvoi pas une liste vide)
        assert(client.requeteListePartiesCreees().isNotEmpty())
    }

    @Test
    fun RequeteListePartiesCreesTC3() { // il y a moins de parties créées et en attente d'être rejointes, que de parties totales
        assert(client.requeteListePartiesCreees().size < client.requeteListeParties().size)
    }


    //-----------TEST SUR LA REQUETE DONNER REPONSE-----------

    @Test
    fun RequeteDonnerReponseTC1() { // cleJoueur incorrecte
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        assertThrows<IllegalArgumentException> {
            client.requeteDonnerReponse(idPartie, idJ1, "j".repeat(31), "oui")
        }
    }

    @Test
    fun RequeteDonnerReponseTC2() { // idJoueur est négative
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        assertThrows<IllegalArgumentException> {
            client.requeteDonnerReponse(idPartie, -1, cleJ1, "oui")
        }
    }

    @Test
    fun RequeteDonnerReponseTC3() { // idPartie est négative
        assertThrows<IllegalArgumentException> {
            client.requeteDonnerReponse(-1, idJ1, cleJ1, "oui")
        }
    }

    @Test
    fun RequeteDonnerReponseTC4() { // QuiEstCeException car l'état de la partie n'est pas bon
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        assertThrows<QuiEstCeException> {
            client.requeteDonnerReponse(idPartie, idJ1, cleJ1, "oui")
        }
    }

    @Test
    fun RequeteDonnerReponseTC5() { // reponse n'est pas "oui" ou "non"
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        assertThrows<IllegalArgumentException> {
            client.requeteDonnerReponse(idPartie, idJ1, cleJ1, "reponse")
        }
    }

    @Test
    fun RequeteDonnerReponseTC6() { // Test correct (ne renvoi pas rien)
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        client.requeteRejoindrePartie(idPartie, idJ2, cleJ2)
        client.requeteGrilleJoueur(idPartie, idJ1)
        client.requeteGrilleJoueur(idPartie, idJ2)
        client.requeteChoixPersonnage(idPartie, idJ1, cleJ1, 1, 1)
        client.requeteChoixPersonnage(idPartie, idJ2, cleJ2, 2, 2)
        client.requetePoserQuestion(idPartie, idJ1, cleJ1, "question")
        assertNotNull(client.requeteDonnerReponse(idPartie, idJ2, cleJ2, "oui"))
    }


    //-----------TEST SUR LA REQUETE POSER QUESTION-----------

    @Test
    fun RequetePoserQuestionTC1() { // cleJoueur incorrecte
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        assertThrows<IllegalArgumentException> {
            client.requetePoserQuestion(idPartie, idJ1, "j".repeat(31), "question")
        }
    }

    @Test
    fun RequetePoserQuestionTC2() { // idJoueur est négative
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        assertThrows<IllegalArgumentException> {
            client.requetePoserQuestion(idPartie, -1, cleJ1, "question")
        }
    }

    @Test
    fun RequetePoserQuestionTC3() { // idPartie est négative
        assertThrows<IllegalArgumentException> {
            client.requetePoserQuestion(-1, idJ1, cleJ1, "question")
        }
    }

    @Test
    fun RequetePoserQuestionTC4() { // QuiEstCeException car l'état de la partie n'est pas bon
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        assertThrows<QuiEstCeException> {
            client.requetePoserQuestion(idPartie, idJ1, cleJ1, "question")
        }
    }

    @Test
    fun RequetePoserQuestionTC5() { // Test correct (ne renvoi pas rien)
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        client.requeteRejoindrePartie(idPartie, idJ2, cleJ2)
        client.requeteGrilleJoueur(idPartie, idJ1)
        client.requeteGrilleJoueur(idPartie, idJ2)
        client.requeteChoixPersonnage(idPartie, idJ1, cleJ1, 1, 1)
        client.requeteChoixPersonnage(idPartie, idJ2, cleJ2, 2, 2)
        assertNotNull(client.requetePoserQuestion(idPartie, idJ1, cleJ1, "question"))
    }


    //-----------TEST SUR LA REQUETE CHERCHER ENCORE-----------

    @Test
    fun RequeteChercherEncoreTC1() { // cleJoueur incorrecte
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        client.requeteRejoindrePartie(idPartie, idJ2, cleJ2)
        assertThrows<IllegalArgumentException> {
            client.requeteChercherEncore(idPartie, idJ1, "j".repeat(31))
        }
    }

    @Test
    fun RequeteChercherEncoreTC2() { // idPartie négative
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        client.requeteRejoindrePartie(idPartie, idJ2, cleJ2)
        assertThrows<IllegalArgumentException> {
            client.requeteChercherEncore(-1, idJ1, cleJ1)
        }
    }

    @Test
    fun RequeteChercherEncoreTC3() { // idJoueur négative
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        client.requeteRejoindrePartie(idPartie, idJ2, cleJ2)
        assertThrows<IllegalArgumentException> {
            client.requeteChercherEncore(idPartie, -1, cleJ1)
        }
    }

    @Test
    fun RequeteChercherEncoreTC4() { // QuiEstCeException car l'état de la partie n'est pas bon
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        client.requeteRejoindrePartie(idPartie, idJ2, cleJ2)
        assertThrows<QuiEstCeException> {
            client.requeteChercherEncore(idPartie, idJ1, cleJ1)
        }
    }

    @Test
    fun RequeteChercherEncoreTC5() { // test correct (qui ne renvoi pas rien)
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        client.requeteRejoindrePartie(idPartie, idJ2, cleJ2)
        client.requeteGrilleJoueur(idPartie, idJ1)
        client.requeteGrilleJoueur(idPartie, idJ2)
        client.requeteChoixPersonnage(idPartie, idJ1, cleJ1, 1, 1)
        client.requeteChoixPersonnage(idPartie, idJ2, cleJ2, 2, 2)
        client.requetePoserQuestion(idPartie, idJ1, cleJ1, "question")
        client.requeteDonnerReponse(idPartie, idJ2, cleJ2, "oui")
        assertNotNull(client.requeteChercherEncore(idPartie, idJ1, cleJ1))
    }


    //-----------TEST SUR LA REQUETE TROUVE-----------

    @Test
    fun RequeteTrouveTC1() { // idPartie est négative
        assertThrows<IllegalArgumentException> {
            client.requeteTrouve(-1, idJ1, cleJ1, 1, 1)
        }
    }

    @Test
    fun RequeteTrouveTC2() { // idJoueur est négative
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        assertThrows<IllegalArgumentException> {
            client.requeteTrouve(idPartie, -1, cleJ1, 1, 1)
        }
    }

    @Test
    fun RequeteTrouveTC3() { // cleJoueur incorrecte
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        assertThrows<IllegalArgumentException> {
            client.requeteTrouve(idPartie, idJ1, "coucou", 1, 1)
        }
    }

    @Test
    fun RequeteTrouveTC4() { // valeur de ligne trop grande
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        assertThrows<IllegalArgumentException> {
            client.requeteTrouve(idPartie, idJ1, cleJ1, 100, 1)
        }
    }

    @Test
    fun RequeteTrouveTC5() { // valeur de colonne trop grande
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        assertThrows<IllegalArgumentException> {
            client.requeteTrouve(idPartie, idJ1, cleJ1, 1, 6)
        }
    }

    @Test
    fun RequeteTrouveTC6() { // test correct avec idJoueur de joueur 1
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        client.requeteRejoindrePartie(idPartie, idJ2, cleJ2)
        client.requeteGrilleJoueur(idPartie, idJ1)
        client.requeteGrilleJoueur(idPartie, idJ2)
        client.requeteChoixPersonnage(idPartie, idJ1, cleJ1, 1, 1)
        client.requeteChoixPersonnage(idPartie, idJ2, cleJ2, 2, 2)
        client.requetePoserQuestion(idPartie, idJ1, cleJ1, "question")
        client.requeteDonnerReponse(idPartie, idJ2, cleJ2, "oui")
        assert(!client.requeteTrouve(idPartie, idJ1, cleJ1, 1, 1))
    }

    @Test
    fun RequeteTrouveTC7() { // test correct avec idJoueur de joueur 2
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        client.requeteRejoindrePartie(idPartie, idJ2, cleJ2)
        client.requeteGrilleJoueur(idPartie, idJ1)
        client.requeteGrilleJoueur(idPartie, idJ2)
        client.requeteChoixPersonnage(idPartie, idJ1, cleJ1, 1, 1)
        client.requeteChoixPersonnage(idPartie, idJ2, cleJ2, 2, 2)
        client.requetePoserQuestion(idPartie, idJ1, cleJ1, "question")
        client.requeteDonnerReponse(idPartie, idJ2, cleJ2, "oui")
        assert(client.requeteTrouve(idPartie, idJ1, cleJ1, 2, 2))
    }
}