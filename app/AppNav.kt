package com.example.a208142_linbohan_project1

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.compose.ui.*
import androidx.compose.foundation.layout.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavHostController
import androidx.lifecycle.viewmodel.compose.viewModel

// 1. 数据类：存学习记录
data class Study(
    val subject: String,
    val time: String
)

// 2. ViewModel：存数据，跨页面用
class SimpleVM : ViewModel() {
    val list = mutableStateListOf<Study>()

    fun add(subject: String, time: String) {
        list.add(Study(subject, time))
    }
}

// 3. 导航总控
@Composable
fun AppNavHost(nav: NavHostController, vm: SimpleVM = viewModel()) {
    NavHost(nav, startDestination = "home") {
        composable("home") { Home(nav) }
        composable("add") { Add(nav, vm) }
        composable("list") { List(nav, vm) }
        composable("detail") { Detail(nav) }
        composable("summary") { Summary(nav, vm) }
    }
}

// 页面1：主页
@Composable
fun Home(nav: NavHostController) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("SDG 4 Study Tracker", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(20.dp))
        Button(onClick = { nav.navigate("add") }) { Text("Add Study") }
        Spacer(Modifier.height(10.dp))
        Button(onClick = { nav.navigate("list") }) { Text("My List") }
        Spacer(Modifier.height(10.dp))
        Button(onClick = { nav.navigate("summary") }) { Text("Summary") }
    }
}

// 页面2：添加学习记录
@Composable
fun Add(nav: NavHostController, vm: SimpleVM) {
    var subject by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text("Add New Study", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(20.dp))
        TextField(
            value = subject,
            onValueChange = { subject = it },
            label = { Text("Subject (e.g. Math)") }
        )
        Spacer(Modifier.height(10.dp))
        TextField(
            value = time,
            onValueChange = { time = it },
            label = { Text("Time (e.g. 1 hour)") }
        )
        Spacer(Modifier.height(20.dp))
        Button(onClick = {
            if (subject.isNotBlank() && time.isNotBlank()) {
                vm.add(subject, time)
                nav.navigate("list")
            }
        }) { Text("Save & Go to List") }
    }
}

// 页面3：学习记录列表
@Composable
fun List(nav: NavHostController, vm: SimpleVM) {
    LazyColumn(Modifier.fillMaxSize()) {
        items(vm.list) { study ->
            ListItem(
                headlineText = { Text(study.subject) },
                supportingText = { Text("Time: ${study.time}") }
            )
        }
    }
}

// 页面4：详情页（空的占位，满足5个页面要求）
@Composable
fun Detail(nav: NavHostController) {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Study Detail Page", style = MaterialTheme.typography.headlineSmall)
    }
}

// 页面5：统计页
@Composable
fun Summary(nav: NavHostController, vm: SimpleVM) {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Total Study Sessions", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(20.dp))
        Text("You have logged ${vm.list.size} study sessions!")
    }
}