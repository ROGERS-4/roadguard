package com.roytech.roadguard.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

object BrandAssets {
    /** Provided by RoyTech Devs — used as the loading icon (small, anywhere loading occurs). */
    const val LOADING_ICON_URL =
        "https://cdn.phototourl.com/anon/2026-12-05-b8e8a998-fa84-44b3-a61a-c2b697a97569.png"

    /** Provided by RoyTech Devs — used as the primary app logo on the interface. */
    const val LOGO_URL =
        "https://cdn.phototourl.com/anon/2026-12-05-f84e834b-c57c-4ea4-b364-baebb8cab8a6.jpg"
}

/** Small loading icon — used whenever a screen is loading. */
@Composable
fun RoadGuardLoadingIcon(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    AsyncImage(
        model = BrandAssets.LOADING_ICON_URL,
        contentDescription = "Loading",
        modifier = modifier.size(size)
    )
}

/** Main app logo shown on dashboard & splash. */
@Composable
fun RoadGuardLogo(
    modifier: Modifier = Modifier,
    size: Dp = 120.dp
) {
    AsyncImage(
        model = BrandAssets.LOGO_URL,
        contentDescription = "ROADGUARD logo",
        modifier = modifier.size(size)
    )
}