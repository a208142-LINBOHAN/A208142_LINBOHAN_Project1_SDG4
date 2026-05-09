package com.example.a208142_linbohan_project1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument

// ======================
// 数据类
// ======================

data class Study(
    val subject: String,
    val time: String
)

// ======================
// ViewModel
// 用来共享数据
// ======================

class SimpleVM : ViewModel() {

    val list = mutableStateListOf<Study>()

    fun add(subject: String, time: String) {

        list.add(
            Study(subject, time)
        )
    }
}

// ======================
// Navigation
// ======================

@Composable
fun AppNavHost(
    nav: NavHostController,
    vm: SimpleVM = viewModel()
) {

    NavHost(
        navController = nav,
        startDestination = "home"
    ) {

        composable("home") {
            Home(nav)
        }

        composable("add") {
            Add(nav, vm)
        }

        composable("list") {
            ListScreen(nav, vm)
        }

        composable(
            "detail/{subject}/{time}",

            arguments = listOf(

                navArgument("subject") {
                    type = NavType.StringType
                },

                navArgument("time") {
                    type = NavType.StringType
                }
            )
        ) {

            val subject =
                it.arguments?.getString("subject") ?: ""

            val time =
                it.arguments?.getString("time") ?: ""

            Detail(nav, subject, time)
        }

        composable("summary") {
            Summary(nav, vm)
        }
    }
}

// ======================
// Home 页面
// ======================

@Composable
fun Home(nav: NavHostController) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE8F5E9))
            .padding(20.dp),

        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "StudyBuddy SDG4",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1B5E20)
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = "Manage your study tasks",
            color = Color.DarkGray
        )

        Spacer(Modifier.height(30.dp))

        Button(
            onClick = {
                nav.navigate("add")
            },

            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Add Study")
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                nav.navigate("list")
            },

            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Study List")
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                nav.navigate("summary")
            },

            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Summary")
        }
    }
}

// ======================
// Add 页面
// ======================

@Composable
fun Add(
    nav: NavHostController,
    vm: SimpleVM
) {

    var subject by remember {
        mutableStateOf("")
    }

    var time by remember {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),

        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Add Study",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = subject,

            onValueChange = {
                subject = it
            },

            label = {
                Text("Subject")
            },

            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = time,

            onValueChange = {
                time = it
            },

            label = {
                Text("Study Time")
            },

            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {

                if (
                    subject.isNotBlank() &&
                    time.isNotBlank()
                ) {

                    vm.add(subject, time)

                    nav.navigate("list")
                }
            },

            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Save")
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                nav.popBackStack()
            },

            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Back")
        }
    }
}

// ======================
// List 页面
// ======================

@Composable
fun ListScreen(
    nav: NavHostController,
    vm: SimpleVM
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Study List",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {

            items(vm.list) { study ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)

                        .clickable {

                            nav.navigate(
                                "detail/${study.subject}/${study.time}"
                            )
                        },

                    shape = RoundedCornerShape(16.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {

                        Text(
                            text = study.subject,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )

                        Spacer(Modifier.height(6.dp))

                        Text(
                            text = "Time: ${study.time}"
                        )
                    }
                }
            }
        }

        Button(
            onClick = {
                nav.popBackStack()
            },

            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Back")
        }
    }
}

// ======================
// Detail 页面
// ======================

@Composable
fun Detail(
    nav: NavHostController,
    subject: String,
    time: String
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),

        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Card(
            shape = RoundedCornerShape(20.dp)
        ) {

            Column(
                modifier = Modifier.padding(30.dp),

                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "Study Detail",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(20.dp))

                Text(
                    text = "Subject: $subject"
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "Time: $time"
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                nav.popBackStack()
            },

            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Back")
        }
    }
}

// ======================
// Summary 页面
// ======================

@Composable
fun Summary(
    nav: NavHostController,
    vm: SimpleVM
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),

        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Card(
            shape = RoundedCornerShape(20.dp)
        ) {

            Column(
                modifier = Modifier.padding(40.dp),

                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "Summary",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(20.dp))

                Text(
                    text = "Total Tasks"
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "${vm.list.size}",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                nav.popBackStack()
            },

            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Back")
        }
    }
}

// ======================
// MainActivity
// ======================

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContent {

            MaterialTheme {

                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {

                    val nav = rememberNavController()

                    AppNavHost(nav)
                }
            }
        }
    }
}