package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.SentimentDissatisfied
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material.icons.filled.SentimentVerySatisfied
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

enum class GameStatus { PLAYING, WON, LOST }

data class MineCell(
    val row: Int,
    val col: Int,
    var isMine: Boolean = false,
    var isRevealed: Boolean = false,
    var isFlagged: Boolean = false,
    var neighboringMines: Int = 0
)

@Composable
fun MinesweeperApp(modifier: Modifier = Modifier) {
    val rows = 9
    val cols = 9
    val totalMines = 10

    var grid by remember { mutableStateOf(generateGrid(rows, cols, totalMines)) }
    var gameStatus by remember { mutableStateOf(GameStatus.PLAYING) }
    var timerSeconds by remember { mutableStateOf(0) }
    var isTimerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isTimerRunning) {
        while (isTimerRunning && gameStatus == GameStatus.PLAYING) {
            delay(1000)
            timerSeconds++
        }
    }

    fun startNewGame() {
        grid = generateGrid(rows, cols, totalMines)
        gameStatus = GameStatus.PLAYING
        timerSeconds = 0
        isTimerRunning = false
    }

    fun revealCell(r: Int, c: Int) {
        if (gameStatus != GameStatus.PLAYING) return
        val current = grid[r][c]
        if (current.isFlagged || current.isRevealed) return

        if (!isTimerRunning) isTimerRunning = true

        val newGrid = grid.map { row -> row.map { it.copy() }.toMutableList() }
        if (newGrid[r][c].isMine) {
            // Hit mine! Game Over
            newGrid.forEach { row ->
                row.forEach { if (it.isMine) it.isRevealed = true }
            }
            grid = newGrid
            gameStatus = GameStatus.LOST
            isTimerRunning = false
            return
        }

        // Flood fill reveal
        fun floodReveal(row: Int, col: Int) {
            if (row !in 0 until rows || col !in 0 until cols) return
            val cell = newGrid[row][col]
            if (cell.isRevealed || cell.isFlagged || cell.isMine) return

            cell.isRevealed = true
            if (cell.neighboringMines == 0) {
                for (dr in -1..1) {
                    for (dc in -1..1) {
                        if (dr != 0 || dc != 0) floodReveal(row + dr, col + dc)
                    }
                }
            }
        }

        floodReveal(r, c)
        grid = newGrid

        // Check victory
        val nonMines = rows * cols - totalMines
        val revealedCount = newGrid.sumOf { row -> row.count { it.isRevealed && !it.isMine } }
        if (revealedCount == nonMines) {
            gameStatus = GameStatus.WON
            isTimerRunning = false
        }
    }

    fun toggleFlag(r: Int, c: Int) {
        if (gameStatus != GameStatus.PLAYING) return
        val current = grid[r][c]
        if (current.isRevealed) return

        val newGrid = grid.map { row -> row.map { it.copy() }.toMutableList() }
        newGrid[r][c].isFlagged = !newGrid[r][c].isFlagged
        grid = newGrid
    }

    val flagsPlaced = grid.sumOf { row -> row.count { it.isFlagged } }
    val remainingMines = (totalMines - flagsPlaced).coerceAtLeast(0)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFC0C0C0))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top 3D Inset Panel: Counter | Smiley | Timer
        Surface(
            color = Color(0xFFC0C0C0),
            shape = RoundedCornerShape(2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, Color(0xFF808080))
                .padding(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 3-Digit Digital LED Flag Counter
                DigitDisplay(remainingMines)

                // Smiley Reset Button
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .border(2.dp, Color(0xFFFFFFFF))
                        .background(Color(0xFFC0C0C0))
                        .clickable { startNewGame() }
                        .testTag("minesweeper_smiley_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    val (icon, tint) = when (gameStatus) {
                        GameStatus.PLAYING -> Icons.Default.SentimentSatisfied to Color(0xFFFFD54F)
                        GameStatus.WON -> Icons.Default.SentimentVerySatisfied to Color(0xFF81C784)
                        GameStatus.LOST -> Icons.Default.SentimentDissatisfied to Color(0xFFE57373)
                    }
                    Icon(icon, contentDescription = "Smiley", tint = tint, modifier = Modifier.size(24.dp))
                }

                // 3-Digit Digital LED Timer
                DigitDisplay(timerSeconds.coerceAtMost(999))
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Grid of 9x9 Cells
        Surface(
            color = Color(0xFF808080),
            modifier = Modifier
                .border(3.dp, Color(0xFF808080))
                .padding(2.dp)
        ) {
            Column {
                for (r in 0 until rows) {
                    Row {
                        for (c in 0 until cols) {
                            val cell = grid[r][c]
                            MinesweeperCellView(
                                cell = cell,
                                onReveal = { revealCell(r, c) },
                                onFlag = { toggleFlag(r, c) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DigitDisplay(value: Int) {
    Surface(
        color = Color.Black,
        shape = RoundedCornerShape(2.dp),
        modifier = Modifier.width(42.dp).height(26.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = String.format("%03d", value),
                color = Color.Red,
                fontSize = 15.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun MinesweeperCellView(
    cell: MineCell,
    onReveal: () -> Unit,
    onFlag: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .background(
                if (cell.isRevealed) {
                    if (cell.isMine) Color(0xFFFFCDD2) else Color(0xFFDCDCDC)
                } else Color(0xFFBDBDBD)
            )
            .border(
                1.dp,
                if (cell.isRevealed) Color(0xFF9E9E9E) else Color(0xFFFFFFFF)
            )
            .pointerInput(cell.row, cell.col) {
                detectTapGestures(
                    onTap = { onReveal() },
                    onLongPress = { onFlag() }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        if (cell.isRevealed) {
            if (cell.isMine) {
                Text("💣", fontSize = 13.sp)
            } else if (cell.neighboringMines > 0) {
                val numColor = when (cell.neighboringMines) {
                    1 -> Color(0xFF0000FF)
                    2 -> Color(0xFF008000)
                    3 -> Color(0xFFFF0000)
                    4 -> Color(0xFF000080)
                    5 -> Color(0xFF800000)
                    6 -> Color(0xFF008080)
                    else -> Color.Black
                }
                Text(
                    text = "${cell.neighboringMines}",
                    color = numColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        } else if (cell.isFlagged) {
            Icon(Icons.Default.Flag, contentDescription = "Flag", tint = Color.Red, modifier = Modifier.size(16.dp))
        }
    }
}

private fun generateGrid(rows: Int, cols: Int, totalMines: Int): List<List<MineCell>> {
    val grid = List(rows) { r -> List(cols) { c -> MineCell(r, c) } }

    var minesPlaced = 0
    while (minesPlaced < totalMines) {
        val r = (0 until rows).random()
        val c = (0 until cols).random()
        if (!grid[r][c].isMine) {
            grid[r][c].isMine = true
            minesPlaced++
        }
    }

    for (r in 0 until rows) {
        for (c in 0 until cols) {
            if (!grid[r][c].isMine) {
                var count = 0
                for (dr in -1..1) {
                    for (dc in -1..1) {
                        val nr = r + dr
                        val nc = c + dc
                        if (nr in 0 until rows && nc in 0 until cols && grid[nr][nc].isMine) {
                            count++
                        }
                    }
                }
                grid[r][c].neighboringMines = count
            }
        }
    }

    return grid
}
