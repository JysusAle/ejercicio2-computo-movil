package com.jysusale.hyrulecompendium.data.remote.model

import com.google.gson.annotations.SerializedName

data class CompendiumEntryDto(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("category") val category: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("image") val image: String? = null,
    @SerializedName("common_locations") val commonLocations: List<String>? = null
)
