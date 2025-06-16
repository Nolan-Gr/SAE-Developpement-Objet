package modele

class GrillePersonnageV2(
    private var grille: List<List<Personnage>>,
) {
    var liste: Array<Array<Personnage>>

    init {
        val lignes = grille.size
        val colonnes = grille[0].size
        liste = Array(lignes) { i -> Array(colonnes) { j -> Personnage("", "", "") } }

        for (i in 0 until lignes) {
            for (j in 0 until colonnes) {
                val case = grille[i][j]
                liste[i][j] = Personnage(
                    nom = case.getNom(),
                    prenom = case.getPrenom(),
                    photoUrl = case.getPhotoUrl()
                )
            }
        }
    }


    fun getGrille(): Array<Array<Personnage>>{
        return liste
    }

    fun getPerso(perso: Personnage): Personnage?{
        for (i in 0  until grille.size){
            for (j in 0 until grille[0].size){
                if(liste[i][j] == perso){
                    return liste[i][j]
                }
            }
        }
        return null
    }
}