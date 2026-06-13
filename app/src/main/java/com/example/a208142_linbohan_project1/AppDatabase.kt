package com.example.a208142_linbohan_project1

import androidx.room.Database
import androidx.room.RoomDatabase

// Room 数据库：目前只有一张 studies 表
@Database(entities = [Study::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun studyDao(): StudyDao
}
