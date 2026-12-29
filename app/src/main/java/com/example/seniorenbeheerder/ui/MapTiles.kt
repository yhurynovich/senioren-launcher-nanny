package com.example.seniorenbeheerder.ui

import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.tileprovider.tilesource.TileSourcePolicy
import org.osmdroid.tileprovider.tilesource.XYTileSource

/** This app's name for OpenStreetMap's servers. They answer "com.example..." package names with an "Access blocked" picture. */
const val MAP_USER_AGENT = "SeniorenLauncherNanny/1.0"

/**
 * OpenStreetMap's standard map. osmdroid's own MAPNIK source always sends the package name, whatever user agent is
 * set, so this one has the same rules without that flag. Its own name keeps it away from the blocked pictures that
 * phones have stored under "Mapnik".
 */
val OSM_TILES: OnlineTileSourceBase = osmTiles("https://tile.openstreetmap.org/")

internal fun osmTiles(server: String): OnlineTileSourceBase = XYTileSource(
    "OpenStreetMap", 0, 19, 256, ".png", arrayOf(server), "© OpenStreetMap contributors",
    TileSourcePolicy(2, TileSourcePolicy.FLAG_NO_BULK or TileSourcePolicy.FLAG_NO_PREVENTIVE or TileSourcePolicy.FLAG_USER_AGENT_MEANINGFUL)
)
