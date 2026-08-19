package com.exiels.tessera.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "clothes")
data class Clothes(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val category: String,      // Top, Bottom, Shoes, Outerwear, Accessory
    val color: String,
    val material: String,      // Cotton, Linen, Wool, Denim, Silk, Polyester
    val season: String,        // Summer, Winter, Spring, Autumn, All
    val style: String,         // Casual, Formal, Sporty, Bohemian, Minimalist
    val occasion: String,      // Work, Casual, Evening, Gym, Travel
    val imageUri: String = "", // Path to image
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
