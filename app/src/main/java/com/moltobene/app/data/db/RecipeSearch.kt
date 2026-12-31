package com.moltobene.app.data.db

import androidx.sqlite.db.SimpleSQLiteQuery
import androidx.sqlite.db.SupportSQLiteQuery
import com.moltobene.app.data.SearchQuery

/**
 * Suche im Kochbuch: Jedes Wort muss vorkommen – als Wortanfang in Titel, Zutaten oder Notizen (Suchverzeichnis), mitten in
 * einem Wort in Titel oder Zutaten, in einem Schlagwort oder im Namen der Quelle. Eingaben gehen nur als gebundene Werte in
 * die Abfrage, nie als Teil des Befehls.
 */
internal object RecipeSearch {

    /** @param tagLabels Namen der mitgelieferten Schlagwörter (Kennung → angezeigter Text) */
    fun query(words: List<SearchQuery.Word>, tagLabels: Map<String, String>): SupportSQLiteQuery {
        val values = mutableListOf<Any?>()
        val conditions = words.joinToString(" AND ") { word ->
            val parts = mutableListOf("id IN (SELECT recipeId FROM recipe_search WHERE recipe_search MATCH ?)")
            values += word.match
            if (word.inside.isNotEmpty()) {
                fun anyOf(vararg columns: String): String = columns.joinToString(" OR ") { column ->
                    word.inside.joinToString(" OR ") { pattern ->
                        values += pattern
                        "$column LIKE ?"
                    }
                }
                parts += "id IN (SELECT recipeId FROM recipe_search WHERE ${anyOf("title", "ingredients")})"
                parts += "id IN (SELECT recipeId FROM recipe_tags WHERE predefinedKey IS NULL AND (${anyOf("name")}))"
                parts += anyOf("sourceName")
            }
            val keys = SearchQuery.tagKeys(word, tagLabels)
            if (keys.isNotEmpty()) {
                parts += "id IN (SELECT recipeId FROM recipe_tags WHERE predefinedKey IN (${keys.joinToString(", ") { "?" }}))"
                values.addAll(keys)
            }
            parts.joinToString(" OR ", prefix = "(", postfix = ")")
        }
        return SimpleSQLiteQuery(
            """
            SELECT id, title, isDraft, favorite, createdAt, totalMinutes, servings, servingsUnit,
                (SELECT photoId FROM recipe_photos WHERE recipe_photos.recipeId = recipes.id AND kind = 'photo'
                 ORDER BY position LIMIT 1) AS photoId
            FROM recipes
            WHERE $conditions
            ORDER BY title COLLATE NOCASE, createdAt
            """.trimIndent(),
            values.toTypedArray(),
        )
    }
}
