package com.taskplanner.data.database

import io.ktor.server.config.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseFactory {

    fun init(config: ApplicationConfig) {
        val embedded = config.propertyOrNull("database.embedded")?.getString()?.toBoolean() ?: true

        if (embedded) {
            Database.connect(
                url = "jdbc:h2:mem:taskplanner;DB_CLOSE_DELAY=-1",
                driver = "org.h2.Driver",
                user = "root",
                password = ""
            )
        } else {
            val url = config.property("database.url").getString()
            val user = config.property("database.user").getString()
            val password = config.property("database.password").getString()
            Database.connect(url = url, user = user, password = password)
        }

        transaction {
            SchemaUtils.create(TaskTable)
        }
    }

    suspend fun <T> dbQuery(block: () -> T): T =
        withContext(Dispatchers.IO) {
            transaction { block() }
        }
}
