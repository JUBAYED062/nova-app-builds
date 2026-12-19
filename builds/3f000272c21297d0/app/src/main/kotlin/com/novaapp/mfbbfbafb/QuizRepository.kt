package com.novaapp.mfbbfbafb

object QuizRepository {
    val questions = listOf(
        Question(
            text = "Quelle est la capitale de la France ?",
            options = listOf("Londres", "Berlin", "Paris", "Madrid"),
            correctIndex = 2
        ),
        Question(
            text = "Combien font 7 x 8 ?",
            options = listOf("54", "56", "64", "62"),
            correctIndex = 1
        ),
        Question(
            text = "Quel est le plus grand océan de la Terre ?",
            options = listOf("Océan Atlantique", "Océan Indien", "Océan Arctique", "Océan Pacifique"),
            correctIndex = 3
        ),
        Question(
            text = "En quelle année l'homme a-t-il marché sur la Lune ?",
            options = listOf("1969", "1971", "1965", "1973"),
            correctIndex = 0
        ),
        Question(
            text = "Quel élément chimique a pour symbole 'O' ?",
            options = listOf("Or", "Oxygène", "Osmium", "Ozone"),
            correctIndex = 1
        )
    )
}