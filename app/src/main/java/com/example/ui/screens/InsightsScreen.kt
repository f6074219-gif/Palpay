package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Input
import androidx.compose.material.icons.filled.Output
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Transaction
import com.example.ui.WalletViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(
    viewModel: WalletViewModel
) {
    val allTransactions by viewModel.allTransactions.collectAsState()
    val activeCurrency by viewModel.activeCurrency.collectAsState()

    val filteredTransactions = allTransactions.filter { it.currency == activeCurrency }
    val scrollState = rememberScrollState()

    // Calculate total incoming vs outgoing
    val incoming = filteredTransactions.filter { it.amount > 0 }.sumOf { it.amount }
    val outgoing = filteredTransactions.filter { it.amount < 0 }.sumOf { Math.abs(it.amount) }

    // Aggregate by Category
    val categoryTotals = filteredTransactions.groupBy { it.category }.mapValues { entry ->
        entry.value.sumOf { Math.abs(it.amount) }
    }
    val totalVolume = categoryTotals.values.sum()

    val currencySymbol = when (activeCurrency) {
        "USD" -> "$"
        "EUR" -> "€"
        "GBP" -> "£"
        else -> "$"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Financial Insights", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Summary Info Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Incoming Block
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFF2E7D32).copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Input, contentDescription = null, tint = Color(0xFF2E7D32))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Total Income", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "$currencySymbol${String.format("%,.2f", incoming)}",
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = Color(0xFF2E7D32)
                            )
                        }
                    }
                }

                // Outgoing Block
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(MaterialTheme.colorScheme.error.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Output, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Total Spending", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "$currencySymbol${String.format("%,.2f", outgoing)}",
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            // Interactive Line Chart Plot in Canvas
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("insights_chart_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Balance Trend Velocity ($activeCurrency)",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Flow rates calculated from your latest activities.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (filteredTransactions.size < 2) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Plotting requires at least 2 transactions in $activeCurrency.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        // Plot beautiful line chart of latest historical balances
                        val balancePoints = remember(filteredTransactions) {
                            var currentBal = 1000.0 // Base starter reference balance
                            filteredTransactions.reversed().map { tx ->
                                currentBal += tx.amount
                                currentBal
                            }
                        }
                        
                        val maxPoints = balancePoints.maxOrNull() ?: 1.0
                        val minPoints = balancePoints.minOrNull() ?: 0.0
                        val range = (maxPoints - minPoints).let { if (it == 0.0) 1.0 else it }

                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .padding(8.dp)
                        ) {
                            val w = size.width
                            val h = size.height
                            val spacing = w / (balancePoints.size - 1).coerceAtLeast(1)

                            // 1. Draw grid horizontal auxiliary guide lines
                            val gridLines = 4
                            (0 until gridLines).forEach { i ->
                                val yOffset = h * (i / (gridLines - 1).toFloat())
                                drawLine(
                                    color = Color.LightGray.copy(alpha = 0.25f),
                                    start = Offset(0f, yOffset),
                                    end = Offset(w, yOffset),
                                    strokeWidth = 2f
                                )
                            }

                            // 2. Generate smooth Bezier path curve for coordinates
                            val pathPoints = balancePoints.mapIndexed { i, balance ->
                                val x = i * spacing
                                val normY = (balance - minPoints) / range
                                val y = h - (normY * (h * 0.8f)).toFloat() - (h * 0.1f).toFloat() // 10% vertical margins buffer
                                Offset(x, y)
                            }

                            val bezierPath = Path().apply {
                                if (pathPoints.isNotEmpty()) {
                                    moveTo(pathPoints.first().x, pathPoints.first().y)
                                    for (i in 1 until pathPoints.size) {
                                        val prev = pathPoints[i - 1]
                                        val curr = pathPoints[i]
                                        // Cubic curve anchor computations
                                        val controlX1 = prev.x + (curr.x - prev.x) / 2
                                        val controlY1 = prev.y
                                        val controlX2 = prev.x + (curr.x - prev.x) / 2
                                        val controlY2 = curr.y
                                        cubicTo(controlX1, controlY1, controlX2, controlY2, curr.x, curr.y)
                                    }
                                }
                            }

                            // 3. Render glowing connection stroke path with primary theme colors
                            drawPath(
                                path = bezierPath,
                                color = Color(0xFF1E88E5),
                                style = Stroke(width = 6f)
                            )

                            // 4. Highlight coordinate vertices dots
                            pathPoints.forEachIndexed { idx, point ->
                                drawCircle(
                                    color = Color(0xFF0D47A1),
                                    radius = 12f,
                                    center = point
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = 6f,
                                    center = point
                                )
                            }
                        }
                    }
                }
            }

            // Spending by Categories Breakdown lists
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Category Distributions",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    if (categoryTotals.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("No categorical activity logged.", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    } else {
                        categoryTotals.forEach { (category, total) ->
                            val allocationPct = if (totalVolume > 0) (total / totalVolume).toFloat() else 0f
                            val (icon, color) = getCategoryIconAndColor(category, false)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(color.copy(alpha = 0.2f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = category, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(
                                            text = "$currencySymbol${String.format("%.2f", total)} (${String.format("%.0f", allocationPct * 100)}%)",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    // Dynamic linear color track gauge
                                    LinearProgressIndicator(
                                        progress = { allocationPct },
                                        color = color,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(CircleShape)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
