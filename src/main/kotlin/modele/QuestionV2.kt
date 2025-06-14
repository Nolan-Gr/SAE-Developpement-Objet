package modele

class QuestionV2 : ActionV2() {
    private var texte: String = ""

    fun getQuestions(): String {
        return texte
    }

    fun setQuestions(texte: String) {
        this.texte = texte
    }
}