package com.moltobene.app.data.db

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Fts4
import androidx.room.FtsOptions
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val language: String?,
    val servings: Int?,
    val servingsUnit: String?,
    val sourceType: String?,
    val sourceName: String?,
    val sourceUrl: String?,
    val sourcePage: String?,
    /** Seit Version 3 der Datenbank (0.25.0). */
    val videoUrl: String?,
    val notes: String,
    val favorite: Boolean,
    val isDraft: Boolean,
    val prepMinutes: Int?,
    val totalMinutes: Int?,
    val originalText: String?,
    val createdAt: Long,
    val updatedAt: Long,
)

@Entity(
    tableName = "ingredients",
    foreignKeys = [
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("recipeId")],
)
data class IngredientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recipeId: String,
    val position: Int,
    val text: String,
    val isHeading: Boolean,
    val quantity: Double?,
    val unit: String?,
)

@Entity(
    tableName = "steps",
    foreignKeys = [
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("recipeId")],
)
data class StepEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recipeId: String,
    val position: Int,
    val text: String,
)

@Entity(
    tableName = "recipe_photos",
    foreignKeys = [
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("recipeId")],
)
data class RecipePhotoEntity(
    @PrimaryKey val photoId: String,
    val recipeId: String,
    val position: Int,
    /** [KIND_PHOTO] für Fotos des Gerichts, [KIND_PAGE] für Originalseiten (seit Datenbank-Version 2). */
    @ColumnInfo(defaultValue = KIND_PHOTO) val kind: String = KIND_PHOTO,
) {
    companion object {
        const val KIND_PHOTO = "photo"
        const val KIND_PAGE = "page"
    }
}

@Entity(
    tableName = "recipe_tags",
    primaryKeys = ["recipeId", "name"],
    foreignKeys = [
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("recipeId")],
)
data class RecipeTagEntity(
    val recipeId: String,
    val name: String,
    val predefinedKey: String?,
)

/**
 * Suchverzeichnis (Volltextsuche) über Titel, Zutaten und Notizen.
 * unicode61 findet auch ohne Umlaute/Akzente („kase“ findet „Käse“).
 */
@Fts4(tokenizer = FtsOptions.TOKENIZER_UNICODE61, notIndexed = ["recipeId"])
@Entity(tableName = "recipe_search")
data class RecipeSearchEntity(
    val recipeId: String,
    val title: String,
    val ingredients: String,
    val notes: String,
)

/** Kennung und Titel eines Rezepts. */
data class RecipeTitleRow(val id: String, val title: String)

/** Zeile der Sammlungsliste: nur das, was die Liste anzeigt. */
data class RecipeSummaryRow(
    val id: String,
    val title: String,
    val isDraft: Boolean,
    val favorite: Boolean,
    val createdAt: Long,
    val photoId: String?,
    val totalMinutes: Int?,
    val servings: Int?,
    val servingsUnit: String?,
)

data class RecipeWithDetails(
    @Embedded val recipe: RecipeEntity,
    @Relation(parentColumn = "id", entityColumn = "recipeId")
    val ingredients: List<IngredientEntity>,
    @Relation(parentColumn = "id", entityColumn = "recipeId")
    val steps: List<StepEntity>,
    @Relation(parentColumn = "id", entityColumn = "recipeId")
    val photos: List<RecipePhotoEntity>,
    @Relation(parentColumn = "id", entityColumn = "recipeId")
    val tags: List<RecipeTagEntity>,
    @Relation(parentColumn = "id", entityColumn = "recipeId")
    val phases: List<PhaseEntity>,
)

/** Alles, was zu einem Rezept gespeichert wird – für das Schreiben in einem Schritt. */
data class RecipeRows(
    val recipe: RecipeEntity,
    val ingredients: List<IngredientEntity>,
    val steps: List<StepEntity>,
    val photos: List<RecipePhotoEntity>,
    val tags: List<RecipeTagEntity>,
    val phases: List<PhaseEntity>,
    val search: RecipeSearchEntity,
)

/** Phase im Zeitplan eines Teigs (#71), seit Datenbank-Version 4. */
@Entity(
    tableName = "recipe_phases",
    foreignKeys = [
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("recipeId")],
)
data class PhaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recipeId: String,
    val position: Int,
    val text: String,
    val minMinutes: Int,
    val maxMinutes: Int,
    val place: String,
)

/**
 * Laufender Teig (#71), seit Datenbank-Version 4. [doneAt] sind die Abschlusszeiten der Phasen, durch Komma getrennt.
 * Seit Version 5 (Uhrzeiten, 0.77.0): [bakeAt] geplanter Backtermin, [planned] noch nicht gestartet (dann ist
 * [startedAt] der geplante Start), [stretchMinutes] Verlängerung (oder Kürzung) der längsten Ruhezeit beim Start.
 * Seit Version 6 (0.78.0): [durations] selbst geänderte Dauern einzelner Phasen, „Phase:Minuten“ durch Komma getrennt.
 */
@Entity(
    tableName = "dough_runs",
    foreignKeys = [
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("recipeId")],
)
data class DoughRunEntity(
    @PrimaryKey val id: String,
    val recipeId: String,
    val startedAt: Long,
    val doneAt: String,
    val bakeAt: Long? = null,
    @ColumnInfo(defaultValue = "0") val planned: Boolean = false,
    @ColumnInfo(defaultValue = "0") val stretchMinutes: Int = 0,
    @ColumnInfo(defaultValue = "") val durations: String = "",
)
