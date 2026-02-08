package com.insaapps.rummyforall

import android.app.Application
import android.content.Context
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// --- ViewModel for State Management ---

class RummyViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("rummy_prefs", Context.MODE_PRIVATE)
    private val lobbyManager = LobbyManager()
    private val connectionManager = ConnectionManager(application)

    var playerName by mutableStateOf(prefs.getString("player_name", "") ?: "")
    var selectedConnectionType by mutableStateOf(ConnectionType.NONE)
    var isHosting by mutableStateOf(false)
    var currentLobbyName by mutableStateOf("")
    
    val players = lobbyManager.currentPlayers
    val discoveredLobbies = lobbyManager.discoveredLobbies

    fun savePlayerName(name: String) {
        playerName = name
        prefs.edit().putString("player_name", name).apply()
    }

    fun selectConnectionType(type: ConnectionType) {
        selectedConnectionType = type
    }

    fun checkBluetoothEnabled(): Boolean = connectionManager.isBluetoothEnabled()

    fun hostLobby(name: String, password: String? = null) {
        isHosting = true
        currentLobbyName = name
        val roomCode = if (selectedConnectionType == ConnectionType.WIFI) lobbyManager.generateRoomCode() else null
        lobbyManager.hostLobby(playerName, selectedConnectionType, roomCode)
    }

    fun startDiscovery() {
        viewModelScope.launch {
            if (selectedConnectionType == ConnectionType.WIFI) {
                lobbyManager.startWifiDiscovery()
            } else {
                lobbyManager.startBluetoothDiscovery()
            }
        }
    }

    fun toggleReady(playerId: String) {
        lobbyManager.toggleReady(playerId)
    }

    fun canStartGame(): Boolean {
        val playerList = players.value
        return playerList.size >= 2 && playerList.all { it.isReady }
    }
}

// --- Screens ---

@Composable
fun SplashScreen(onAnimationFinished: (Boolean) -> Unit, viewModel: RummyViewModel) {
    var startAnimation by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "alpha"
    )
    val scale by animateFloatAsState(
        targetValue = if (startAnimation) 1.1f else 1f,
        animationSpec = tween(durationMillis = 2000, easing = LinearOutSlowInEasing),
        label = "scale"
    )

    LaunchedEffect(key1 = true) {
        startAnimation = true
        delay(2500) 
        onAnimationFinished(viewModel.playerName.isNotEmpty())
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A1A1A)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "RUMMY FOR ALL",
            color = Color.White,
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .alpha(alpha)
                .scale(scale)
        )
    }
}

@Composable
fun NameEntryScreen(navController: NavHostController, viewModel: RummyViewModel) {
    var name by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Enter Your Name", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { if (it.length <= 12) name = it },
            label = { Text("Name (max 12 chars)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            isError = error != null
        )
        if (error != null) {
            Text(error!!, color = Color.Red, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.height(24.dp))
        LargeButton(text = "Continue") {
            if (name.isBlank()) {
                error = "Name cannot be empty"
            } else {
                viewModel.savePlayerName(name)
                navController.navigate("connection_selection") {
                    popUpTo("name_entry") { inclusive = true }
                }
            }
        }
    }
}

@Composable
fun ConnectionSelectionScreen(navController: NavHostController, viewModel: RummyViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Choose how you want to play locally",
            color = Color.Gray,
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))
        
        LargeButton(text = "Wi-Fi Lobby") {
            viewModel.selectConnectionType(ConnectionType.WIFI)
            navController.navigate("host_join")
        }
        Spacer(modifier = Modifier.height(16.dp))
        LargeButton(text = "Bluetooth Lobby") {
            viewModel.selectConnectionType(ConnectionType.BLUETOOTH)
            navController.navigate("host_join")
        }
    }
}

@Composable
fun HostJoinScreen(navController: NavHostController, viewModel: RummyViewModel) {
    var showBluetoothDialog by remember { mutableStateOf(false) }
    var showWifiPasswordDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        LargeButton(text = "Host Lobby") {
            if (viewModel.selectedConnectionType == ConnectionType.BLUETOOTH) {
                if (viewModel.checkBluetoothEnabled()) {
                    viewModel.hostLobby("${viewModel.playerName}'s Lobby")
                    navController.navigate("lobby")
                } else {
                    showBluetoothDialog = true
                }
            } else {
                showWifiPasswordDialog = true
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        LargeButton(text = "Join Lobby") {
            if (viewModel.selectedConnectionType == ConnectionType.BLUETOOTH && !viewModel.checkBluetoothEnabled()) {
                showBluetoothDialog = true
            } else {
                viewModel.startDiscovery()
                navController.navigate("join_list")
            }
        }
    }

    if (showBluetoothDialog) {
        AlertDialog(
            onDismissRequest = { showBluetoothDialog = false },
            title = { Text("Bluetooth Disabled") },
            text = { Text("Please enable Bluetooth to continue.") },
            confirmButton = {
                Button(onClick = { showBluetoothDialog = false }) { Text("OK") }
            }
        )
    }

    if (showWifiPasswordDialog) {
        var password by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showWifiPasswordDialog = false },
            title = { Text("Set Lobby Password") },
            text = {
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password (Optional)") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    showWifiPasswordDialog = false
                    viewModel.hostLobby("${viewModel.playerName}'s Lobby", password.ifBlank { null })
                    navController.navigate("lobby")
                }) { Text("Host") }
            }
        )
    }
}

@Composable
fun JoinListScreen(navController: NavHostController, viewModel: RummyViewModel) {
    val lobbies by viewModel.discoveredLobbies.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(24.dp)
    ) {
        Text("Discovered Lobbies", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(24.dp))
        
        if (lobbies.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No rooms available", color = Color.Gray)
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(lobbies) { lobby ->
                    LobbyItem(lobby = lobby) {
                        navController.navigate("lobby")
                    }
                }
            }
        }
    }
}

@Composable
fun LobbyItem(lobby: Lobby, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
    ) {
        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text(lobby.name, color = Color.White, fontWeight = FontWeight.Bold)
                Text("${lobby.playerCount}/6 Players", color = Color.Gray, fontSize = 12.sp)
            }
            if (lobby.requiresPassword) Icon(Icons.Default.Wifi, "Private", tint = Color(0xFFFFA500))
        }
    }
}

@Composable
fun LobbyScreen(navController: NavHostController, viewModel: RummyViewModel) {
    val players by viewModel.players.collectAsState()
    val isHost = players.any { it.isHost && it.name == viewModel.playerName }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF121212)).padding(24.dp)
    ) {
        Text(viewModel.currentLobbyName, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(32.dp))
        
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(players) { player ->
                PlayerListItem(player = player)
            }
        }
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val myPlayer = players.find { it.name == viewModel.playerName || (it.isHost && viewModel.isHosting) }
            Button(
                onClick = { myPlayer?.let { viewModel.toggleReady(it.id) } },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (myPlayer?.isReady == true) "Unready" else "Ready")
            }
            
            if (isHost) {
                Button(
                    onClick = { navController.navigate("game_start") },
                    modifier = Modifier.weight(1f),
                    enabled = viewModel.canStartGame()
                ) {
                    Text("Start Game")
                }
            }
        }
    }
}

@Composable
fun PlayerListItem(player: Player) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).background(Color(0xFF1E1E1E)).padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(player.name, color = Color.White)
        Text(
            if (player.isReady) "READY" else "NOT READY",
            color = if (player.isReady) Color.Green else Color.Red,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun GameStartPlaceholderScreen() {
    Box(modifier = Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        Text("Round Starting...", color = Color.White, fontSize = 24.sp)
    }
}

@Composable
fun LargeButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(64.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C2C2C))
    ) {
        Text(text = text, fontSize = 18.sp)
    }
}

@Composable
fun RummyAppNavigation() {
    val navController = rememberNavController()
    val viewModel: RummyViewModel = viewModel()

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(onAnimationFinished = { hasName ->
                if (hasName) navController.navigate("connection_selection") { popUpTo("splash") { inclusive = true } }
                else navController.navigate("name_entry") { popUpTo("splash") { inclusive = true } }
            }, viewModel)
        }
        composable("name_entry") { NameEntryScreen(navController, viewModel) }
        composable("connection_selection") { ConnectionSelectionScreen(navController, viewModel) }
        composable("host_join") { HostJoinScreen(navController, viewModel) }
        composable("join_list") { JoinListScreen(navController, viewModel) }
        composable("lobby") { LobbyScreen(navController, viewModel) }
        composable("game_start") { GameStartPlaceholderScreen() }
    }
}
