package com.example.reviewapp

import android.provider.SyncStateContract
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

class ContentProvider {

    companion object {
        const val BASE_URL = "https://pokeapi.co/api/v2/"
    }

    var counter = 0

    data class PokedexListEntry(
        val name: String,
        val imgUrl: String,
        val number: Int
    )

    data class PokemonList(
        val count: Int,
        val next: String,
        val previous: Any,
        val results: List<Result>
    )

    data class Result(
        val name: String,
        val url: String
    )

    val api: PokeApi = Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl(BASE_URL)
            .build()
            .create(PokeApi::class.java)


    sealed class Resource<T>(val data: T? = null, val message: String? = null) {
        class Success<T>(data: T) : Resource<T>(data)
        class Error<T>(message: String, data: T? = null) : Resource<T>(data, message)
        class Loading<T>(data: T? = null) : Resource<T>(data)
    }

    suspend fun getPokemonList(limit: Int, offset: Int): Resource<List<PokedexListEntry>> {
        val response = try {
            api.getPokemonList(limit, offset)

        } catch (e: Exception) {
            return Resource.Error(e.message ?: "An unknown error occured.")
        }
        return Resource.Success(response.results.map{
            val number = if(it.url.endsWith("/")) {
                it.url.dropLast(1).takeLastWhile { it.isDigit() }
            } else {
                it.url.takeLastWhile { it.isDigit() }
            }
            val url = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/${number}.png"
            PokedexListEntry(it.name, url, counter++)
        })
    }

    interface PokeApi {

        @GET("pokemon")
        suspend fun getPokemonList(
            @Query("limit") limit: Int,
            @Query("offset") offset: Int
        ): PokemonList
    }
}