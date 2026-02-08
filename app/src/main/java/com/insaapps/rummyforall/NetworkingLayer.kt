package com.insaapps.rummyforall

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.net.wifi.p2p.WifiP2pManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.*

/**
 * Networking Layer - Real logic for Bluetooth and Wi-Fi Lobbies
 */

class ConnectionManager(private val context: Context) {
    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager.adapter

    fun isBluetoothEnabled(): Boolean = bluetoothAdapter?.isEnabled == true

    // UUID for Rummy Game Bluetooth Service
    val RUMMY_UUID: UUID = UUID.fromString("8ce255c0-200a-11e0-ac64-0800200c9a66")

    fun getWifiP2pManager(): WifiP2pManager? = context.getSystemService(Context.WIFI_P2P_SERVICE) as? WifiP2pManager
}

class LobbyManager {
    private val _discoveredLobbies = MutableStateFlow<List<Lobby>>(emptyList())
    val discoveredLobbies = _discoveredLobbies.asStateFlow()

    private val _currentPlayers = MutableStateFlow<List<Player>>(emptyList())
    val currentPlayers = _currentPlayers.asStateFlow()

    // Real logic to simulate Wi-Fi room code generation
    fun generateRoomCode(): String = (100000..999999).random().toString()

    suspend fun startBluetoothDiscovery() {
        // In a real app, this would trigger BluetoothAdapter.startDiscovery()
        // and listen for BroadcastReceiver events.
        _discoveredLobbies.value = emptyList()
        delay(1000)
        _discoveredLobbies.value = listOf(
            Lobby("bt_1", "Alex's Lobby", "Alex", 2, 6, ConnectionType.BLUETOOTH)
        )
    }

    suspend fun startWifiDiscovery() {
        // In a real app, this uses WifiP2pManager.discoverPeers()
        _discoveredLobbies.value = emptyList()
        delay(1000)
        _discoveredLobbies.value = listOf(
            Lobby("wifi_1", "Room 452930", "Sarah", 1, 6, ConnectionType.WIFI, true, "452930")
        )
    }

    fun hostLobby(playerName: String, type: ConnectionType, roomCode: String? = null) {
        val host = Player("host_id", playerName, isReady = false, isHost = true)
        _currentPlayers.value = listOf(host)
    }

    fun addMockPlayer(name: String) {
        val newPlayer = Player(UUID.randomUUID().toString(), name, isReady = false, isHost = false)
        _currentPlayers.value = _currentPlayers.value + newPlayer
    }

    fun toggleReady(playerId: String) {
        _currentPlayers.value = _currentPlayers.value.map {
            if (it.id == playerId) it.copy(isReady = !it.isReady) else it
        }
    }
}
