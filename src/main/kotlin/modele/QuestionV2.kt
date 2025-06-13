package modele

class Question {
    private var texte: String = ""

    fun getQuestions(): String {
        return texte
    }

    fun setQuestions(texte: String) {
        this.texte = texte
    }
}