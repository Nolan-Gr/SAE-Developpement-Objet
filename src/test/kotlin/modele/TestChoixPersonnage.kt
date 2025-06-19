import info.but1.sae2025.QuiEstCeClient
import info.but1.sae2025.data.IdentificationJoueur
import info.but1.sae2025.data.Joueur
import info.but1.sae2025.exceptions.QuiEstCeException
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.util.network.UnresolvedAddressException
import io.mockk.every
import io.mockk.mockk
import modele.JoueurV2
import modele.ModelePartie
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.net.ConnectException
import kotlin.test.assertEquals
import kotlin.test.assertNotNull


class TestChoixPersonnage {

    private lateinit var client: QuiEstCeClient
    private var idJ1: Int
    private var idJ2: Int
    private var cleJ1: String
    private var cleJ2: String
    private var model1: ModelePartie? = null
    private var model2: ModelePartie? = null

    init {
        idJ1 = 297164235
        idJ2 = 1595861368
        cleJ1 = "1bd241b9bb01f6d0c23c5898e1753efa"
        cleJ2 = "bd830f3130f0439e8e3a9776b401a827"
    }


    @BeforeEach
    fun lancementServ() {
        client = QuiEstCeClient("172.26.69.145", 8080)
        model1 = ModelePartie(client)
        model2 = ModelePartie(client)
        val idJoueur1 = IdentificationJoueur(idJ1, cleJ1)
        val joueur1 = JoueurV2("TestJoueurChoixPerso", "1", idJoueur1)
        model1?.joueur = joueur1
        val idJoueur2 = IdentificationJoueur(idJ2, cleJ2)
        val joueur2 = JoueurV2("TestJoueurChoixPerso", "2", idJoueur2)
        model2?.joueur = joueur2
    }

    @Test
    fun choixPersonnageTC1() {
        val idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        model1?.server?.requeteRejoindrePartie(idPartie, idJ2, cleJ2)
        model1?.grillePersonnage = model1?.server?.requeteGrilleJoueur(idPartie, idJ1)
        model2?.grillePersonnage = model2?.server?.requeteGrilleJoueur(idPartie, idJ2)
        assertThrows<QuiEstCeException> {
            model1?.choixPersonnage(-1, -1)
        }
    }

    @Test
    fun choixPersonnageTC2() {
        model1 = ModelePartie(client)
        assertThrows<QuiEstCeException> {
            model1?.choixPersonnage(0,0)
        }
    }

    @Test
    fun choixPersonnageTC3() {
        model1?.idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        val idPartie = model1?.idPartie?.toInt() ?: 0
        model2?.server?.requeteRejoindrePartie(idPartie, idJ2, cleJ2)
        model2?.idPartie = idPartie
        model1?.grillePersonnage = model1?.server?.requeteGrilleJoueur(idPartie, idJ1)
        model2?.grillePersonnage = model2?.server?.requeteGrilleJoueur(idPartie, idJ2)
        model1?.choixPersonnage(1,1)
        model2?.choixPersonnage(2,2)
        assertEquals("ATTENTE_QUESTION",model1?.server?.requeteEtatPartie(idPartie)?.etape?.name)
    }

    @Test
    fun choixPersonnageTC4() {
        model1?.idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        val idPartie = model1?.idPartie?.toInt() ?: 0
        model2?.server?.requeteRejoindrePartie(idPartie, idJ2, cleJ2)
        model2?.idPartie = idPartie
        model1?.grillePersonnage = model1?.server?.requeteGrilleJoueur(idPartie, idJ1)
        model2?.grillePersonnage = model2?.server?.requeteGrilleJoueur(idPartie, idJ2)
        model1?.choixPersonnage(1,1)
        assertEquals("INITIALISATION",client.requeteEtatPartie(idPartie).etape.name)
    }


    @Test
    fun choixPersonnageTC5() {
        model1?.idPartie = client.requeteCreationPartie(idJ1, cleJ1)
        val idPartie = model1?.idPartie?.toInt() ?: 0
        model2?.server?.requeteRejoindrePartie(idPartie, idJ2, cleJ2)
        model2?.idPartie = idPartie
        model1?.choixPersonnage(1,1)
        model2?.choixPersonnage(2,2)
        assertEquals("INITIALISATION",client.requeteEtatPartie(idPartie).etape.name)
    }
}

   