package com.exiels.tessera.data.remote

import com.exiels.tessera.domain.model.Product
import retrofit2.http.GET

interface TesseraApi {
    @GET("products")
    suspend fun getProducts(): List<Product>
}
