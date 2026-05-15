package com.taskplanner

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.taskplanner.data.database.DatabaseFactory
import com.taskplanner.data.repository.TaskRepositoryImpl
import com.taskplanner.presentation.auth.configureAuth
import com.taskplanner.presentation.tasks.configureTaskRoutes
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.plugins.contentnegotiation.*

fun main(args: Array<String>): Unit = io.ktor.server.netty.EngineMain.main(args)

fun Application.module() {
    val jwtSecret = environment.config.property("jwt.secret").getString()
    val jwtIssuer = environment.config.property("jwt.issuer").getString()
    val jwtAudience = environment.config.property("jwt.audience").getString()
    val jwtRealm = environment.config.property("jwt.realm").getString()
    val firebaseApiKey = environment.config.property("firebase.apiKey").getString()

    install(ContentNegotiation) { json() }

    authentication {
        jwt("auth-jwt") {
            realm = jwtRealm
            verifier(
                JWT.require(Algorithm.HMAC256(jwtSecret))
                    .withAudience(jwtAudience)
                    .withIssuer(jwtIssuer)
                    .build()
            )
            validate { credential ->
                if (credential.payload.audience.contains(jwtAudience)) JWTPrincipal(credential.payload) else null
            }
        }
    }

    DatabaseFactory.init(environment.config)

    val taskRepository = TaskRepositoryImpl()

    configureAuth(jwtSecret, jwtIssuer, jwtAudience, firebaseApiKey)
    configureTaskRoutes(taskRepository)
}
