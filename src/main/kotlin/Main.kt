import controleur.ControleurAnnulerChargement
import controleur.ControleurCreationJoueur
import controleur.ControleurCreationPartie
//import controleur.ControleurEnvoyerQuestion
import controleur.ControleurListeJoueurs
import controleur.ControleurRejoindrePartie
import info.but1.sae2025.QuiEstCeClient
import javafx.application.Application
import javafx.scene.Scene
import javafx.stage.Stage
import modele.ModelePartie
import vue.AccueilVue
import vue.ChargementVue
import vue.PartieVue

val dimensionx = 1000.0
val dimensiony = 800.0

class MainQuiEstCe: Application() {
    override fun start(primaryStage: Stage) {
        println("Hello, World!")
        var client: QuiEstCeClient
        client = QuiEstCeClient("172.26.69.145", 8080)
        // configuration à modifier bien entendu
        client.requeteEssai()

        val partieVue = PartieVue()
        var grille = partieVue.creerGrille()
        val model = ModelePartie(client)
        model.grillePersonnage = grille
        val accueilVue = AccueilVue()
        val sceneaccueil = Scene(accueilVue, dimensionx, dimensiony)
        val chargementVue = ChargementVue()
        val chargementScene = Scene(chargementVue, dimensionx, dimensiony)
        val partieScene = Scene(partieVue, 1000.0, 800.0)
        val boutoncreation = accueilVue.creerPartieBtn
        val boutonannuler = chargementVue.btnAnnuler
        val boutontest = chargementVue.testAlexis
        val boutoncreationjoueur = accueilVue.connexionBtn
        val boutonListeJoueurs = accueilVue.listeJoueursBtn
        val boutonrejoindrepartie = accueilVue.rejoindrePartieBtn
        //val boutonenvoyer = partieVue.sendButton
        accueilVue.fixeControleurBouton(boutoncreation, ControleurCreationPartie(accueilVue,model,chargementScene,primaryStage))
        accueilVue.fixeControleurBouton(boutoncreationjoueur, ControleurCreationJoueur(accueilVue,model))
        accueilVue.fixeControleurBouton(boutonListeJoueurs, ControleurListeJoueurs(model, primaryStage))
        accueilVue.fixeControleurBouton(boutonrejoindrepartie, ControleurRejoindrePartie(accueilVue,model,partieScene,primaryStage))
        chargementVue.fixeControleurBouton(boutonannuler, ControleurAnnulerChargement(chargementVue,model,sceneaccueil,primaryStage))
        chargementVue.fixeControleurBouton(boutontest, ControleurAnnulerChargement(chargementVue,model,partieScene,primaryStage))
        //partieVue.fixeControleurBouton(boutonenvoyer, ControleurEnvoyerQuestion(partieVue,model))
        primaryStage.scene = sceneaccueil
        primaryStage.show()
    }
}

fun main() {
    Application.launch(MainQuiEstCe()::class.java)
}