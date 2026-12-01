package com.example.practica_1_segundo_parcial.model

data class Data(
    val _id: Int,
    val allies: List<Any>,
    val enemies: List<Any>,
    val films: List<String>,
    val imageUrl: String?,
    val name: String,
    val parkAttractions: List<String>,
    val shortFilms: List<String>,
    val tvShows: List<String>,
    val url: String,
    val videoGames: List<String>
){
    fun aResumen(): DisneyResumen = DisneyResumen(id = _id, nombre = name, imagenUrl = imageUrl)
}

data class DisneyResumen(
    val id: Int,
    val nombre: String,
    val imagenUrl: String?
)