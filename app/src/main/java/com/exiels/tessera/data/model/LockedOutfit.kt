package com.exiels.tessera.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "locked_outfits")
data class LockedOutfit(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val date: Long = System.currentTimeMillis(),
    val vibe: String,
    val hairStyling: String = "Natural",
    val garmentIds: String, // Comma-separated IDs
    val imageUrl: String? = null
)
