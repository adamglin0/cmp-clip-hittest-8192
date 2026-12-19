package com.example.clipbug

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private const val RowCount = 200
private val CardRadius: Dp = 24.dp

@Composable
fun App() {
    var useGenericShape by remember { mutableStateOf(false) }
    var lastClick by remember { mutableStateOf("none") }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val genericShape = remember(density) {
        val radius = with(density) { CardRadius.toPx() }
        GenericShape { size, _ ->
            val corner = CornerRadius(radius)
            addRoundRect(
                RoundRect(
                    left = 0f,
                    top = 0f,
                    right = size.width,
                    bottom = size.height,
                    topLeftCornerRadius = corner,
                    topRightCornerRadius = corner,
                    bottomRightCornerRadius = corner,
                    bottomLeftCornerRadius = corner,
                )
            )
        }
    }
    val shape = if (useGenericShape) genericShape else RoundedCornerShape(CardRadius)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF2F2F7)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HeaderButton(
                    text = "RoundedCornerShape",
                    selected = !useGenericShape,
                    onClick = { useGenericShape = false },
                )
                HeaderButton(
                    text = "GenericShape",
                    selected = useGenericShape,
                    onClick = { useGenericShape = true },
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HeaderButton(
                    text = "Scroll to bottom",
                    onClick = { scope.launch { scrollState.scrollTo(scrollState.maxValue) } },
                )
                HeaderButton(
                    text = "Scroll to top",
                    onClick = { scope.launch { scrollState.scrollTo(0) } },
                )
            }
            BasicText(
                text = "Shape: ${if (useGenericShape) "GenericShape (Outline.Generic)" else "RoundedCornerShape (Outline.Rounded)"}",
                style = TextStyle(fontSize = 14.sp, color = Color(0xFF57606A)),
            )
            BasicText(
                text = "Last click: $lastClick",
                style = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1F2328)),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(16.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(Color.White, shape)
                    .border(1.dp, Color(0xFFD0D7DE), shape)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                repeat(RowCount) { index ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { lastClick = "row-$index" }
                            .padding(horizontal = 12.dp, vertical = 16.dp),
                    ) {
                        BasicText(
                            text = "Item $index",
                            style = TextStyle(fontSize = 15.sp, color = Color(0xFF1F2328)),
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E88E5), RoundedCornerShape(12.dp))
                        .clickable { lastClick = "inside-card-bottom-button" }
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(
                        text = "Inside card bottom button",
                        style = TextStyle(fontSize = 16.sp, color = Color.White),
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2E7D32), RoundedCornerShape(12.dp))
                    .clickable { lastClick = "outside-card-button" }
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = "Outside card button",
                    style = TextStyle(fontSize = 16.sp, color = Color.White),
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun HeaderButton(
    text: String,
    onClick: () -> Unit,
    selected: Boolean = false,
) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = Modifier
            .background(if (selected) Color(0xFF1E88E5) else Color(0xFFE8EAED), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        BasicText(
            text = text,
            style = TextStyle(
                fontSize = 13.sp,
                color = if (selected) Color.White else Color(0xFF1F2328),
            ),
        )
    }
}
