package com.jysusale.hyrulecompendium.data.remote.model

import com.google.gson.annotations.SerializedName

data class ApiEnvelope<T>(
    @SerializedName("data") val data: T? = null
)
