package vn.hcmute.baitap10

import androidx.room.*

@Entity(tableName = "todos")
data class TodoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val title: String,
    val note: String? = null,
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
