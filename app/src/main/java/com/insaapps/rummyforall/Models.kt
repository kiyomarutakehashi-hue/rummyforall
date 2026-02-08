package com.insaapps.rummyforall

import java.io.Serializable

enum class ConnectionType {
    WIFI, BLUETOOTH, NONE
}

data class Player(
    val id: String,
    val name: String,
    var isReady: Boolean = false,
    val isHost: Boolean = false
) : Serializable

data class Lobby(
    val id: String,
    val name: String,
    val hostName: String,
    val playerCount: Int,
    val maxPlayers: Int = 6,
    val connectionType: ConnectionType,
    val requiresPassword: Boolean = false,
    val roomCode: String? = null
) : Serializable
