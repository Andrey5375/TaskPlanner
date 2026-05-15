package com.taskplanner.data.repository

import com.taskplanner.data.database.DatabaseFactory.dbQuery
import com.taskplanner.data.database.TaskTable
import com.taskplanner.domain.model.Task
import com.taskplanner.domain.repository.TaskRepository
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import java.time.LocalDateTime

class TaskRepositoryImpl : TaskRepository {

    private fun rowToTask(row: ResultRow) = Task(
        id = row[TaskTable.id],
        userId = row[TaskTable.userId],
        title = row[TaskTable.title],
        description = row[TaskTable.description],
        isCompleted = row[TaskTable.isCompleted],
        createdAt = row[TaskTable.createdAt],
        dueDate = row[TaskTable.dueDate]
    )

    override suspend fun getTasksByUserId(userId: String): List<Task> = dbQuery {
        TaskTable.selectAll().where { TaskTable.userId eq userId }.map(::rowToTask)
    }

    override suspend fun createTask(task: Task): Task = dbQuery {
        val now = LocalDateTime.now().toString()
        val newId = TaskTable.insert {
            it[userId] = task.userId
            it[title] = task.title
            it[description] = task.description
            it[isCompleted] = task.isCompleted
            it[createdAt] = now
            it[dueDate] = task.dueDate
        }[TaskTable.id]
        task.copy(id = newId, createdAt = now)
    }

    override suspend fun updateTask(id: Int, userId: String, task: Task): Task? = dbQuery {
        TaskTable.update({ (TaskTable.id eq id) and (TaskTable.userId eq userId) }) {
            it[TaskTable.title] = task.title
            it[TaskTable.description] = task.description
            it[TaskTable.isCompleted] = task.isCompleted
            it[TaskTable.dueDate] = task.dueDate
        }
        TaskTable.selectAll().where { (TaskTable.id eq id) and (TaskTable.userId eq userId) }
            .map(::rowToTask)
            .singleOrNull()
    }

    override suspend fun deleteTask(id: Int, userId: String): Boolean = dbQuery {
        TaskTable.deleteWhere {
            (TaskTable.id eq id) and (TaskTable.userId eq userId)
        } > 0
    }
}
