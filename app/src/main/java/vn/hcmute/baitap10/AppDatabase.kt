package vn.hcmute.baitap10

import android.content.Context
import androidx.room.*

@Database(entities = [UserEntity::class, TodoEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun todoDao(): TodoDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "todolist.db"
                ).build().also { INSTANCE = it }
            }
    }
}
