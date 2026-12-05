package com.example.cholo___bangladesh_ghuri.ui.theme

import android.graphics.Picture
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import com.caverock.androidsvg.SVG

// SVG SCENIC ILLUSTRATION
private const val SCENIC_SVG = """
<svg xmlns="http://www.w3.org/2000/svg"
     width="900" height="580" viewBox="0 0 900 580">
    <defs>
        <linearGradient id="sky" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0%" stop-color="#E7EEDF"/>
            <stop offset="100%" stop-color="#D0DFD0"/>
        </linearGradient>
        <linearGradient id="mountain" x1="0" y1="0" x2="1" y2="1">
            <stop offset="0%" stop-color="#B8CDB5"/>
            <stop offset="100%" stop-color="#809F88"/>
        </linearGradient>
        <linearGradient id="water" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0%" stop-color="#D0E1D6"/>
            <stop offset="100%" stop-color="#AFCDBF"/>
        </linearGradient>
    </defs>

    <rect width="900" height="580" fill="url(#sky)"/>
    <circle cx="700" cy="135" r="70" fill="#F7F2DC" opacity="0.7"/>

    <path d="M0 330 L180 185 L280 265 L430 110 L590 275 L720 175 L900 315 L900 440 L0 440 Z"
          fill="#C8D9C5"/>

    <path d="M100 365 L340 205 L470 320 L625 175 L840 365 L900 410 L900 450 L0 450 Z"
          fill="url(#mountain)"/>

    <path d="M0 390 Q230 340 450 390 Q690 435 900 370 L900 580 L0 580 Z"
          fill="url(#water)"/>

    <path d="M0 425 Q220 390 450 425 Q700 460 900 410"
          stroke="#F5F8EF" stroke-width="4" fill="none" opacity="0.8"/>

    <path d="M0 470 Q200 445 400 475 Q680 505 900 460"
          stroke="#EAF2E8" stroke-width="3" fill="none" opacity="0.8"/>

    <g transform="translate(430 285)">
        <path d="M-45 70 L45 70 L35 55 L-35 55 Z" fill="#466C53"/>
        <path d="M-35 55 L-25 35 L25 35 L35 55 Z" fill="#557E61"/>
        <path d="M-25 35 L0 0 L25 35 Z" fill="#466C53"/>
        <path d="M-15 35 L0 12 L15 35 Z" fill="#78967A"/>
        <path d="M-12 70 L-12 43 L12 43 L12 70 Z" fill="#DCE7D8"/>
        <path d="M-55 72 L55 72" stroke="#466C53" stroke-width="5"/>
    </g>

    <g transform="translate(640 440)">
        <path d="M-65 0 Q0 25 65 0 L45 20 L-45 20 Z" fill="#476D58"/>
        <path d="M0 -45 L0 0 L35 -2 Z" fill="#F7F4E8"/>
        <path d="M0 -45 L-27 -2 L0 0 Z" fill="#FFFFFF"/>
    </g>

    <g fill="#547C5C">
        <path d="M35 460 Q20 405 48 370 Q72 408 58 460 Z"/>
        <path d="M70 470 Q52 410 85 380 Q110 422 94 470 Z"/>
        <path d="M800 455 Q770 380 810 340 Q850 390 830 455 Z"/>
        <path d="M850 475 Q825 410 860 370 Q890 420 875 475 Z"/>
    </g>

    <g stroke="#466C53" stroke-width="8" fill="none">
        <path d="M45 580 L45 455"/>
        <path d="M85 580 L85 465"/>
        <path d="M815 580 L815 450"/>
        <path d="M860 580 L860 465"/>
    </g>
</svg>
"""

@Composable
fun ScenicIllustration(modifier: Modifier = Modifier) {
    val picture: Picture = remember {
        SVG.getFromString(SCENIC_SVG).renderToPicture()
    }

    Canvas(modifier = modifier) {
        drawIntoCanvas { canvas ->
            canvas.nativeCanvas.drawPicture(
                picture,
                android.graphics.Rect(
                    0,
                    0,
                    size.width.toInt(),
                    size.height.toInt()
                )
            )
        }
    }
}