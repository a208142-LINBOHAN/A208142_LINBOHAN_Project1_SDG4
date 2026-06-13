package com.example.a208142_linbohan_project1

import androidx.room.Entity
import androidx.room.PrimaryKey

// 学习记录 —— Room 本地数据库的实体（个人数据，离线可用）
// 从 MainActivity.kt 移到这里，并加上 Room 注解
@Entity(tableName = "studies")
data class Study(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,  // 主键，自增
    val subject: String = "",
    val time: String = "",
    val createdAt: Long = 0L                            // 排序用时间戳
)
