import info.but1.sae2025.QuiEstCeClient
import info.but1.sae2025.exceptions.QuiEstCeException
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.util.network.UnresolvedAddressException
import io.mockk.every
import io.mockk.mockk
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

    private var client: QuiEstCeClient = QuiEstCeClient("172.26.69.145", 8080)

    //IL FAUT PENSER A CHANGER LES NOMS OU PRENOMS AVANT D'EXEC
    private val joueur1 = client.requeteCreationJoueur("r200020020000", "tututuutututu")
    private val joueur2 = client.requeteCreationJoueur("r2000200200", "tututuutututuu")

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
        val idJoueur = client.requeteJoueur(joueur1.id)
        assertNotNull(joueur1)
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
            client.requeteCreationPartie(-1, joueur1.cle)
        }
    }

    @Test
    fun CreaPartie_TC2(){
        assertThrows<IllegalArgumentException> {
            client.requeteCreationPartie(joueur1.id, "coucou")
        }
    }

    @Test
    fun CreaPartie_TC3(){
        assertThrows<QuiEstCeException> {
            client.requeteCreationPartie(1239010, joueur1.cle)
        }
    }

    @Test
    fun CreaPartie_TC4(){
        assertThrows<IllegalArgumentException> {
            client.requeteCreationPartie(joueur1.id, "a".repeat(32))
        }
    }

    @Test
    fun CreaPartie_TC5(){
        val EtatPartie = client.requeteCreationPartie(joueur1.id, joueur1.cle)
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
        val partie = client.requeteCreationPartie(joueur1.id, joueur1.cle)
        val etat = client.requeteEtatPartie(partie)
        assertNotNull(etat)
    }

}