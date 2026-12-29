package com.example.seniorenbeheerder.ui

import android.app.Application
import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.modules.TileDownloader
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.MapTileIndex
import org.osmdroid.views.MapView
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.net.InetAddress
import java.net.ServerSocket
import kotlin.concurrent.thread

/** The name the map server sees, read from a real request to a server inside this test. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class MapTilesTest {
    private val app: Application = RuntimeEnvironment.getApplication()

    private fun userAgentSent(source: (String) -> OnlineTileSourceBase): String? {
        Configuration.getInstance().load(app, app.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
        Configuration.getInstance().userAgentValue = MAP_USER_AGENT
        ServerSocket(0, 1, InetAddress.getByName("127.0.0.1")).use { server ->
            server.soTimeout = 10_000
            var agent: String? = null
            val answer = thread {
                server.accept().use { socket ->
                    val lines = socket.getInputStream().bufferedReader().lineSequence().takeWhile { it.isNotEmpty() }.toList()
                    agent = lines.firstOrNull { it.startsWith("User-Agent:", ignoreCase = true) }?.substringAfter(":")?.trim()
                    socket.getOutputStream().write("HTTP/1.1 404 Not Found\r\nContent-Length: 0\r\nConnection: close\r\n\r\n".toByteArray())
                }
            }
            TileDownloader().downloadTile(MapTileIndex.getTileIndex(3, 4, 2), null, source("http://127.0.0.1:${server.localPort}/"))
            answer.join(10_000)
            return agent
        }
    }

    @Test fun makingAMapKeepsOurName() {
        Configuration.getInstance().load(app, app.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
        Configuration.getInstance().userAgentValue = MAP_USER_AGENT
        MapView(app).setTileSource(OSM_TILES)
        assertEquals(MAP_USER_AGENT, Configuration.getInstance().userAgentValue)
    }

    @Test fun mapServerSeesOurName() = assertEquals(MAP_USER_AGENT, userAgentSent(::osmTiles))

    /** Why osmdroid's own source can't be used; when this fails, a newer osmdroid may have changed it. */
    @Test fun osmdroidsOwnSourceSendsAnotherName() {
        val rules = TileSourceFactory.MAPNIK.tileSourcePolicy
        assertNotEquals(MAP_USER_AGENT, userAgentSent { XYTileSource("Test", 0, 19, 256, ".png", arrayOf(it), "", rules) })
    }
}
