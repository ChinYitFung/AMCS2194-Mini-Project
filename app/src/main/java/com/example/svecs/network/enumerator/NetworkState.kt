package com.example.svecs.network.enumerator

enum class NetworkState(
    val networkStateMsg: String,
    val solution : String
) {
    OFFLINE("You're offline", "Please connect to a secured Wi-Fi or a cellular network.")/*,
    LOST("We're lost!", "Please connect to the Wi-Fi or the cellular network again.")*/
}