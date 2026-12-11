package com.droid.freetunnel.provider

import java.io.IOException

/** A source of VPN servers. */
interface ServerProvider {
    /**
     * Returns the servers currently on offer; an empty list means there are none.
     * Safe to call from the main thread.
     *
     * @throws IOException when the list could not be fetched or understood.
     */
    suspend fun fetchServers(): List<Server>
}
