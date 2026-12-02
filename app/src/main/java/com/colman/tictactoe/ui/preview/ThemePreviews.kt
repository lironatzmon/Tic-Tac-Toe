package com.colman.tictactoe.ui.preview

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview

/**
 * One annotation for the whole preview matrix: light, dark, Hebrew (right to left), font 200%,
 * a small 320 dp phone, landscape and a tablet. Put it on every component's preview.
 */
@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL)
@Preview(name = "Hebrew", showBackground = true, locale = "he")
@Preview(name = "Font 200%", showBackground = true, fontScale = 2f)
@Preview(name = "Small phone", showBackground = true, device = "spec:width=320dp,height=568dp")
@Preview(name = "Landscape", showBackground = true, device = "spec:width=891dp,height=411dp,orientation=landscape")
@Preview(name = "Tablet", showBackground = true, device = Devices.TABLET)
annotation class ThemePreviews
