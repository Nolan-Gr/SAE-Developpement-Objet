package modele

import info.but1.sae2025.QuiEstCeClient
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class isValidStateTest {

    private lateinit var client: QuiEstCeClient
    private lateinit var model : ModelePartie
    val listeEtat : List<String> = listOf("creee", "initialisation", "IniTiaLiSATion", "attente_question", "aTteNTe_QueStiON", "attente_reponse", "attente_reflexion", "terminee", "faux_etat")

    @BeforeEach
    fun initialisationPartie() {
        client = QuiEstCeClient("172.26.69.145", 8080)
        model = ModelePartie(client)
    }

    @Test
    fun isValidStateTC1() {
        assert(model.isValidState(listeEtat[0]))
    }

    @Test
    fun isValidStateTC2() {
        assert(model.isValidState(listeEtat[1]))
    }

    @Test
    fun isValidStateTC3() {
        assert(model.isValidState(listeEtat[2]))
    }

    @Test
    fun isValidStateTC4() {
        assert(model.isValidState(listeEtat[3]))
    }

    @Test
    fun isValidStateTC5() {
        assert(model.isValidState(listeEtat[4]))
    }

    @Test
    fun isValidStateTC6() {
        assert(model.isValidState(listeEtat[5]))
    }

    @Test
    fun isValidStateTC7() {
        assert(model.isValidState(listeEtat[6]))
    }

    @Test
    fun isValidStateTC8() {
        assert(model.isValidState(listeEtat[7]))
    }

    @Test
    fun isValidStateTC9() {
        assert(!model.isValidState(listeEtat[8]))
    }

}