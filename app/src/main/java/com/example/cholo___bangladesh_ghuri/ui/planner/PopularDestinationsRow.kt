package com.example.cholo___bangladesh_ghuri.ui.planner

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cholo___bangladesh_ghuri.ui.common.CholoNetworkImage
import com.example.cholo___bangladesh_ghuri.ui.theme.CholoColors
import com.example.cholo___bangladesh_ghuri.ui.theme.tr

@Composable
fun PopularDestinationsRow(
    items: List<PopularDestination>,
    selected: String,
    onPick: (PopularDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 22.dp)
    ) {
        items(items, key = { it.id }) { d ->
            val on = selected.equals(d.name, true)
            val shape = RoundedCornerShape(18.dp)
            Column(
                Modifier
                    .width(200.dp)
                    .clip(shape)
                    .background(CholoColors.card)
                    .border(if (on) 2.dp else 1.dp, if (on) CholoColors.accent else CholoColors.soft, shape)
                    .clickable { onPick(d) }
            ) {
                Box(Modifier.fillMaxWidth().height(118.dp)) {
                    CholoNetworkImage(d.imageUrl, null, Modifier.fillMaxSize())
                    Box(
                        Modifier.fillMaxSize().background(
                            Brush.verticalGradient(listOf(Color.Black.copy(0.08f), Color.Black.copy(0.6f)))
                        )
                    )
                    Text(
                        "৳${d.budget}",
                        color = CholoColors.card,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(CholoColors.accent)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Column(Modifier.padding(12.dp)) {
                    Text(tr(d.name, d.nameBn), color = CholoColors.text, fontWeight = FontWeight.Bold)
                    Text(tr(d.subtitle, d.subtitleBn), color = CholoColors.grey, fontSize = 12.sp, maxLines = 2)
                }
            }
        }
    }
}

fun Modifier.bleed(h: Dp) = layout { m, c ->
    val e = h.roundToPx() * 2
    val p = m.measure(c.copy(maxWidth = c.maxWidth + e))
    layout(c.maxWidth, p.height) { p.place(-e / 2, 0) }
}