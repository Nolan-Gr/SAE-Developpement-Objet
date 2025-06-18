import controleur.*
import info.but1.sae2025.QuiEstCeClient
import javafx.application.Application
import javafx.scene.Scene
import javafx.stage.Stage
import modele.ModelePartie
import vue.AccueilVue
import vue.ChargementVue
import vue.FinPartieVue
import vue.PartieVue

val dimensionx = 1000.0
val dimensiony = 800.0

class MainQuiEstCe: Application() {
    override fun start(primaryStage: Stage) {
        println("Hello, World!")
        var client: QuiEstCeClient
        client = QuiEstCeClient("172.26.69.145", 8080)
        client.requeteEssai()

        val partieVue = PartieVue()
        val model = ModelePartie(client)
        val accueilVue = AccueilVue()
        val sceneaccueil = Scene(accueilVue, dimensionx, dimensiony)
        val chargementVue = ChargementVue()
        val chargementScene = Scene(chargementVue, dimensionx, dimensiony)
        val partieScene = Scene(partieVue, 1000.0, 800.0)
        val finpartievue = FinPartieVue()
        val finpartiescene = Scene(finpartievue, dimensionx, dimensiony)

        // Boutons
        val boutoncreation = accueilVue.creerPartieBtn
        val boutonannuler = chargementVue.btnAnnuler
        val boutoncreationjoueur = accueilVue.connexionBtn
        val boutonListeJoueurs = accueilVue.listeJoueursBtn
        val boutonrejoindrepartie = accueilVue.rejoindrePartieBtn
        val boutonenvoyer = partieVue.sendButton
        val boutonreponse = partieVue.getreponse
        val boutonquestion = partieVue.getquestion
        val boutonoui = partieVue.yesButton
        val boutonnon = partieVue.noButton
        val boutonjesaispas = partieVue.neSaisPasButton
        val boutondeviner = partieVue.guessButton
        val boutonmenu = finpartievue.boutonMenuPrincipal
        val boutonActualiserParties = accueilVue.actualiserPartiesBtn
        val boutonhistorique = partieVue.historyButton

        // Contrôleurs
        val controleurListeParties = ControleurListeParties(accueilVue, model)

        // Configuration des contrôleurs - UTILISATION DES NOUVEAUX CONTRÔLEURS SIMPLIFIÉS
        accueilVue.fixeControleurBouton(boutoncreation,
            ControleurCreationPartie(accueilVue, model, chargementScene, partieScene, primaryStage, chargementVue, partieVue, finpartiescene))
        accueilVue.fixeControleurBouton(boutoncreationjoueur,
            ControleurCreationJoueur(accueilVue, model))
        accueilVue.fixeControleurBouton(boutonListeJoueurs,
            ControleurListeJoueurs(model, primaryStage))
        accueilVue.fixeControleurBouton(boutonrejoindrepartie,
            ControleurRejoindrePartie(accueilVue, model, chargementScene, partieScene, primaryStage, chargementVue, partieVue, finpartiescene))
        chargementVue.fixeControleurBouton(boutonannuler,
            ControleurAnnulerChargement(chargementVue, model, sceneaccueil, primaryStage))

        // Contrôleurs de partie - NOUVEAUX CONTRÔLEURS SIMPLIFIÉS
        partieVue.fixeControleurBouton(boutonenvoyer, ControleurEnvoyerQuestion(partieVue, model))
        partieVue.fixeControleurBouton(boutonquestion, ControleurGetQuestion(partieVue, model))
        partieVue.fixeControleurBouton(boutonreponse, ControleurGetReponse(partieVue, model))
        partieVue.fixeControleurBouton(boutonoui, ControleurOui(partieVue, model))
        partieVue.fixeControleurBouton(boutonnon, ControleurNon(partieVue, model))
        partieVue.fixeControleurBouton(boutonjesaispas, ControleurJeSaisPas(partieVue, model))
        partieVue.fixeControleurBouton(boutondeviner,
            ControleurDeviner(partieVue, model, finpartiescene, finpartievue, primaryStage))
        partieVue.fixeControleurBouton(boutonhistorique, ControleurHistorique(partieVue, model))

        // Autres contrôleurs
        finpartievue.fixeControleurBouton(boutonmenu,
            ControleurRetourMenu(finpartievue, model, sceneaccueil, accueilVue, primaryStage))
        accueilVue.fixeControleurBouton(boutonActualiserParties, controleurListeParties)

        // Initialisation
        controleurListeParties.handle(null)
        ControleurPerdant(partieVue, model, finpartiescene, primaryStage)

        primaryStage.scene = sceneaccueil
        primaryStage.show()
    }
}

fun main() {
    Application.launch(MainQuiEstCe()::class.java)
}