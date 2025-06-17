//package modele
//
//class GrillePersonnageV2(personnages: List<List<info.but1.sae2025.data.Personnage>>) {
//    private val grille: MutableList<MutableList<info.but1.sae2025.data.Personnage>> = mutableListOf()
//
//    init {
//        initialiserGrille(personnages)
//    }
//
//    private fun initialiserGrille(personnages: List<List<info.but1.sae2025.data.Personnage>>) {
//        // Vérifiez que la structure de la liste est correcte (4x6)
//        if (personnages.size == 4 && personnages.all { it.size == 6 }) {
//            grille.addAll(personnages.map { it.toMutableList() })
//        } else {
//            throw IllegalArgumentException("La grille doit être une liste de 4 listes, chacune contenant 6 personnages.")
//        }
//    }
//
//    fun getElement(row: Int, col: Int): info.but1.sae2025.data.Personnage? {
//        return if (row in 0 until 4 && col in 0 until 6) {
//            grille[row][col]
//        } else {
//            null
//        }
//    }
//}