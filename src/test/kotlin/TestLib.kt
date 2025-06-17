import info.but1.sae2025.QuiEstCeClient
import info.but1.sae2025.exceptions.QuiEstCeException
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.util.network.UnresolvedAddressException
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.net.ConnectException
import java.util.stream.Stream
import kotlin.test.assertEquals
import kotlin.test.assertNotNull


class TestLib {

    private lateinit var client: QuiEstCeClient

    /** UTILISEZ CA POUR LES TESTS
    joueur1 : id = 1320508227 ; cle = 30bbd416656666f7c925569364abbd94 ; nom/prenom = "testnom1"
    joueur2 : id = 1266642353 ; cle = 8467a8aec63bafc49d8ef15f36ed1594 ; nom/prenom = "testnom2"
     **/

    @BeforeEach
    fun lancementServ() {
        client = QuiEstCeClient("172.26.69.145", 8080)
    }

    /**-----------TEST CONSTRUCTEUR-----------**/

    @Test
    fun ConstructeurExceptions_TC1() { //hote incorrect
        assertThrows<UnresolvedAddressException> {
            QuiEstCeClient("coucou", 8080)
        }
    }

    @Test
    fun ConstructeurExceptions_TC2() { //connexion impossible (hôte injoignable)
        assertThrows<ConnectException> {
            QuiEstCeClient("coucou.com", 8080)
        }
    }

    @Test
    fun ConstructeurExceptions_TC3() { //connexion impossible (IP inconnue)
        assertThrows<ConnectTimeoutException> {
            QuiEstCeClient("172.26.69.0", 8080)
        }
    }

    @Test
    fun ConstructeurExceptions_TC4() { //connexion impossible (port d'écoute déjà réservé)
        assertThrows<ConnectException> {
            QuiEstCeClient("172.26.69.145", 47)
        }
    }

    @Test
    fun ConstructeurCorrect() { //client est correctement configuré
        assertNotNull(client)
    }

    /**-----------TEST SUR LA CREATION DE JOUEUR-----------**/

    /** @ParameterizedTest    ATTENTION LE TEST FONCTIONNE QU'UNE FOIS AVEC LES PRENOMS ET NOMS DONNES
    @MethodSource("joueurProvider")
    fun testRequeteCreationJoueur(nom: String, prenom: String) {
    val joueur = client.requeteCreationJoueur(nom, prenom)
    val recupJoueur = client.requeteJoueur(joueur.id)
    assertEquals(nom, recupJoueur.nom)
    assertEquals(prenom, recupJoueur.prenom)
    }
    companion object {
    @JvmStatic
    fun joueurProvider(): Stream<Arguments> { //tests paramétriques testant la création du joueur
    return Stream.of(
    Arguments.of("Grillet", "Nolan"),
    Arguments.of("Loyer", "Lohan"),
    Arguments.of("Loyer", "Nolan"),
    Arguments.of("Grillet", "Lohan"),
    )
    }
    } **/

    @Test
    fun CreaJoueur_Exceptions() {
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
    fun RequeteJoueur_TC1_prenom() { //test prenom
        val idJoueur = client.requeteJoueur(1320508227)
        assertEquals("testprenom1" , idJoueur.prenom)
    }

    @Test
    fun RequeteJoueur_TC1_nom() { //test nom
        val idJoueur = client.requeteJoueur(1320508227)
        assertEquals("testnom1" , idJoueur.nom)
    }

    @Test
    fun RequeteJoueur_TC2() { //id négative
        assertThrows<IllegalArgumentException> {
            client.requeteJoueur(-1)
        }
    }

    @Test
    fun RequeteJoueur_TC3() { //id incorrect
        assertThrows<QuiEstCeException> {
            client.requeteJoueur(1111111)
        }
    }

    //-----------TEST SUR LA REQUETE ESSAI-----------

    @Test
    fun RequeteEssai_TC1() { //regarde si requeteEssai() fonctionne
        assertEquals("Prêt à jouer à Qui-est-ce ?", client.requeteEssai())
    }

    @Test
    fun RequeteEssai_TC2() { //simule une panne serveur
        val clientMock = mockk<QuiEstCeClient>()
        every { clientMock.requeteEssai() } throws QuiEstCeException("Serveur injoignable")
        assertThrows<QuiEstCeException> {
            clientMock.requeteEssai()
        }
    }

    //-----------TEST SUR LA CREATION PARTIE-----------

    @Test
    fun CreaPartie_TC1() { //id négative
        assertThrows<IllegalArgumentException> {
            client.requeteCreationPartie(-1, "30bbd416656666f7c925569364abbd94")
        }
    }

    @Test
    fun CreaPartie_TC2() { //clé trop courte
        assertThrows<IllegalArgumentException> {
            client.requeteCreationPartie(1320508227, "coucou")
        }
    }

    @Test
    fun CreaPartie_TC3() { //id incorrecte
        assertThrows<QuiEstCeException> {
            client.requeteCreationPartie(1111111, "30bbd416656666f7c925569364abbd94")
        }
    }

    @Test
    fun CreaPartie_TC4() { //clé incorrecte
        assertThrows<IllegalArgumentException> {
            client.requeteCreationPartie(1320508227, "a".repeat(31))
        }
    }

    @Test
    fun CreaPartie_TC5() { //vérifie si la partie est bien créée
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        assertNotNull(idPartie)
    }


    //-----------TEST SUR LA REQUETE DE l'ETAT D'UNE PARTIE-----------

    @Test
    fun RequeteEtatPartie_TC1() { //id négative
        assertThrows<IllegalArgumentException> {
            client.requeteEtatPartie(-1)
        }
    }

    @Test
    fun RequeteEtatPartie_TC2() { //id partie incorrect
        assertThrows<QuiEstCeException> {
            client.requeteEtatPartie(1239010)
        }
    }

    @Test
    fun RequeteEtatPartie_TC3() { //id partie bien lancée
        val partie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        val etat = client.requeteEtatPartie(partie)
        assertNotNull(etat)
    }

    //-----------TEST SUR LA REQUETE REJOINDRE PARTIE-----------

    @Test
    fun RequeteRejoindrePartie_TC1() { //id partie négative
        assertThrows<IllegalArgumentException> {
            client.requeteRejoindrePartie(-1, 1320508227, "30bbd416656666f7c925569364abbd94")
        }
    }

    @Test
    fun RequeteRejoindrePartie_TC2() { //id joueur négative
        assertThrows<IllegalArgumentException> {
            client.requeteRejoindrePartie(10, -1, "30bbd416656666f7c925569364abbd94")
        }
    }

    @Test
    fun RequeteRejoindrePartie_TC3() { //clé longueur pas respectée
        assertThrows<IllegalArgumentException> {
            client.requeteRejoindrePartie(10, 1320508227, "coucou")
        }
    }

    @Test
    fun RequeteRejoindrePartie_TC4() { //id partie incorrect
        assertThrows<QuiEstCeException> {
            client.requeteRejoindrePartie(123451243, 1320508227, "30bbd416656666f7c925569364abbd94")
        }
    }

    @Test
    fun RequeteRejoindrePartie_TC5() { //clé joueur incorrect
        assertThrows<IllegalArgumentException> {
            client.requeteRejoindrePartie(10, 1320508227, "j".repeat(31))
        }
    }

    @Test
    fun RequeteRejoindrePartie_TC6() { //simule une panne serveur
        val clientMock = mockk<QuiEstCeClient>()
        every {
            clientMock.requeteRejoindrePartie(
                10, 1320508227, "30bbd416656666f7c925569364abbd94"
            )
        } throws QuiEstCeException("Serveur injoignable")

        assertThrows<QuiEstCeException> {
            clientMock.requeteRejoindrePartie(10, 1320508227, "30bbd416656666f7c925569364abbd94")
        }
    }

    @Test
    fun RequeteRejoindrePartie_TC7() { //partie bien lancée
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        val partieStart = client.requeteRejoindrePartie(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594")
        assertNotNull(partieStart)
    }


    //-----------TEST SUR LA REQUETE CHOIX PERSONNAGE-----------

    @Test
    fun RequeteChoixPerso_TC1() { //clé joueur incorrect
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        client.requeteRejoindrePartie(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594")
        assertThrows<IllegalArgumentException> {
            client.requeteChoixPersonnage(idPartie, 1320508227, "j".repeat(31), 1, 1)
        }
    }

    @Test
    fun RequeteChoixPerso_TC2() { //id négative
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        client.requeteRejoindrePartie(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594")
        assertThrows<IllegalArgumentException> {
            client.requeteChoixPersonnage(-1, 1320508227, "30bbd416656666f7c925569364abbd94", 1, 1)
        }
    }

    @Test
    fun RequeteChoixPerso_TC3() { //clé longueur incorrect
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        client.requeteRejoindrePartie(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594")
        assertThrows<IllegalArgumentException> {
            client.requeteChoixPersonnage(idPartie, 1320508227, "coucou", 1, 1)
        }
    }

    @Test
    fun RequeteChoixPerso_TC4() { //ligne pas entre 0 et 3
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        client.requeteRejoindrePartie(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594")
        assertThrows<IllegalArgumentException> {
            client.requeteChoixPersonnage(idPartie, 1320508227, "30bbd416656666f7c925569364abbd94", 100, 1)
        }
    }

    @Test
    fun RequeteChoixPerso_TC5() { //colonne pas entre 0 et 5
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        client.requeteRejoindrePartie(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594")
        assertThrows<IllegalArgumentException> {
            client.requeteChoixPersonnage(idPartie, 1320508227, "30bbd416656666f7c925569364abbd94", 1, 100)
        }
    }

    @Test
    fun RequeteChoixPerso_TC6() { //tout va bien
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        client.requeteRejoindrePartie(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594")
        assertNotNull(client.requeteChoixPersonnage(idPartie, 1320508227, "30bbd416656666f7c925569364abbd94", 1, 1))
    }


    //-----------TEST SUR LA REQUETE GRILLE JOUEUR-----------

    @Test
    fun RequeteGrilleJoueur_TC1() {
        assertThrows<IllegalArgumentException> { // idPartie est négative
            client.requeteGrilleJoueur(-1, 1320508227)
        }
    }

    @Test
    fun RequeteGrilleJoueur_TC2() { // idJoueur est négative
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        assertThrows<IllegalArgumentException> {
            client.requeteGrilleJoueur(idPartie, -1)
        }
    }

    @Test
    fun RequeteGrilleJoueur_TC3() { // l'idJoueur n'existe pas sur le serveur
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        assertThrows<QuiEstCeException> {
            client.requeteGrilleJoueur(idPartie, 1111111)
        }
    }

    @Test
    fun RequeteGrilleJoueur_TC4() { // Test correct (qui ne renvoi par rien) avec l'id du joueur 1
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        assertNotNull(client.requeteGrilleJoueur(idPartie, 1320508227))
    }

    @Test
    fun RequeteGrilleJoueur_TC5() { // Test correct (qui ne renvoi par rien) avec l'id du joueur 2
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        client.requeteRejoindrePartie(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594")
        assertNotNull(client.requeteGrilleJoueur(idPartie, 1266642353))
    }

    @Test
    fun RequeteGrilleJoueur_TC6() { // Test correct (qui ne renvoi par rien) avec l'id du joueur 2
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        client.requeteRejoindrePartie(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594")
        assert(client.requeteGrilleJoueur(idPartie, 1266642353).size == 4)
    }

    @Test
    fun RequeteGrilleJoueur_TC7() { // Test correct (qui ne renvoi par rien) avec l'id du joueur 2
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        client.requeteRejoindrePartie(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594")
        assert(client.requeteGrilleJoueur(idPartie, 1266642353)[0].size == 6)
    }

    //-----------TEST SUR LA REQUETE JOUEURS-----------

    @Test
    fun RequeteJoueurs_TC1() { // Test correct (qui ne renvoi par rien)
        assertNotNull(client.requeteJoueurs())
    }

    @Test
    fun RequeteJoueurs_TC2() { // Test correct (qui ne renvoi pas une liste vide)
        assert(client.requeteJoueurs().isNotEmpty())
    }


    //-----------TEST SUR LA LISTE PARTIES-----------

    @Test
    fun RequeteListeParties_TC1() { // Test correct (qui ne renvoi par rien)
        assertNotNull(client.requeteListeParties())
    }

    @Test
    fun RequeteListeParties_TC2() { // Test correct (qui ne renvoi pas une liste vide)
        assert(client.requeteListeParties().isNotEmpty())
    }


    //-----------TEST SUR LA LISTE PARTIES CREES-----------

    @Test
    fun RequeteListePartiesTerminees_TC1() { // Test correct (qui ne renvoi pas rien)
        assertNotNull(client.requeteListePartiesTerminees())
    }

    @Test
    fun RequeteListePartiesTerminees_TC2() { // Test correct (qui ne renvoi pas une liste vide)
        assert(client.requeteListePartiesTerminees().isNotEmpty())
    }

    @Test
    fun RequeteListePartiesTerminees_TC3() { // il y a moins de parties terminées que de parties créées et en attente d'être rejointes
        assert(client.requeteListePartiesTerminees().size < client.requeteListeParties().size)
    }


    //-----------TEST SUR LA LISTE PARTIES CREES-----------

    @Test
    fun RequeteListePartiesCrees_TC1() { // Test correct (qui ne renvoi pas rien)
        assertNotNull(client.requeteListePartiesCreees())
    }

    @Test
    fun RequeteListePartiesCrees_TC2() { // Test correct (qui ne renvoi pas une liste vide)
        assert(client.requeteListePartiesCreees().isNotEmpty())
    }

    @Test
    fun RequeteListePartiesCrees_TC3() { // il y a moins de parties créées et en attente d'être rejointes, que de parties totales
        assert(client.requeteListePartiesCreees().size < client.requeteListeParties().size)
    }


    //-----------TEST SUR LA REQUETE DONNER REPONSE-----------

    @Test
    fun RequeteDonnerReponse_TC1() { // cleJoueur incorrecte
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        assertThrows<IllegalArgumentException> {
            client.requeteDonnerReponse(idPartie, 1320508227, "j".repeat(31), "oui")
        }
    }

    @Test
    fun RequeteDonnerReponse_TC2() { // idJoueur est négative
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        assertThrows<IllegalArgumentException> {
            client.requeteDonnerReponse(idPartie, -1, "30bbd416656666f7c925569364abbd94", "oui")
        }
    }

    @Test
    fun RequeteDonnerReponse_TC3() { // idPartie est négative
        assertThrows<IllegalArgumentException> {
            client.requeteDonnerReponse(-1, 1320508227, "30bbd416656666f7c925569364abbd94", "oui")
        }
    }

    @Test
    fun RequeteDonnerReponse_TC4() { // QuiEstCeException car l'état de la partie n'est pas bon
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        assertThrows<QuiEstCeException> {
            client.requeteDonnerReponse(idPartie, 1320508227, "30bbd416656666f7c925569364abbd94", "oui")
        }
    }

    @Test
    fun RequeteDonnerReponse_TC5() { // reponse n'est pas "oui" ou "non"
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        assertThrows<IllegalArgumentException> {
            client.requeteDonnerReponse(idPartie, 1320508227, "30bbd416656666f7c925569364abbd94", "reponse")
        }
    }

    @Test
    fun RequeteDonnerReponse_TC6() { // Test correct (ne renvoi pas rien)
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        client.requeteRejoindrePartie(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594")
        client.requeteGrilleJoueur(idPartie, 1320508227)
        client.requeteGrilleJoueur(idPartie, 1266642353)
        client.requeteChoixPersonnage(idPartie, 1320508227, "30bbd416656666f7c925569364abbd94", 1, 1)
        client.requeteChoixPersonnage(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594", 2, 2)
        client.requetePoserQuestion(idPartie, 1320508227, "30bbd416656666f7c925569364abbd94", "question")
        assertNotNull(client.requeteDonnerReponse(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594", "oui"))
    }


    //-----------TEST SUR LA REQUETE POSER QUESTION-----------

    @Test
    fun RequetePoserQuestion_TC1() { // cleJoueur incorrecte
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        assertThrows<IllegalArgumentException> {
            client.requetePoserQuestion(idPartie, 1320508227, "j".repeat(31), "question")
        }
    }

    @Test
    fun RequetePoserQuestion_TC2() { // idJoueur est négative
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        assertThrows<IllegalArgumentException> {
            client.requetePoserQuestion(idPartie, -1, "30bbd416656666f7c925569364abbd94", "question")
        }
    }

    @Test
    fun RequetePoserQuestion_TC3() { // idPartie est négative
        assertThrows<IllegalArgumentException> {
            client.requetePoserQuestion(-1, 1320508227, "30bbd416656666f7c925569364abbd94", "question")
        }
    }

    @Test
    fun RequetePoserQuestion_TC4() { // QuiEstCeException car l'état de la partie n'est pas bon
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        assertThrows<QuiEstCeException> {
            client.requetePoserQuestion(idPartie, 1320508227, "30bbd416656666f7c925569364abbd94", "question")
        }
    }

    @Test
    fun RequetePoserQuestion_TC5() { // Test correct (ne renvoi pas rien)
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        client.requeteRejoindrePartie(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594")
        client.requeteGrilleJoueur(idPartie, 1320508227)
        client.requeteGrilleJoueur(idPartie, 1266642353)
        client.requeteChoixPersonnage(idPartie, 1320508227, "30bbd416656666f7c925569364abbd94", 1, 1)
        client.requeteChoixPersonnage(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594", 2, 2)
        assertNotNull(client.requetePoserQuestion(idPartie, 1320508227, "30bbd416656666f7c925569364abbd94", "question"))
    }


    //-----------TEST SUR LA REQUETE CHERCHER ENCORE-----------

    @Test
    fun RequeteChercherEncore_TC1() { // cleJoueur incorrecte
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        client.requeteRejoindrePartie(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594")
        assertThrows<IllegalArgumentException> {
            client.requeteChercherEncore(idPartie, 1320508227, "j".repeat(31))
        }
    }

    @Test
    fun RequeteChercherEncore_TC2() { // idPartie négative
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        client.requeteRejoindrePartie(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594")
        assertThrows<IllegalArgumentException> {
            client.requeteChercherEncore(-1, 1320508227, "30bbd416656666f7c925569364abbd94")
        }
    }

    @Test
    fun RequeteChercherEncore_TC3() { // idJoueur négative
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        client.requeteRejoindrePartie(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594")
        assertThrows<IllegalArgumentException> {
            client.requeteChercherEncore(idPartie, -1, "30bbd416656666f7c925569364abbd94")
        }
    }

    @Test
    fun RequeteChercherEncore_TC4() { // QuiEstCeException car l'état de la partie n'est pas bon
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        client.requeteRejoindrePartie(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594")
        assertThrows<QuiEstCeException> {
            client.requeteChercherEncore(idPartie, 1320508227, "30bbd416656666f7c925569364abbd94")
        }
    }

    @Test
    fun RequeteChercherEncore_TC5() { // test correct (qui ne renvoi pas rien)
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        client.requeteRejoindrePartie(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594")
        client.requeteGrilleJoueur(idPartie, 1320508227)
        client.requeteGrilleJoueur(idPartie, 1266642353)
        client.requeteChoixPersonnage(idPartie, 1320508227, "30bbd416656666f7c925569364abbd94", 1, 1)
        client.requeteChoixPersonnage(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594", 2, 2)
        client.requetePoserQuestion(idPartie, 1320508227, "30bbd416656666f7c925569364abbd94", "question")
        client.requeteDonnerReponse(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594", "oui")
        assertNotNull(client.requeteChercherEncore(idPartie, 1320508227, "30bbd416656666f7c925569364abbd94"))
    }


    //-----------TEST SUR LA REQUETE TROUVE-----------

    @Test
    fun RequeteTrouve_TC1() { // idPartie est négative
        assertThrows<IllegalArgumentException> {
            client.requeteTrouve(-1, 1320508227, "30bbd416656666f7c925569364abbd94", 1, 1)
        }
    }

    @Test
    fun RequeteTrouve_TC2() { // idJoueur est négative
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        assertThrows<IllegalArgumentException> {
            client.requeteTrouve(idPartie, -1, "30bbd416656666f7c925569364abbd94", 1, 1)
        }
    }

    @Test
    fun RequeteTrouve_TC3() { // cleJoueur incorrecte
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        assertThrows<IllegalArgumentException> {
            client.requeteTrouve(idPartie, 1320508227, "coucou", 1, 1)
        }
    }

    @Test
    fun RequeteTrouve_TC4() { // valeur de ligne trop grande
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        assertThrows<IllegalArgumentException> {
            client.requeteTrouve(idPartie, 1320508227, "30bbd416656666f7c925569364abbd94", 100, 1)
        }
    }

    @Test
    fun RequeteTrouve_TC5() { // valeur de colonne trop grande
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        assertThrows<IllegalArgumentException> {
            client.requeteTrouve(idPartie, 1320508227, "30bbd416656666f7c925569364abbd94", 1, 6)
        }
    }

    @Test
    fun RequeteTrouve_TC6() { // test correct avec idJoueur de joueur 1
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        client.requeteRejoindrePartie(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594")
        client.requeteGrilleJoueur(idPartie, 1320508227)
        client.requeteGrilleJoueur(idPartie, 1266642353)
        client.requeteChoixPersonnage(idPartie, 1320508227, "30bbd416656666f7c925569364abbd94", 1, 1)
        client.requeteChoixPersonnage(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594", 2, 2)
        client.requetePoserQuestion(idPartie, 1320508227, "30bbd416656666f7c925569364abbd94", "question")
        client.requeteDonnerReponse(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594", "oui")
        assert(!client.requeteTrouve(idPartie, 1320508227, "30bbd416656666f7c925569364abbd94", 1, 1))
    }

    @Test
    fun RequeteTrouve_TC7() { // test correct avec idJoueur de joueur 2
        val idPartie = client.requeteCreationPartie(1320508227, "30bbd416656666f7c925569364abbd94")
        client.requeteRejoindrePartie(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594")
        client.requeteGrilleJoueur(idPartie, 1320508227)
        client.requeteGrilleJoueur(idPartie, 1266642353)
        client.requeteChoixPersonnage(idPartie, 1320508227, "30bbd416656666f7c925569364abbd94", 1, 1)
        client.requeteChoixPersonnage(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594", 2, 2)
        client.requetePoserQuestion(idPartie, 1320508227, "30bbd416656666f7c925569364abbd94", "question")
        client.requeteDonnerReponse(idPartie, 1266642353, "8467a8aec63bafc49d8ef15f36ed1594", "oui")
        assert(client.requeteTrouve(idPartie, 1320508227, "30bbd416656666f7c925569364abbd94", 2, 2))
    }
}