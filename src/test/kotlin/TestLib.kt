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
    joueur1 : id = 600970250 ; cle = d88bc12e4e6c92c1bc3830fafffb6a61 ; nom/prenom = "test_Nono"
    joueur2 : id = 1323451152 ; cle = 845f7889177389813e718a6416120276 ; nom/prenom = "test_Lolo"
     **/

    @BeforeEach
    fun lancementServ() {
        client = QuiEstCeClient("172.26.69.145", 8080)
    }

    //-----------TEST CONSTRUCTEUR-----------

    @Test
    fun ConstructeurExceptions_TC1() {
        assertThrows<UnresolvedAddressException> {
            QuiEstCeClient("coucou", 8080)
        }
    }

    @Test
    fun ConstructeurExceptions_TC2() {
        assertThrows<ConnectException> {
            QuiEstCeClient("coucou.com", 8080)
        }
    }

    @Test
    fun ConstructeurExceptions_TC3() {
        assertThrows<ConnectTimeoutException> {
            QuiEstCeClient("172.26.69.0", 8080)
        }
    }

    @Test
    fun ConstructeurExceptions_TC4() {
        assertThrows<ConnectException> {
            QuiEstCeClient("172.26.69.145", 47)
        }
    }

    @Test
    fun ConstructeurCorrect() {
        assertNotNull(client)
    }

    //-----------TEST SUR LA CREATION DE JOUEUR-----------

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
        fun joueurProvider(): Stream<Arguments> {
            return Stream.of(
                Arguments.of("Grillet", "Nolan"),
                Arguments.of("Loyer", "Lohan"),
                Arguments.of("Loyer", "Nolan"),
                Arguments.of("Grillet", "Lohan"),
            )
        }
    } **/

    @Test
    fun CreaJoueur_Exceptions(){
        assertThrows<IllegalArgumentException> {
            client.requeteCreationJoueur("","")
        }

        assertThrows<IllegalArgumentException> {
            client.requeteCreationJoueur("Grillet","")
        }

        assertThrows<IllegalArgumentException> {
            client.requeteCreationJoueur("","Nono")
        }

       assertThrows<QuiEstCeException> {
           client.requeteCreationJoueur("Grillet","Nolan") //joueur déjà existant
       }
    }

    //-----------TEST SUR LA REQUETE DE JOUEUR-----------

    @Test
    fun RequeteJoueur_TC1(){
        val idJoueur = client.requeteJoueur(600970250)
        assertNotNull(idJoueur)
    }

    @Test
    fun RequeteJoueur_TC2(){
        assertThrows<IllegalArgumentException> {
            client.requeteJoueur(-1)
        }
    }

    @Test
    fun RequeteJoueur_TC3(){
        assertThrows<QuiEstCeException> {
            client.requeteJoueur(1234569182)
        }
    }

    //-----------TEST SUR LA REQUETE ESSAI-----------

    @Test
    fun RequeteEssai_TC1(){
        assertEquals("Prêt à jouer à Qui-est-ce ?", client.requeteEssai())
    }

    @Test
    fun RequeteEssai_TC2(){
        val clientMock = mockk<QuiEstCeClient>()
        every { clientMock.requeteEssai() } throws QuiEstCeException("Serveur injoignable")

        assertThrows<QuiEstCeException> {
            clientMock.requeteEssai()
        }
    }

    //-----------TEST SUR LA CREATION PARTIE-----------

    @Test
    fun CreaPartie_TC1(){
        assertThrows<IllegalArgumentException> {
            client.requeteCreationPartie(-1, "d88bc12e4e6c92c1bc3830fafffb6a61")
        }
    }

    @Test
    fun CreaPartie_TC2(){
        assertThrows<IllegalArgumentException> {
            client.requeteCreationPartie(600970250, "coucou")
        }
    }

    @Test
    fun CreaPartie_TC3(){
        assertThrows<QuiEstCeException> {
            client.requeteCreationPartie(1239010, "d88bc12e4e6c92c1bc3830fafffb6a61")
        }
    }

    @Test
    fun CreaPartie_TC4(){
        assertThrows<IllegalArgumentException> {
            client.requeteCreationPartie(600970250, "a".repeat(31))
        }
    }

    @Test
    fun CreaPartie_TC5(){
        val EtatPartie = client.requeteCreationPartie(600970250, "d88bc12e4e6c92c1bc3830fafffb6a61")
        assertNotNull(EtatPartie)
    }

    //-----------TEST SUR LA REQUETE DE l'ETAT D'UNE PARTIE-----------

    @Test
    fun RequeteEtatPartie_TC1(){
        assertThrows<IllegalArgumentException> {
            client.requeteEtatPartie(-1)
        }
    }

    @Test
    fun RequeteEtatPartie_TC2(){
        assertThrows<QuiEstCeException> {
            client.requeteEtatPartie(1239010)
        }
    }

    @Test
    fun RequeteEtatPartie_TC3(){
        val partie = client.requeteCreationPartie(600970250, "d88bc12e4e6c92c1bc3830fafffb6a61")
        val etat = client.requeteEtatPartie(partie)
        assertNotNull(etat)
    }

    //-----------TEST SUR LA REQUETE REJOINDRE PARTIE-----------

    @Test
    fun RequeteRejoindrePartie_TC1(){
        assertThrows<IllegalArgumentException> {
            client.requeteRejoindrePartie(-1, 600970250, "d88bc12e4e6c92c1bc3830fafffb6a61")
        }
    }

    @Test
    fun RequeteRejoindrePartie_TC2(){
        assertThrows<IllegalArgumentException> {
            client.requeteRejoindrePartie(10, -1, "d88bc12e4e6c92c1bc3830fafffb6a61")
        }
    }

    @Test
    fun RequeteRejoindrePartie_TC3(){
        assertThrows<IllegalArgumentException> {
            client.requeteRejoindrePartie(10, 600970250, "coucou")
        }
    }

    @Test
    fun RequeteRejoindrePartie_TC4(){
        assertThrows<QuiEstCeException> {
            client.requeteRejoindrePartie(123451243, 600970250, "d88bc12e4e6c92c1bc3830fafffb6a61")
        }
    }

    @Test
    fun RequeteRejoindrePartie_TC5(){
        assertThrows<IllegalArgumentException> {
            client.requeteRejoindrePartie(10, 600970250, "j".repeat(31))
        }
    }

    @Test
    fun RequeteRejoindrePartie_TC6(){
        val clientMock = mockk<QuiEstCeClient>()
        every { clientMock.requeteRejoindrePartie(10, 600970250, "d88bc12e4e6c92c1bc3830fafffb6a61") } throws QuiEstCeException("Serveur injoignable")

        assertThrows<QuiEstCeException> {
            clientMock.requeteRejoindrePartie(10, 600970250, "d88bc12e4e6c92c1bc3830fafffb6a61")
        }
    }

    @Test
    fun RequeteRejoindrePartie_TC7(){
        val idPartie = client.requeteCreationPartie(600970250, "d88bc12e4e6c92c1bc3830fafffb6a61")
        val partieStart = client.requeteRejoindrePartie(idPartie, 1323451152, "845f7889177389813e718a6416120276")
        assertNotNull(partieStart)
    }

    //-----------TEST SUR LA REQUETE CHOIX PERSONNAGE-----------

    @Test
    fun RequeteChoixPerso_TC1(){
        val idPartie = client.requeteCreationPartie(600970250, "d88bc12e4e6c92c1bc3830fafffb6a61")
        client.requeteRejoindrePartie(idPartie, 1323451152, "845f7889177389813e718a6416120276")
        assertThrows<IllegalArgumentException> {
            client.requeteChoixPersonnage(idPartie, 600970250, "j".repeat(31),1,1)
        }
    }

    @Test
    fun RequeteChoixPerso_TC2(){
        val idPartie = client.requeteCreationPartie(600970250, "d88bc12e4e6c92c1bc3830fafffb6a61")
        client.requeteRejoindrePartie(idPartie, 1323451152, "845f7889177389813e718a6416120276")
        assertThrows<IllegalArgumentException> {
            client.requeteChoixPersonnage(-1, 600970250, "d88bc12e4e6c92c1bc3830fafffb6a61",1,1)
        }
    }

    @Test
    fun RequeteChoixPerso_TC3(){
        val idPartie = client.requeteCreationPartie(600970250, "d88bc12e4e6c92c1bc3830fafffb6a61")
        client.requeteRejoindrePartie(idPartie, 1323451152, "845f7889177389813e718a6416120276")
        assertThrows<IllegalArgumentException> {
            client.requeteChoixPersonnage(idPartie, 600970250, "coucou",1,1)
        }
    }

    @Test
    fun RequeteChoixPerso_TC4(){
        val idPartie = client.requeteCreationPartie(600970250, "d88bc12e4e6c92c1bc3830fafffb6a61")
        client.requeteRejoindrePartie(idPartie, 1323451152, "845f7889177389813e718a6416120276")
        assertThrows<IllegalArgumentException> {
            client.requeteChoixPersonnage(idPartie, 600970250, "d88bc12e4e6c92c1bc3830fafffb6a61",100,1)
        }
    }

    @Test
    fun RequeteChoixPerso_TC5(){
        val idPartie = client.requeteCreationPartie(600970250, "d88bc12e4e6c92c1bc3830fafffb6a61")
        client.requeteRejoindrePartie(idPartie, 1323451152, "845f7889177389813e718a6416120276")
        assertThrows<IllegalArgumentException> {
            client.requeteChoixPersonnage(idPartie, 600970250, "d88bc12e4e6c92c1bc3830fafffb6a61",1,100)
        }
    }

    @Test
    fun RequeteChoixPerso_TC6(){
        val idPartie = client.requeteCreationPartie(600970250, "d88bc12e4e6c92c1bc3830fafffb6a61")
        client.requeteRejoindrePartie(idPartie, 1323451152, "845f7889177389813e718a6416120276")
        assertNotNull(client.requeteChoixPersonnage(idPartie, 600970250, "d88bc12e4e6c92c1bc3830fafffb6a61",1,1))
    }

}