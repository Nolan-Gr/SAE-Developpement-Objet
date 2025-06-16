package modele

class GrillePersonnageV2(
    var grille: List<List<info.but1.sae2025.data.Personnage>>,
    val serveur: QuiEstCeClient
) {
    var liste: Array<Array<PersonnageV2>>

    init {
        val lignes = grille.size
        val colonnes = grille[0].size
        liste = Array(lignes) { i -> Array(colonnes) { j -> PersonnageV2("", "", "") } }

        for (i in 0 until lignes) {
            for (j in 0 until colonnes) {
                val case = grille[i][j]
                liste[i][j] = PersonnageV2(
                    nom = case.getNom(),
                    prenom = case.getPrenom(),
                    photoUrl = case.getPhotoUrl()
                )
            }
        }
    }


    fun getGrille(): Array<Array<PersonnageV2>>{
        return liste
    }

    fun getPerso(perso: PersonnageV2): PersonnageV2?{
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