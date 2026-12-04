package com.jysusale.hyrulecompendium.data.remote

import com.jysusale.hyrulecompendium.data.remote.model.ApiEnvelope
import com.jysusale.hyrulecompendium.data.remote.model.CompendiumEntryDto
import com.jysusale.hyrulecompendium.utils.Constants
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface HyruleApi {
    @GET("v3/compendium/category/{category}")
    suspend fun getCategoryEntries(
        @Path("category") category: String,
        @Query("game") game: String = Constants.DEFAULT_GAME
    ): ApiEnvelope<List<CompendiumEntryDto>>

    @GET("v3/compendium/entry/{entry}")
    suspend fun getEntry(
        @Path("entry") entry: String,
        @Query("game") game: String = Constants.DEFAULT_GAME
    ): ApiEnvelope<CompendiumEntryDto>
}
