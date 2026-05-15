package com.taskplanner.data.database

import org.jetbrains.exposed.sql.Table

object TaskTable : Table("tasks") {
    val id = integer("id").autoIncrement()
    val userId = varchar("user_id", 128)
    val title = varchar("title", 255)
    val description = text("description").default("")
    val isCompleted = bool("is_completed").default(false)
    val createdAt = varchar("created_at", 50)
    val dueDate = varchar("due_date", 50).nullable()

    override val primaryKey = PrimaryKey(id)
}
