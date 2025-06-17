//package modele
//
//import javafx.scene.image.Image
//
//class Personnage(val nom: String, val prenom: String, val image: Image) {
//    override fun toString(): String {
//        return "Personnage(nom='$nom', prenom='$prenom')"
//    }
//}
//
////
////    // Getters pour accéder aux propriétés privées si nécessaire
////    fun getNom(): String = nom
////    fun getPrenom(): String = prenom
////    fun getPhotoUrl(): String = URLEncoder.encode(photoUrl, "UTF-8")
////
////    fun setNom(nouveauNom: String) {
////        nom = nouveauNom
////    }
////
////    fun setPrenom(nouveauPrenom: String) {
////        prenom = nouveauPrenom
////    }
////
////    fun setPhotoUrl(nouvelleUrl: String) {
////        photoUrl = URLEncoder.encode(nouvelleUrl, "UTF-8")
////    }
////
////    override fun toString(): String {
////        return "Personnage(nom='$nom', prenom='$prenom', photoUrl='$photoUrl')"
////    }
////
////    override fun equals(other: Any?): Boolean {
////        if (other !is PersonnageV2) return false
////        return nom == other.nom && prenom == other.prenom && photoUrl == other.photoUrl
////    }
////}