import controleur.ControleurAnnulerChargement
import controleur.ControleurRejoindrePartie
import info.but1.sae2025.QuiEstCeClient
import javafx.application.Application
import javafx.scene.Scene
import javafx.stage.Stage
import modele.ModelePartie
import vue.AccueilVue
import vue.ChargementVue
import vue.FinPartieVue
import kotlin.random.Random

val dimensionx = 800.0
val dimensiony = 600.0

class MainQuiEstCe: Application() {
    override fun start(primaryStage: Stage) {

        val model = ModelePartie()
        val accueilVue = AccueilVue()
        val sceneaccueil = Scene(accueilVue, dimensionx, dimensiony)
        val chargementVue = ChargementVue()
        val chargementScene = Scene(chargementVue, dimensionx, dimensiony)
        val boutonrejoindre = accueilVue.rejoindrePartieBtn
        val boutonannuler = chargementVue.btnAnnuler
        accueilVue.fixeControleurBouton(boutonrejoindre, ControleurRejoindrePartie(accueilVue,model,chargementScene,primaryStage))
        chargementVue.fixeControleurBouton(boutonannuler, ControleurAnnulerChargement(chargementVue,model,sceneaccueil,primaryStage))
        primaryStage.scene = sceneaccueil
        primaryStage.show()
    }
}

fun main() {
    println("Hello, World!")
    var client: QuiEstCeClient
    client = QuiEstCeClient("172.26.69.145", 8080)
    // configuration à modifier bien entendu
    client.requeteEssai()
    Application.launch(MainQuiEstCe()::class.java)
}