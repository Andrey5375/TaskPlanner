package com.taskplanner.presentation.auth

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.*

@Serializable
data class LoginRequest(val idToken: String)

@Serializable
data class LoginResponse(val token: String, val uid: String)

@Serializable
data class FirebaseVerifyResponse(
    val users: List<FirebaseUserInfo>? = null,
    val error: FirebaseApiError? = null
)

@Serializable
data class FirebaseUserInfo(
    val localId: String,
    val email: String? = null,
    val displayName: String? = null
)

@Serializable
data class FirebaseApiError(val code: Int = 0, val message: String = "")

fun Application.configureAuth(
    jwtSecret: String,
    jwtIssuer: String,
    jwtAudience: String,
    firebaseApiKey: String
) {
    val httpClient = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    routing {
        post("/auth/login") {
            val request = call.receive<LoginRequest>()

            val response: FirebaseVerifyResponse = httpClient.post(
                "https://identitytoolkit.googleapis.com/v1/accounts:lookup?key=$firebaseApiKey"
            ) {
                contentType(ContentType.Application.Json)
                setBody(mapOf("idToken" to request.idToken))
            }.body()

            val firebaseUser = response.users?.firstOrNull()
                ?: return@post call.respond(HttpStatusCode.Unauthorized, "Invalid Firebase token")

            val token = JWT.create()
                .withAudience(jwtAudience)
                .withIssuer(jwtIssuer)
                .withClaim("uid", firebaseUser.localId)
                .withExpiresAt(Date(System.currentTimeMillis() + 24 * 60 * 60 * 1000L))
                .sign(Algorithm.HMAC256(jwtSecret))

            call.respond(LoginResponse(token = token, uid = firebaseUser.localId))
        }
    }
}
