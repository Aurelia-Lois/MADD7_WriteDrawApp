package com.example.madd7_writedrawapp.ui.theme

/** A piece of public work shown in Home / Feed / Read screens. */
data class Work(val author: String, val title: String, val body: String)

object Sample {
    const val DAILY_PROMPT = "Write about a feeling you long for yet already experience"

    val maya = Work(
        author = "@maya",
        title = "Things I Never Said",
        body = "I used to think home was a place I had not found yet. " +
                "Then you passed me the chipped blue cup, and for a moment, I stopped looking."
    )

    val ari = Work(
        author = "@ari",
        title = "A quiet kind of morning",
        body = "Prompt: Draw the quiet in an ordinary object"
    )
}