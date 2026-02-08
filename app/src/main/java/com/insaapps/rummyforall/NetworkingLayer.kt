package com.insaapps.rummyforall

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Networking Layer - Interfaces and Mock Implementations
 * This layer abstracts the Wi-Fi and Bluetooth logic.
 */

interface GameLobbyService {
    suspend fun startDiscovery(): Flow<List<Lobby>>
    suspend fun hostLobby(name: String): Boolean
    suspend fun joinLobby(lobbyId: String): Boolean
}

class WifiLobbyService : GameLobbyService {
    // Wi-Fi Direct or NSD (Network Service Discovery) would be implemented here
    override suspend fun startDiscovery(): Flow<List<Lobby>> = flow {
        // Mocking Wi-Fi discovery delay
        delay(1000)
        emit(listOf(
            Lobby(id = "wifi_1", name = "Local Wi-Fi Room 1", hostName = "Host1", playerCount = 1, connectionType = ConnectionType.WIFI),
            Lobby(id = "wifi_2", name = "Rummy Masters (Wi-Fi)", hostName = "Host2", playerCount = 2, connectionType = ConnectionType.WIFI)
        ))
    }

    override suspend fun hostLobby(name: String): Boolean {
        // Logic to start Wi-Fi Direct Group Owner
        return true
    }

    override suspend fun joinLobby(lobbyId: String): Boolean {
        // Logic to connect to Wi-Fi Direct Group
        return true
    }
}

class BluetoothLobbyService : GameLobbyService {
    // Bluetooth Classic or BLE would be implemented here
    override suspend fun startDiscovery(): Flow<List<Lobby>> = flow {
        // Mocking Bluetooth scanning delay
        delay(1500)
        emit(listOf(
            Lobby(id = "bt_1", name = "BT-Gaming-Lounge", hostName = "Host3", playerCount = 1, connectionType = ConnectionType.BLUETOOTH),
            Lobby(id = "bt_2", name = "Pixel 7 Pro Lobby", hostName = "Host4", playerCount = 3, connectionType = ConnectionType.BLUETOOTH)
        ))
    }

    override suspend fun hostLobby(name: String): Boolean {
        // Logic to make device discoverable and start BluetoothServerSocket
        return true
    }

    override suspend fun joinLobby(lobbyId: String): Boolean {
        // Logic to connect to BluetoothDevice socket
        return true
    }
}

class LobbyServiceFactory {
    fun getService(type: ConnectionType): GameLobbyService {
        return when (type) {
            ConnectionType.WIFI -> WifiLobbyService()
            ConnectionType.BLUETOOTH -> BluetoothLobbyService()
            ConnectionType.NONE -> throw IllegalArgumentException("Invalid connection type")
        }
    }
}
