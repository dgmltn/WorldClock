package com.dgmltn.worldclock.data

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GeocoderRepositoryImplOpenMeteoTest {

    private fun clientRespondingWith(body: String, status: HttpStatusCode = HttpStatusCode.OK) =
        HttpClient(MockEngine { _ ->
            respond(
                content = body,
                status = status,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                })
            }
        }

    @Test
    fun `parses results into domain cities`() = runTest {
        val body = """
            {"results":[{"id":2950159,"name":"Berlin","country":"Germany","latitude":52.52,
            "longitude":13.405,"timezone":"Europe/Berlin","admin1":"State of Berlin"}]}
        """.trimIndent()
        val repo = GeocoderRepositoryImplOpenMeteo(clientRespondingWith(body))

        val cities = repo.searchCityByName("Berlin")

        val city = cities.single()
        assertEquals("Berlin", city.name)
        assertEquals("Germany", city.country)
        assertEquals("State of Berlin", city.detail)
        assertEquals("Europe/Berlin", city.timeZone.id)
        assertEquals("OpenMeteo-2950159", city.id)
    }

    @Test
    fun `blank query returns empty without a request`() = runTest {
        val repo = GeocoderRepositoryImplOpenMeteo(clientRespondingWith("""{"results":[]}"""))
        assertTrue(repo.searchCityByName("   ").isEmpty())
    }

    @Test
    fun `invalid timezone entries are skipped`() = runTest {
        val body = """
            {"results":[
              {"id":1,"name":"Nowhere","latitude":0.0,"longitude":0.0,"timezone":"Not/AZone!!!"},
              {"id":2,"name":"London","country":"UK","latitude":51.5,"longitude":-0.13,"timezone":"Europe/London"}
            ]}
        """.trimIndent()
        val repo = GeocoderRepositoryImplOpenMeteo(clientRespondingWith(body))

        val cities = repo.searchCityByName("query")

        assertEquals(listOf("London"), cities.map { it.name })
    }

    @Test
    fun `server error returns empty list`() = runTest {
        val repo = GeocoderRepositoryImplOpenMeteo(
            clientRespondingWith("oops", HttpStatusCode.InternalServerError)
        )
        assertTrue(repo.searchCityByName("Berlin").isEmpty())
    }
}
