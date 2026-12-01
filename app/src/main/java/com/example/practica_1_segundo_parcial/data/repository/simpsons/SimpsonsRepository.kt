package com.example.practica_1_segundo_parcial.data.repository.simpsons

import com.example.practica_1_segundo_parcial.data.mapper.toDomain
import com.example.practica_1_segundo_parcial.data.remote.RetrofitClient
import com.example.practica_1_segundo_parcial.data.remote.SimpsonsApiService
import com.example.practica_1_segundo_parcial.model.SimpsonsResponse

interface SimpsonsRepository {
    suspend fun getCharacters(page: Int): SimpsonsResponse

    companion object {
        val instance: SimpsonsRepository by lazy {
            DefaultSimpsonsRepository(RetrofitClient.simpsonsApi)
        }
    }
}

class DefaultSimpsonsRepository(
    private val api: SimpsonsApiService
) : SimpsonsRepository {
    override suspend fun getCharacters(page: Int): SimpsonsResponse =
        api.getCharacters(page).toDomain()
}
