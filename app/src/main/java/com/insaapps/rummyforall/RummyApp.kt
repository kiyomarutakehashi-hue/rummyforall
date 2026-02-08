package com.insaapps.rummyforall

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay

// --- Data Models & Enums ---

enum class ConnectionType {
    WIFI, BLUETOOTH, NONE
}

data class Player(val name: String, var isReady: Boolean = false, val isHost: Boolean = false)

data class Lobby(val id: String, val name: String, val connectionType: ConnectionType)

// --- ViewModel for State Management ---

class RummyViewModel : ViewModel() {
    var selectedConnectionType by mutableStateOf(ConnectionType.NONE)
    var isHosting by mutableStateOf(false)
    var currentLobbyName by mutableStateOf("")
    
    // Mock player list for UI demonstration
    var players = mutableStateListOf<Player>()
    
    // Mock discovered lobbies
    var discoveredLobbies = mutableStateListOf<Lobby>()

    fun selectConnectionType(type: ConnectionType) {
        selectedConnectionType = type
    }

    fun hostLobby(name: String) {
        isHosting = true
        currentLobbyName = name
        players.clear()
        players.add(Player("You (Host)", isReady = false, isHost = true))
    }

    fun joinLobby(lobby: Lobby) {
        isHosting = false
        currentLobbyName = lobby.name
        players.clear()
        players.add(Player("Host Player", isReady = true, isHost = true))
        players.add(Player("You", isReady = false, isHost = false))
    }

    fun toggleReady(playerName: String) {
        val index = players.indexOfFirst { it.name == playerName }
        if (index != -1) {
            val player = players[index]
            players[index] = player.copy(isReady = !player.isReady)
        }
    }

    fun canStartGame(): Boolean {
        return players.isNotEmpty() && players.all { it.isReady }
    }
    
    fun refreshLobbies() {
        // Mocking discovery
        discoveredLobbies.clear()
        discoveredLobbies.add(Lobby("1", "Alpha Lobby", selectedConnectionType))
        discoveredLobbies.add(Lobby("2", "Beta's Game", selectedConnectionType))
    }
}

// --- Screens ---

@Composable
fun SplashScreen(onAnimationFinished: () -> Unit) {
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
        delay(2500) // Stay visible for a while
        onAnimationFinished()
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
            navController.navigate("main_menu")
        }
        Spacer(modifier = Modifier.height(16.dp))
        LargeButton(text = "Bluetooth Lobby") {
            viewModel.selectConnectionType(ConnectionType.BLUETOOTH)
            navController.navigate("main_menu")
        }
    }
}

@Composable
fun MainMenuScreen(navController: NavHostController, viewModel: RummyViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Mode: ${viewModel.selectedConnectionType}",
            color = Color.Green,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(32.dp))
        
        LargeButton(text = "Host Lobby") {
            viewModel.hostLobby("My Awesome Lobby")
            navController.navigate("lobby")
        }
        Spacer(modifier = Modifier.height(16.dp))
        LargeButton(text = "Join Lobby") {
            viewModel.refreshLobbies()
            navController.navigate("join_list")
        }
    }
}

@Composable
fun JoinListScreen(navController: NavHostController, viewModel: RummyViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(24.dp)
    ) {
        Text(
            text = "Discovered Lobbies (${viewModel.selectedConnectionType})",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(viewModel.discoveredLobbies) { lobby ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clickable {
                            viewModel.joinLobby(lobby)
                            navController.navigate("lobby")
                        },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
                ) {
                    Text(
                        text = lobby.name,
                        modifier = Modifier.padding(16.dp),
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun LobbyScreen(navController: NavHostController, viewModel: RummyViewModel) {
    val isHost = viewModel.players.any { it.name == "You (Host)" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(24.dp)
    ) {
        Text(
            text = viewModel.currentLobbyName,
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Connection: ${viewModel.selectedConnectionType}",
            color = Color.Gray,
            fontSize = 14.sp
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(text = "Players", color = Color.White, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(viewModel.players) { player ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = player.name, color = Color.White)
                    Text(
                        text = if (player.isReady) "READY" else "NOT READY",
                        color = if (player.isReady) Color.Green else Color.Red,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { 
                    val myName = if (isHost) "You (Host)" else "You"
                    viewModel.toggleReady(myName) 
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
            ) {
                Text("Ready")
            }
            
            if (isHost) {
                Button(
                    onClick = { navController.navigate("game_start") },
                    modifier = Modifier.weight(1f),
                    enabled = viewModel.canStartGame(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50),
                        disabledContainerColor = Color.Gray
                    )
                ) {
                    Text("Start Game")
                }
            }
        }
    }
}

@Composable
fun GameStartPlaceholderScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Round Starting...",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Light
        )
    }
}

// --- UI Components ---

@Composable
fun LargeButton(text: String, onClick: () -> Unit) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (isPressed) 0.95f else 1f, label = "buttonScale")

    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .scale(scale),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C2C2C))
    ) {
        Text(text = text, fontSize = 18.sp, fontWeight = FontWeight.Medium)
    }
}

// --- Navigation Graph ---

@Composable
fun RummyAppNavigation() {
    val navController = rememberNavController()
    val viewModel: RummyViewModel = viewModel()

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(onAnimationFinished = {
                navController.navigate("connection_selection") {
                    popUpTo("splash") { inclusive = true }
                }
            })
        }
        composable("connection_selection") {
            ConnectionSelectionScreen(navController, viewModel)
        }
        composable("main_menu") {
            MainMenuScreen(navController, viewModel)
        }
        composable("join_list") {
            JoinListScreen(navController, viewModel)
        }
        composable("lobby") {
            LobbyScreen(navController, viewModel)
        }
        composable("game_start") {
            GameStartPlaceholderScreen()
        }
    }
}
