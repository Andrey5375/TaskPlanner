package com.taskplanner.presentation.tasks

import com.taskplanner.domain.model.Task
import com.taskplanner.domain.repository.TaskRepository
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureTaskRoutes(taskRepository: TaskRepository) {
    routing {
        authenticate("auth-jwt") {
            route("/tasks") {
                get {
                    val uid = call.principal<JWTPrincipal>()!!.payload.getClaim("uid").asString()
                    val tasks = taskRepository.getTasksByUserId(uid)
                    call.respond(tasks)
                }

                post {
                    val uid = call.principal<JWTPrincipal>()!!.payload.getClaim("uid").asString()
                    val task = call.receive<Task>()
                    val created = taskRepository.createTask(task.copy(userId = uid))
                    call.respond(HttpStatusCode.Created, created)
                }

                put("/{id}") {
                    val uid = call.principal<JWTPrincipal>()!!.payload.getClaim("uid").asString()
                    val id = call.parameters["id"]?.toIntOrNull()
                        ?: return@put call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                    val task = call.receive<Task>()
                    val updated = taskRepository.updateTask(id, uid, task)
                    if (updated != null) call.respond(updated)
                    else call.respond(HttpStatusCode.NotFound)
                }

                delete("/{id}") {
                    val uid = call.principal<JWTPrincipal>()!!.payload.getClaim("uid").asString()
                    val id = call.parameters["id"]?.toIntOrNull()
                        ?: return@delete call.respond(HttpStatusCode.BadRequest, "Invalid ID")
                    val deleted = taskRepository.deleteTask(id, uid)
                    if (deleted) call.respond(HttpStatusCode.NoContent)
                    else call.respond(HttpStatusCode.NotFound)
                }
            }
        }
    }
}
