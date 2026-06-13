package com.example.a208142_linbohan_project1

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import androidx.room.Room
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import android.app.Application
import android.location.Geocoder
import android.os.Build
import java.util.Locale
import kotlinx.coroutines.launch

// ======================
// 数据类
// ======================
// 注意：学习记录的数据类 Study 已移到 Study.kt（现在是 Room 实体 @Entity）

// ======================
// ViewModel —— 本地 Room（个人记录） + 云端 Firestore（共享地点）
// ======================
// 用 AndroidViewModel 是为了拿到 Application 上下文来建 Room 数据库
class SimpleVM(app: Application) : AndroidViewModel(app) {
    // 本地数据库（Room）：存个人学习记录，离线可用
    private val database = Room.databaseBuilder(app, AppDatabase::class.java, "study.db").build()
    private val studyDao = database.studyDao()

    // 云端数据库（Firestore）：存共享的学习地点
    private val firestore = FirebaseFirestore.getInstance()
    private var locationReg: ListenerRegistration? = null

    // UI 观察这两个列表
    val list = mutableStateListOf<Study>()            // 来自 Room
    val locationList = mutableStateListOf<String>()   // 来自 Firestore

    init {
        // 监听 Room：studies 表一变，自动刷新 list
        viewModelScope.launch {
            studyDao.getAll().collect { studies ->
                list.clear()
                list.addAll(studies)
            }
        }
        // 监听 Firestore：共享地点
        listenLocations()
    }

    // ---- 学习记录（Room 本地持久化）----

    fun add(subject: String, time: String) {
        viewModelScope.launch {
            studyDao.insert(
                Study(subject = subject, time = time, createdAt = System.currentTimeMillis())
            )
        }
    }

    fun delete(study: Study) {
        viewModelScope.launch {
            studyDao.delete(study)
        }
    }

    // ---- 学习地点（Firestore 云端共享）----

    private fun listenLocations() {
        locationReg = firestore.collection("locations")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot == null) return@addSnapshotListener
                locationList.clear()
                for (doc in snapshot.documents) {
                    val addr = doc.getString("address") ?: continue
                    locationList.add("📍 $addr")
                }
            }
    }

    fun addLocation(location: String) {
        val data = hashMapOf(
            "address" to location,
            "createdAt" to System.currentTimeMillis()
        )
        firestore.collection("locations").add(data)
    }

    override fun onCleared() {
        super.onCleared()
        locationReg?.remove()   // 注销 Firestore 监听，防止内存泄漏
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
        composable("home") { Home(nav) }
        composable("add") { Add(nav, vm) }
        composable("list") { ListScreen(nav, vm) }
        composable(
            "detail/{subject}/{time}",
            arguments = listOf(
                navArgument("subject") { type = NavType.StringType },
                navArgument("time") { type = NavType.StringType }
            )
        ) {
            val subject = it.arguments?.getString("subject") ?: ""
            val time = it.arguments?.getString("time") ?: ""
            Detail(nav, subject, time)
        }
        composable("summary") { Summary(nav, vm) }
        composable("gps") { GPSLocationScreen(nav) }
        composable("studylocation") { StudyLocationScreen(nav, vm) }  // ✅ 传入vm
        composable("vocabulary") { VocabularyScreen(nav) }            // ✅ 公共API：词典查询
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
        Text(text = "Manage your study tasks", color = Color.DarkGray)
        Spacer(Modifier.height(30.dp))

        Button(onClick = { nav.navigate("add") }, modifier = Modifier.fillMaxWidth()) {
            Text("Add Study")
        }
        Spacer(Modifier.height(12.dp))
        Button(onClick = { nav.navigate("list") }, modifier = Modifier.fillMaxWidth()) {
            Text("Study List")
        }
        Spacer(Modifier.height(12.dp))
        Button(onClick = { nav.navigate("summary") }, modifier = Modifier.fillMaxWidth()) {
            Text("Summary")
        }

        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { nav.navigate("gps") },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2))
        ) {
            Text("📍 GPS Location")
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { nav.navigate("studylocation") },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7B1FA2))
        ) {
            Text("🏫 Study Location")
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { nav.navigate("vocabulary") },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00796B))
        ) {
            Text("📖 Vocabulary")
        }
    }
}

// ======================
// Add 页面
// ======================

@Composable
fun Add(nav: NavHostController, vm: SimpleVM) {
    var subject by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Add Study", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = subject,
            onValueChange = { subject = it },
            label = { Text("Subject") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = time,
            onValueChange = { time = it },
            label = { Text("Study Time") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                if (subject.isNotBlank() && time.isNotBlank()) {
                    vm.add(subject, time)
                    nav.navigate("list")
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save")
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = { nav.popBackStack() }, modifier = Modifier.fillMaxWidth()) {
            Text("Back")
        }
    }
}

// ======================
// List 页面
// ======================

@Composable
fun ListScreen(nav: NavHostController, vm: SimpleVM) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "Study List", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(vm.list) { study ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { nav.navigate("detail/${study.subject}/${study.time}") }
                        ) {
                            Text(text = study.subject, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Spacer(Modifier.height(6.dp))
                            Text(text = "Time: ${study.time}")
                        }
                        TextButton(onClick = { vm.delete(study) }) {
                            Text("🗑 Delete", color = Color(0xFFD32F2F))
                        }
                    }
                }
            }
        }

        Button(onClick = { nav.popBackStack() }, modifier = Modifier.fillMaxWidth()) {
            Text("Back")
        }
    }
}

// ======================
// Detail 页面
// ======================

@Composable
fun Detail(nav: NavHostController, subject: String, time: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(shape = RoundedCornerShape(20.dp)) {
            Column(modifier = Modifier.padding(30.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "Study Detail", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(20.dp))
                Text(text = "Subject: $subject")
                Spacer(Modifier.height(10.dp))
                Text(text = "Time: $time")
            }
        }
        Spacer(Modifier.height(20.dp))
        Button(onClick = { nav.popBackStack() }, modifier = Modifier.fillMaxWidth()) {
            Text("Back")
        }
    }
}

// ======================
// Summary 页面
// ======================

@Composable
fun Summary(nav: NavHostController, vm: SimpleVM) {
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(shape = RoundedCornerShape(20.dp)) {
            Column(modifier = Modifier.padding(40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "Summary", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(20.dp))
                Text(text = "Total Tasks")
                Spacer(Modifier.height(10.dp))
                Text(text = "${vm.list.size}", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
            }
        }
        Spacer(Modifier.height(20.dp))
        Button(onClick = { nav.popBackStack() }, modifier = Modifier.fillMaxWidth()) {
            Text("Back")
        }
    }
}

// ==================================================
// GPS 定位页面
// ==================================================

@Composable
fun GPSLocationScreen(nav: NavHostController) {
    val context = LocalContext.current
    var latitude by remember { mutableStateOf("3.1390") }
    var longitude by remember { mutableStateOf("101.6869") }
    var address by remember { mutableStateOf("Kuala Lumpur, Malaysia") }
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "📍 GPS Location", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1976D2))
        Spacer(Modifier.height(30.dp))

        if (isLoading) {
            CircularProgressIndicator()
            Spacer(Modifier.height(20.dp))
            Text("Getting your location...")
        } else {
            Card(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
            ) {
                Column(modifier = Modifier.padding(25.dp)) {
                    LocationRow("🌐 Latitude", latitude)
                    Spacer(Modifier.height(15.dp))
                    LocationRow("🌐 Longitude", longitude)
                    Spacer(Modifier.height(15.dp))
                    LocationRow("🏠 Address", address)
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                isLoading = true
                if (context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
                    getCurrentLocation(fusedLocationClient, context) { lat, lon, addr ->
                        latitude = lat
                        longitude = lon
                        address = addr
                        isLoading = false
                    }
                } else {
                    Toast.makeText(context, "Please enable Location permission in Settings", Toast.LENGTH_LONG).show()
                    isLoading = false
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("📍 Get Current Location")
        }

        Spacer(Modifier.height(12.dp))
        Button(onClick = { nav.popBackStack() }, modifier = Modifier.fillMaxWidth()) {
            Text("Back")
        }
    }
}

@Composable
fun LocationRow(label: String, value: String) {
    Column {
        Text(text = label, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(Modifier.height(4.dp))
        Text(text = value, fontSize = 14.sp, color = Color.DarkGray)
    }
}

fun getCurrentLocation(
    fusedLocationClient: FusedLocationProviderClient,
    context: android.content.Context,
    onResult: (String, String, String) -> Unit
) {
    try {
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                val lat = "%.6f".format(location.latitude)
                val lon = "%.6f".format(location.longitude)

                val geocoder = Geocoder(context, Locale.getDefault())
                var addressText = "Address found"

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    geocoder.getFromLocation(location.latitude, location.longitude, 1) { addresses ->
                        if (addresses.isNotEmpty()) {
                            val addr = addresses[0]
                            addressText = "${addr.locality ?: ""}, ${addr.countryName ?: ""}"
                        }
                        onResult(lat, lon, addressText)
                    }
                } else {
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                    if (!addresses.isNullOrEmpty()) {
                        val addr = addresses[0]
                        addressText = "${addr.locality ?: ""}, ${addr.countryName ?: ""}"
                    }
                    onResult(lat, lon, addressText)
                }
            } else {
                onResult("3.1390", "101.6869", "Kuala Lumpur (Demo)")
            }
        }.addOnFailureListener {
            onResult("3.1390", "101.6869", "Kuala Lumpur (Demo)")
        }
    } catch (e: Exception) {
        onResult("3.1390", "101.6869", "Kuala Lumpur (Demo)")
    }
}

// ==================================================
// 🌟 修复: 学习地点记录页面 (数据永久保存)
// ==================================================

@Composable
fun StudyLocationScreen(nav: NavHostController, vm: SimpleVM) {  // ✅ 使用vm
    val context = LocalContext.current
    var currentLocation by remember { mutableStateOf("Kuala Lumpur, Malaysia") }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp)
    ) {
        Text(text = "🏫 Study Locations", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7B1FA2))
        Spacer(Modifier.height(20.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E5F5))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Current Study Spot:", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(currentLocation, color = Color.DarkGray)
                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
                            getCurrentLocation(fusedLocationClient, context) { _, _, addr ->
                                currentLocation = addr
                                vm.addLocation(addr)  // ✅ 保存到ViewModel
                            }
                        } else {
                            vm.addLocation(currentLocation)  // ✅ 保存到ViewModel
                            Toast.makeText(context, "Location recorded!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("📌 Record Study Location")
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("Location History (${vm.locationList.size}):", fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(vm.locationList) { location ->  // ✅ 从ViewModel读取
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(modifier = Modifier.padding(16.dp), text = location)
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Button(onClick = { nav.popBackStack() }, modifier = Modifier.fillMaxWidth()) {
            Text("Back")
        }
    }
}

// ==================================================
// 📖 Vocabulary 页面 —— 公共 API（免费词典）实时查询
// ==================================================

@Composable
fun VocabularyScreen(nav: NavHostController, vm: DictionaryViewModel = viewModel()) {
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp)
    ) {
        Text("📖 Vocabulary Lookup", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00796B))
        Spacer(Modifier.height(6.dp))
        Text("Live data from dictionaryapi.dev", color = Color.DarkGray, fontSize = 12.sp)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = vm.word,
            onValueChange = { vm.word = it },
            label = { Text("Enter an English word") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { vm.search() },
            enabled = !vm.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("🔍 Look Up")
        }

        Spacer(Modifier.height(16.dp))

        // 三种状态：加载中 / 错误 / 结果
        if (vm.isLoading) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text("Loading...")
            }
        }
        vm.error?.let { msg ->
            Text(msg, color = Color(0xFFD32F2F))
        }

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(vm.result) { entry ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2F1))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(entry.word ?: "", fontWeight = FontWeight.Bold, fontSize = 22.sp)
                        if (!entry.phonetic.isNullOrBlank()) {
                            Text(entry.phonetic, color = Color.DarkGray)
                        }
                        Spacer(Modifier.height(8.dp))
                        entry.meanings?.forEach { meaning ->
                            Text(
                                meaning.partOfSpeech ?: "",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00796B)
                            )
                            meaning.definitions?.forEach { def ->
                                Text("• ${def.definition ?: ""}")
                                if (!def.example.isNullOrBlank()) {
                                    Text("   e.g. ${def.example}", color = Color.Gray, fontSize = 13.sp)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
            }
        }

        Button(onClick = { nav.popBackStack() }, modifier = Modifier.fillMaxWidth()) {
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
                Surface(modifier = Modifier.fillMaxSize()) {
                    val nav = rememberNavController()
                    AppNavHost(nav)
                }
            }
        }
    }
}