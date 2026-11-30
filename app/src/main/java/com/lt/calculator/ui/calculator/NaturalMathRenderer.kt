package com.lt.calculator.ui.calculator

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lt.calculator.core.engine.NaturalMathNode
import com.lt.calculator.ui.theme.JetBrainsMonoFamily
import com.lt.calculator.ui.theme.LocalLtColors

/**
 * Custom Jetpack Compose Natural Textbook Display renderer.
 * Renders stacked fractions, radical signs with overhead vinculum bars,
 * superscripts, subscripts, integration/summation notation, and absolute bars.
 */
@Composable
fun NaturalMathRenderer(
    node: NaturalMathNode,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 22.sp,
    textColor: Color? = null
) {
    val colors = LocalLtColors.current
    val resolvedColor = textColor ?: colors.textPrimary

    Box(modifier = modifier) {
        RenderMathNode(
            node = node,
            fontSize = fontSize,
            textColor = resolvedColor,
            operatorColor = colors.accentCyan,
            symbolColor = colors.highlight
        )
    }
}

@Composable
private fun RenderMathNode(
    node: NaturalMathNode,
    fontSize: TextUnit,
    textColor: Color,
    operatorColor: Color,
    symbolColor: Color
) {
    when (node) {
        is NaturalMathNode.Row -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                node.children.forEach { child ->
                    RenderMathNode(
                        node = child,
                        fontSize = fontSize,
                        textColor = textColor,
                        operatorColor = operatorColor,
                        symbolColor = symbolColor
                    )
                }
            }
        }

        is NaturalMathNode.Text -> {
            val color = when {
                node.isOperator -> operatorColor
                node.isSymbol -> symbolColor
                else -> textColor
            }
            Text(
                text = node.text,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = if (node.isOperator) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = fontSize,
                color = color,
                maxLines = 1,
                softWrap = false
            )
        }

        is NaturalMathNode.Fraction -> {
            val childSize = (fontSize.value * 0.78f).coerceAtLeast(11f).sp
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(IntrinsicSize.Max)
                    .padding(horizontal = 3.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    RenderMathNode(node.numerator, childSize, textColor, operatorColor, symbolColor)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.8.dp)
                        .background(operatorColor)
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    RenderMathNode(node.denominator, childSize, textColor, operatorColor, symbolColor)
                }
            }
        }

        is NaturalMathNode.Sqrt -> {
            val innerSize = (fontSize.value * 0.90f).coerceAtLeast(12f).sp
            val indexSize = (fontSize.value * 0.56f).coerceAtLeast(9f).sp
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.padding(horizontal = 2.dp)
            ) {
                if (node.index != null) {
                    Box(modifier = Modifier.offset(x = 3.dp, y = (-8).dp)) {
                        RenderMathNode(node.index, indexSize, symbolColor, operatorColor, symbolColor)
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.height(IntrinsicSize.Min)
                ) {
                    // Radical left hook drawn via Canvas
                    Canvas(
                        modifier = Modifier
                            .width(12.dp)
                            .fillMaxHeight()
                    ) {
                        val w = size.width
                        val h = size.height
                        val path = Path().apply {
                            moveTo(0f, h * 0.58f)
                            lineTo(w * 0.30f, h * 0.54f)
                            lineTo(w * 0.60f, h * 0.92f)
                            lineTo(w, 2.dp.toPx())
                        }
                        drawPath(
                            path = path,
                            color = operatorColor,
                            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                    // Top vinculum bar + radicand
                    Column(modifier = Modifier.width(IntrinsicSize.Max)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.8.dp)
                                .background(operatorColor)
                        )
                        Box(modifier = Modifier.padding(start = 2.dp, end = 4.dp, top = 2.dp)) {
                            RenderMathNode(node.radicand, innerSize, textColor, operatorColor, symbolColor)
                        }
                    }
                }
            }
        }

        is NaturalMathNode.Power -> {
            val expSize = (fontSize.value * 0.65f).coerceAtLeast(10f).sp
            Row(verticalAlignment = Alignment.Top) {
                Box(modifier = Modifier.padding(top = 4.dp)) {
                    RenderMathNode(node.base, fontSize, textColor, operatorColor, symbolColor)
                }
                Box(modifier = Modifier.offset(y = (-2).dp)) {
                    RenderMathNode(node.exponent, expSize, symbolColor, operatorColor, symbolColor)
                }
            }
        }

        is NaturalMathNode.Subscript -> {
            val subSize = (fontSize.value * 0.65f).coerceAtLeast(10f).sp
            Row(verticalAlignment = Alignment.Bottom) {
                RenderMathNode(node.base, fontSize, textColor, operatorColor, symbolColor)
                Box(modifier = Modifier.offset(y = 3.dp)) {
                    RenderMathNode(node.subscript, subSize, symbolColor, operatorColor, symbolColor)
                }
            }
        }

        is NaturalMathNode.Paren -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "(",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = fontSize,
                    color = operatorColor.copy(alpha = 0.85f)
                )
                RenderMathNode(node.inner, fontSize, textColor, operatorColor, symbolColor)
                Text(
                    text = ")",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = fontSize,
                    color = operatorColor.copy(alpha = 0.85f)
                )
            }
        }

        is NaturalMathNode.Abs -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(IntrinsicSize.Min)
            ) {
                Box(
                    modifier = Modifier
                        .width(1.8.dp)
                        .fillMaxHeight()
                        .background(operatorColor)
                )
                Spacer(Modifier.width(3.dp))
                RenderMathNode(node.inner, fontSize, textColor, operatorColor, symbolColor)
                Spacer(Modifier.width(3.dp))
                Box(
                    modifier = Modifier
                        .width(1.8.dp)
                        .fillMaxHeight()
                        .background(operatorColor)
                )
            }
        }

        is NaturalMathNode.Integral -> {
            val boundSize = (fontSize.value * 0.58f).coerceAtLeast(10f).sp
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    RenderMathNode(node.upper, boundSize, symbolColor, operatorColor, symbolColor)
                    Text(
                        text = "∫",
                        fontSize = (fontSize.value * 1.45f).sp,
                        fontStyle = FontStyle.Italic,
                        color = operatorColor
                    )
                    RenderMathNode(node.lower, boundSize, symbolColor, operatorColor, symbolColor)
                }
                Spacer(Modifier.width(4.dp))
                RenderMathNode(node.body, fontSize, textColor, operatorColor, symbolColor)
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "d${node.variable}",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = fontSize,
                    color = symbolColor
                )
            }
        }

        is NaturalMathNode.Summation -> {
            val boundSize = (fontSize.value * 0.56f).coerceAtLeast(10f).sp
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    RenderMathNode(node.upper, boundSize, symbolColor, operatorColor, symbolColor)
                    Text(
                        text = "Σ",
                        fontSize = (fontSize.value * 1.35f).sp,
                        fontWeight = FontWeight.Bold,
                        color = operatorColor
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${node.variable}=",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = boundSize,
                            color = symbolColor
                        )
                        RenderMathNode(node.lower, boundSize, symbolColor, operatorColor, symbolColor)
                    }
                }
                Spacer(Modifier.width(4.dp))
                RenderMathNode(node.body, fontSize, textColor, operatorColor, symbolColor)
            }
        }

        is NaturalMathNode.Derivative -> {
            val small = (fontSize.value * 0.72f).coerceAtLeast(10f).sp
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(IntrinsicSize.Max)
                ) {
                    Text("d", fontFamily = JetBrainsMonoFamily, fontSize = small, color = operatorColor)
                    Box(modifier = Modifier.fillMaxWidth().height(1.5.dp).background(operatorColor))
                    Text("d${node.variable}", fontFamily = JetBrainsMonoFamily, fontSize = small, color = operatorColor)
                }
                Spacer(Modifier.width(3.dp))
                RenderMathNode(NaturalMathNode.Paren(node.body), fontSize, textColor, operatorColor, symbolColor)
                if (node.atValue != null) {
                    Text("|", fontSize = fontSize, color = operatorColor)
                    RenderMathNode(node.atValue, small, symbolColor, operatorColor, symbolColor)
                }
            }
        }
    }
}
