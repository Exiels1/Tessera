package com.exiels.tessera.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "skincare_products")
data class SkincareProduct(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val category: String, // Cleanser, Moisturizer, Serum, Sunscreen, Treatment
    val imageUri: String? = null,
    val isFavorite: Boolean = false
)

@Entity(tableName = "routine_steps")
data class RoutineStep(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val productId: String,
    val productName: String,
    val productCategory: String,
    val productImageUri: String?,
    val timeOfDay: String, // Morning, Evening
    val stepOrder: Int,
    val isCompleted: Boolean = false,
    val date: String // YYYY-MM-DD
)
