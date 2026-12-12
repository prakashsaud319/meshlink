package org.meshlink.app

internal interface Transport {
    interface Events {
        fun found(endpoint: String, alias: String)
        fun lost(endpoint: String)
        fun approval(endpoint: String, alias: String, code: String)
        fun connected(endpoint: String)
        fun disconnected(endpoint: String)
        fun bytes(endpoint: String, bytes: ByteArray)
        fun transferred()
        fun problem()
        fun started()
    }
    fun interface Factory { fun create(events: Events): Transport }
    fun start(alias: String)
    fun stop()
    fun request(endpoint: String, alias: String)
    fun approve(endpoint: String, accept: Boolean)
    fun send(endpoint: String, bytes: ByteArray, failed: () -> Unit)
    fun disconnect(endpoint: String)
}
