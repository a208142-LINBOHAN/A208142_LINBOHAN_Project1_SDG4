package com.example.a208142_linbohan_project1

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

// 负责调用网络 API 的 ViewModel，持有「加载中 / 成功 / 失败」三种界面状态
class DictionaryViewModel : ViewModel() {
    var word by mutableStateOf("")                            // 输入框文字
    var result by mutableStateOf<List<DictEntry>>(emptyList())// 查询结果
    var isLoading by mutableStateOf(false)                    // 是否加载中
    var error by mutableStateOf<String?>(null)               // 错误信息

    fun search() {
        val q = word.trim()
        if (q.isBlank()) return
        // 在 viewModelScope 协程里发请求，不阻塞 UI
        viewModelScope.launch {
            isLoading = true
            error = null
            try {
                result = RetrofitClient.api.define(q)
            } catch (e: Exception) {
                // 单词查不到时 API 返回 404，会抛异常，这里兜底
                result = emptyList()
                error = "No definition found for \"$q\" (or network error)."
            } finally {
                isLoading = false
            }
        }
    }
}
