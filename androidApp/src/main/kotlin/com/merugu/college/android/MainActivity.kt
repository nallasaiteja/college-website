package com.merugu.college.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.merugu.college.shared.model.*
import com.merugu.college.shared.network.CollegeApiClient
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                JuniorCollegeMobileApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JuniorCollegeMobileApp() {
    val scope = rememberCoroutineScope()
    val api = remember { CollegeApiClient("http://10.0.2.2:8080") }
    var serverUrl by remember { mutableStateOf("http://10.0.2.2:8080") }
    var session by remember { mutableStateOf<AuthResponseDto?>(null) }
    var username by remember { mutableStateOf("principal") }
    var password by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var overview by remember { mutableStateOf<CollegeOverviewDto?>(null) }
    var students by remember { mutableStateOf<List<StudentDto>>(emptyList()) }
    var leads by remember { mutableStateOf<List<LeadDto>>(emptyList()) }
    var aiPrompt by remember { mutableStateOf("") }
    var aiAnswer by remember { mutableStateOf("") }

    if (session == null) {
        Scaffold(
            topBar = { TopAppBar(title = { Text("Merugu Junior College ERP") }) }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(20.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Campus Sign In (Android)", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Connect to AWS Cloud or College On-Premises Server", style = MaterialTheme.typography.bodySmall)

                OutlinedTextField(
                    value = serverUrl,
                    onValueChange = { serverUrl = it },
                    label = { Text("Server URL (AWS or Campus LAN)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )

                errorMsg?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Button(
                    onClick = {
                        scope.launch {
                            errorMsg = null
                            api.baseUrl = serverUrl.trim()
                            runCatching { api.login(username.trim(), password, "JCE-HYD") }
                                .onSuccess { auth ->
                                    session = auth
                                    runCatching { api.fetchOverview(auth.accessToken) }.onSuccess { overview = it }
                                    runCatching { api.fetchStudents(auth.accessToken) }.onSuccess { students = it }
                                    runCatching { api.fetchLeads(auth.accessToken) }.onSuccess { leads = it }
                                }
                                .onFailure { errorMsg = it.message ?: "Unable to connect" }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sign In")
                }
            }
        }
    } else {
        val auth = session!!
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("${auth.user.campusCode} • ${auth.user.role}") },
                    actions = {
                        IconButton(onClick = { session = null }) {
                            Icon(Icons.Default.Logout, contentDescription = "Sign out")
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(selected = selectedTab == 0, onClick = { selectedTab = 0 }, icon = { Icon(Icons.Default.Dashboard, null) }, label = { Text("Home") })
                    NavigationBarItem(selected = selectedTab == 1, onClick = { selectedTab = 1 }, icon = { Icon(Icons.Default.School, null) }, label = { Text("Students") })
                    NavigationBarItem(selected = selectedTab == 2, onClick = { selectedTab = 2 }, icon = { Icon(Icons.Default.TrackChanges, null) }, label = { Text("CRM") })
                    NavigationBarItem(selected = selectedTab == 3, onClick = { selectedTab = 3 }, icon = { Icon(Icons.Default.AutoAwesome, null) }, label = { Text("AI") })
                }
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
                when (selectedTab) {
                    0 -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Welcome, ${auth.user.fullName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        overview?.let { ov ->
                            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Students: ${ov.totalStudents} | Teachers: ${ov.totalTeachers}")
                                    Text("CRM Leads: ${ov.crmLeads} (Today Follow-ups: ${ov.todayFollowups})")
                                    Text("Upcoming Exams: ${ov.upcomingExams}")
                                }
                            }
                        }
                    }
                    1 -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(students) { st ->
                            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(12.dp)) {
                                    Text("${st.fullName} (${st.admissionNumber})", fontWeight = FontWeight.SemiBold)
                                    Text("${st.village ?: ""} ${st.district ?: ""} • Coaching: ${st.coachingTrack}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    2 -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(leads) { ld ->
                            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(12.dp)) {
                                    Text("${ld.studentName} (${ld.interestedGroup})", fontWeight = FontWeight.SemiBold)
                                    Text("Stage: ${ld.pipelineStage} • Follow-up: ${ld.nextFollowupDate ?: "TBD"}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    3 -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = aiPrompt,
                            onValueChange = { aiPrompt = it },
                            label = { Text("Ask permission-aware AI Assistant") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(onClick = {
                            scope.launch {
                                runCatching { api.askAi(auth.accessToken, aiPrompt) }
                                    .onSuccess { aiAnswer = it.answer }
                                    .onFailure { aiAnswer = it.message ?: "Query failed" }
                            }
                        }) { Text("Query ERP") }
                        if (aiAnswer.isNotBlank()) {
                            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                Text(aiAnswer, modifier = Modifier.padding(14.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
