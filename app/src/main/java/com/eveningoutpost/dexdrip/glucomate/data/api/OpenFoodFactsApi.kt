package com.eveningoutpost.dexdrip.glucomate.data.api

import android.util.Log
import com.eveningoutpost.dexdrip.glucomate.data.model.FoodResult
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

/**
 * Open Food Facts API v2 client.
 *
 * Uses the v2 search endpoint which is more reliable than the
 * legacy cgi/search.pl endpoint. Searches globally (not AU-filtered)
 * because carb data is country-independent and AU coverage is limited.
 */
interface OpenFoodFactsApi {

    /**
     * V2 search endpoint — more reliable, better relevance ranking.
     *
     * Example URL:
     * https://world.openfoodfacts.org/api/v2/search?search_terms=white+bread&fields=...&page_size=25
     */
    // NOTE: we deliberately fetch a larger page and do NOT sort by popularity.
    // sort_by=unique_scans_n ranks by global scan count, which buries the actual
    // product the user typed (e.g. real "Vegemite") under generic best-sellers
    // (Coca-Cola, bottled water). We over-fetch and rank by name relevance client-side
    // (see rankForQuery) instead.
    @GET("api/v2/search")
    suspend fun searchV2(
        @Query("search_terms") query: String,
        @Query("page_size") pageSize: Int = 50,
        @Query("fields") fields: String = "product_name,brands,nutriments,serving_size,serving_quantity,image_small_url,code,countries_tags",
    ): SearchResponse

    /**
     * Legacy search endpoint — fallback if v2 fails.
     */
    @GET("cgi/search.pl")
    suspend fun searchLegacy(
        @Query("search_terms") query: String,
        @Query("search_simple") simple: Int = 1,
        @Query("action") action: String = "process",
        @Query("json") json: Int = 1,
        @Query("page_size") pageSize: Int = 50,
        @Query("fields") fields: String = "product_name,brands,nutriments,serving_size,serving_quantity,image_small_url,code,countries_tags",
    ): SearchResponse

    companion object {
        private const val TAG = "OpenFoodFactsApi"

        fun create(): OpenFoodFactsApi {
            val client = OkHttpClient.Builder()
                .addInterceptor(HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BASIC
                })
                .addInterceptor { chain ->
                    val request = chain.request().newBuilder()
                        .header("User-Agent", "GlucoMate AU/1.0 (Android; contact: glucomate@example.com)")
                        .build()
                    Log.d(TAG, "Request: ${request.url}")
                    val response = chain.proceed(request)
                    Log.d(TAG, "Response: ${response.code} for ${request.url}")
                    response
                }
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl("https://world.openfoodfacts.org/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(OpenFoodFactsApi::class.java)
        }
    }
}

data class SearchResponse(
    val count: Int = 0,
    val products: List<ProductResponse> = emptyList()
)

data class ProductResponse(
    val product_name: String? = null,
    val brands: String? = null,
    val nutriments: NutrimentsResponse? = null,
    val serving_size: String? = null,
    val serving_quantity: Double? = null,
    val image_small_url: String? = null,
    val code: String? = null,
    val countries_tags: List<String>? = null
)

data class NutrimentsResponse(
    val carbohydrates_100g: Double? = null,
    val fiber_100g: Double? = null,
    val proteins_100g: Double? = null,
    val fat_100g: Double? = null
)

fun ProductResponse.toFoodResult(): FoodResult? {
    val name = product_name?.trim() ?: return null
    if (name.isBlank() || name.length < 2) return null
    // Reject "products" whose name is just a barcode / number (OFF has many of these,
    // e.g. "6111035000027"). A real food name has letters.
    if (!name.any { it.isLetter() }) return null
    val carbs = nutriments?.carbohydrates_100g ?: return null
    // SAFETY: Open Food Facts is crowd-sourced and frequently contains bad nutriment data.
    // Carbohydrates per 100g cannot physically exceed 100g. Reject impossible/garbage values
    // outright rather than let them flow into the dose calculation. (Negative also invalid.)
    if (carbs < 0.0 || carbs > 100.0) return null
    // serving_quantity is usually grams but can be missing, zero, or absurd. Only trust it
    // within a sane range; otherwise fall back to a per-100g basis instead of a wrong serve.
    val serving = serving_quantity?.takeIf { it in 1.0..2000.0 } ?: 100.0
    val isAU = countries_tags?.any { it.contains("australia", ignoreCase = true) } == true
    return FoodResult(
        name = name,
        brand = brands?.trim()?.takeIf { it.isNotBlank() } ?: "Unknown",
        carbsPer100g = carbs,
        fiberPer100g = (nutriments.fiber_100g ?: 0.0).coerceIn(0.0, 100.0),
        proteinPer100g = (nutriments.proteins_100g ?: 0.0).coerceIn(0.0, 100.0),
        fatPer100g = (nutriments.fat_100g ?: 0.0).coerceIn(0.0, 100.0),
        servingSize = serving_size ?: "",
        servingGrams = serving,
        imageUrl = image_small_url ?: "",
        barcode = code ?: "",
        source = if (isAU) "Open Food Facts (AU)" else "Open Food Facts"
    )
}

/**
 * Filter + rank API results by how well they actually match the typed query.
 *
 * Open Food Facts' text search is loose and, without popularity sorting, returns many
 * products that merely share a token. We keep only products whose name or brand contains
 * ALL query words, then rank: exact name > name starts-with > name contains > brand match,
 * with an AU tiebreaker. This is what makes "Vegemite" return Vegemite instead of Coke.
 */
fun List<FoodResult>.rankForQuery(query: String): List<FoodResult> {
    val terms = query.lowercase().split(" ").filter { it.isNotBlank() }
    if (terms.isEmpty()) return this
    fun haystack(f: FoodResult) = (f.name + " " + f.brand).lowercase()
    // Keep only results that match every term somewhere in name+brand.
    val matched = filter { f -> val h = haystack(f); terms.all { h.contains(it) } }
    fun score(f: FoodResult): Int {
        val n = f.name.lowercase()
        val joined = terms.joinToString(" ")
        return when {
            n == joined -> 0
            n.startsWith(joined) -> 1
            terms.all { n.contains(it) } -> 2          // all terms in the NAME
            else -> 3                                   // matched only via brand
        }
    }
    return matched.sortedWith(
        compareBy<FoodResult> { score(it) }
            .thenByDescending { it.source.contains("AU") }
            .thenBy { it.name.length }                  // shorter, more specific names first
    )
}

