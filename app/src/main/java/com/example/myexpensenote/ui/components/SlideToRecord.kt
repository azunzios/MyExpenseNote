package com.example.myexpensenote.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myexpensenote.R
import com.example.myexpensenote.data.ExpenseType
import com.example.myexpensenote.ui.theme.MyExpenseNoteTheme
import kotlin.math.roundToInt

@Composable
fun SlideToRecord(
    onSlideComplete: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    expenseType: ExpenseType = ExpenseType.EXPENSE
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    var isSliding by remember { mutableStateOf(false) }
    
    val density = LocalDensity.current
    val maxOffsetPx = with(density) { 280.dp.toPx() } // Lebih besar agar harus sampai pojok
    val view = LocalView.current // For haptic feedback
    
    // Warna berdasarkan tipe - SELALU tampilkan warna sesuai tipe
    val backgroundColor = if (expenseType == ExpenseType.EXPENSE) {
        if (enabled) Color(0xFFFFCDD2) else Color(0xFFFFCDD2).copy(alpha = 0.5f) // Pink muda
    } else {
        if (enabled) Color(0xFFC8E6C9) else Color(0xFFC8E6C9).copy(alpha = 0.5f) // Hijau muda
    }
    
    val buttonColor = if (expenseType == ExpenseType.EXPENSE) {
        if (enabled) Color(0xFFE53935) else Color(0xFFE53935).copy(alpha = 0.5f) // Merah
    } else {
        if (enabled) Color(0xFF43A047) else Color(0xFF43A047).copy(alpha = 0.5f) // Hijau
    }
    
    val textColor = if (expenseType == ExpenseType.EXPENSE) {
        if (enabled) Color(0xFFB71C1C).copy(alpha = 0.6f) else Color(0xFFB71C1C).copy(alpha = 0.3f)
    } else {
        if (enabled) Color(0xFF1B5E20).copy(alpha = 0.6f) else Color(0xFF1B5E20).copy(alpha = 0.3f)
    }
    
    // Animate back to start when released
    val animatedOffset by animateFloatAsState(
        targetValue = if (isSliding) offsetX else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "slide_animation"
    )
    
    // Check if slide is complete
    LaunchedEffect(offsetX) {
        if (offsetX >= maxOffsetPx && enabled) {
            // Haptic feedback saat complete
            view.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)
            onSlideComplete()
            offsetX = 0f
            isSliding = false
        }
    }
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp) // Lebih kecil dari 70dp
            .clip(RoundedCornerShape(28.dp)) // Sesuaikan dengan height
            .background(backgroundColor),
        contentAlignment = Alignment.CenterStart
    ) {

        Text(
            text = if (expenseType == ExpenseType.EXPENSE) 
                stringResource(R.string.catat_pengeluaran)
            else 
                stringResource(R.string.catat_pendapatan),
            modifier = Modifier.fillMaxWidth(),
            fontSize = 14.sp, // Lebih kecil
            fontWeight = FontWeight.Medium,
            color = textColor,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        
        // Sliding circle
        Box(
            modifier = Modifier
                .offset { IntOffset(animatedOffset.roundToInt(), 0) }
                .padding(6.dp) // Lebih kecil
                .size(44.dp) // Lebih kecil dari 54dp
                .clip(CircleShape)
                .background(buttonColor)
                .pointerInput(enabled) {
                    if (enabled) {
                        detectHorizontalDragGestures(
                            onDragStart = { 
                                isSliding = true
                                // Haptic feedback saat mulai drag
                                view.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
                            },
                            onDragEnd = { 
                                isSliding = false 
                            },
                            onDragCancel = { 
                                isSliding = false 
                            },
                            onHorizontalDrag = { _, dragAmount ->
                                val newOffset = (offsetX + dragAmount).coerceIn(0f, maxOffsetPx)
                                // Haptic feedback setiap 50px
                                if ((newOffset / 50).toInt() > (offsetX / 50).toInt()) {
                                    view.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK)
                                }
                                offsetX = newOffset
                            }
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {

            // Arrow icon centered
            Icon(
                painter = painterResource(id = R.drawable.ic_arrow_forward),
                contentDescription = "Arrow Forward",
                tint = Color.White, // ganti warna icon
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentSize(Alignment.Center)
                    .size(24.dp) // ukuran icon
            )
        }
    }
}

@Preview(showBackground = true, name = "Slide to Record - Pengeluaran")
@Composable
fun PreviewSlideToRecordExpense() {
    MyExpenseNoteTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SlideToRecord(
                onSlideComplete = { },
                enabled = true,
                expenseType = ExpenseType.EXPENSE
            )
        }
    }
}

@Preview(showBackground = true, name = "Slide to Record - Pendapatan")
@Composable
fun PreviewSlideToRecordIncome() {
    MyExpenseNoteTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SlideToRecord(
                onSlideComplete = { },
                enabled = true,
                expenseType = ExpenseType.INCOME
            )
        }
    }
}

@Preview(showBackground = true, name = "Slide to Record - Disabled")
@Composable
fun PreviewSlideToRecordDisabled() {
    MyExpenseNoteTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SlideToRecord(
                onSlideComplete = { },
                enabled = false,
                expenseType = ExpenseType.EXPENSE
            )
        }
    }
}
