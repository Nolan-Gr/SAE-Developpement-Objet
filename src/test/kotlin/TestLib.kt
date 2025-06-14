import info.but1.sae2025.QuiEstCeClient
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.util.network.UnresolvedAddressException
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

    var client: QuiEstCeClient = QuiEstCeClient("172.26.69.145", 8080)
    var id_joueur1 = client.requeteCreationJoueur("Grillet", "Nolan")
    var id_joueur2 = client.requeteCreationJoueur("Loyer", "Lohan")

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

    @ParameterizedTest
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
    }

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
    }


}