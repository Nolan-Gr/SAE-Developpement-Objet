import info.but1.sae2025.QuiEstCeClient
import javafx.application.Application
import javafx.scene.Scene
import javafx.stage.Stage
import kotlin.random.Random

class MainQuiEstCe: Application() {
    override fun start(primaryStage: Stage) {

        //val model = Cercle()
        val vue = AccueilVue()
        val scene = Scene(vue, 500.0, 550.0)
        primaryStage.scene = scene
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