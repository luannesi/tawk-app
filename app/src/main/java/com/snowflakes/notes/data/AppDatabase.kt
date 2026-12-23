package com.snowflakes.notes.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class Converters {
    @TypeConverter
    fun fromScope(scope: ChatScope): String = scope.name

    @TypeConverter
    fun toScope(value: String): ChatScope = ChatScope.valueOf(value)
}

@Database(
    entities = [Meeting::class, Folder::class, NoteTemplate::class, ChatMessage::class],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun meetings(): MeetingDao

    abstract fun folders(): FolderDao

    abstract fun templates(): TemplateDao

    abstract fun chat(): ChatDao

    companion object {
        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "snowflakes.db").build()
    }
}
