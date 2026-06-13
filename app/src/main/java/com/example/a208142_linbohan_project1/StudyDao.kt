package com.example.a208142_linbohan_project1

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// 数据访问对象（DAO）：定义对 studies 表的增 / 删 / 查
@Dao
interface StudyDao {
    // 用 Flow 实时返回；表里数据一变，监听它的 UI 会自动刷新
    @Query("SELECT * FROM studies ORDER BY createdAt ASC")
    fun getAll(): Flow<List<Study>>

    @Insert
    suspend fun insert(study: Study)

    @Delete
    suspend fun delete(study: Study)   // 按主键 id 匹配删除
}
