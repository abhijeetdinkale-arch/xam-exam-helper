package com.xam.examhelper.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xam.examhelper.R

private val HeroCream = Color(0xFFE0D7CE)
private val ActivePillPurple = Color(0xFF5B14F0)
private val TrackLavender = Color(0xFFF3F0FA)

@Composable
fun LoginScreen(
    onContinueWithoutSignIn: () -> Unit,
) {
    var isSignUp by remember { mutableStateOf(true) }
    var previewNotice by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HeroCream),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            // Top hero section matching the logo's warm cream background seamlessly
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.etsy_logo),
                    contentDescription = "Etsy Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(270.dp)
                        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                        .drawWithContent {
                            drawContent()
                            drawRect(
                                brush = Brush.radialGradient(
                                    0.68f to Color.Black,
                                    1.0f to Color.Transparent,
                                    center = center,
                                    radius = size.minDimension / 2f,
                                ),
                                blendMode = BlendMode.DstIn,
                            )
                        },
                )
            }

            // Bottom white auth sheet
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = Color.White,
                shadowElevation = 16.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 24.dp),
                ) {
                    // Sign Up / Sign In segmented toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(TrackLavender)
                            .padding(4.dp),
                    ) {
                        AuthTabPill(
                            label = "Sign Up",
                            selected = isSignUp,
                            inactiveTextColor = Color(0xFF4B5563),
                            onClick = {
                                isSignUp = true
                                previewNotice = null
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                        AuthTabPill(
                            label = "Sign In",
                            selected = !isSignUp,
                            inactiveTextColor = Color(0xFF4B5563),
                            onClick = {
                                isSignUp = false
                                previewNotice = null
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Text(
                        text = if (isSignUp) "Create account" else "Welcome back",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "NEET, JEE & MHT-CET PYQs, notes & mock tests in one place.",
                        fontSize = 14.sp,
                        color = Color(0xFF6B7280),
                        lineHeight = 20.sp,
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    // Continue with Google
                    Surface(
                        onClick = {
                            previewNotice = "Google Sign-In coming soon — tap \"Continue without signing in\" below."
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(27.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            GoogleGIcon(modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Continue with Google",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF111827),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Continue with Apple
                    Surface(
                        onClick = {
                            previewNotice = "Apple Sign-In coming soon — tap \"Continue without signing in\" below."
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(27.dp),
                        color = Color.Black,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AppleLogoIcon(modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Continue with Apple",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                            )
                        }
                    }

                    AnimatedVisibility(visible = previewNotice != null) {
                        Text(
                            text = previewNotice.orEmpty(),
                            fontSize = 12.sp,
                            color = ActivePillPurple,
                            modifier = Modifier.padding(top = 12.dp),
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onContinueWithoutSignIn)
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Continue without signing in →",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ActivePillPurple,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthTabPill(
    label: String,
    selected: Boolean,
    inactiveTextColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) ActivePillPurple else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Color.White else inactiveTextColor,
        )
    }
}

@Composable
private fun GoogleGIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.22f
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        val topLeft = Offset(inset, inset)

        drawArc(
            color = Color(0xFFEA4335),
            startAngle = -145f,
            sweepAngle = 105f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt),
        )
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 145f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt),
        )
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 40f,
            sweepAngle = 105f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt),
        )
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -5f,
            sweepAngle = 50f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt),
        )
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.52f, size.height * 0.5f),
            end = Offset(size.width * 0.94f, size.height * 0.5f),
            strokeWidth = stroke,
            cap = StrokeCap.Butt,
        )
    }
}

@Composable
private fun AppleLogoIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Apple body
        val body = Path().apply {
            moveTo(w * 0.50f, h * 0.30f)
            cubicTo(w * 0.38f, h * 0.26f, w * 0.22f, h * 0.32f, w * 0.18f, h * 0.48f)
            cubicTo(w * 0.14f, h * 0.68f, w * 0.26f, h * 0.95f, w * 0.38f, h * 0.95f)
            cubicTo(w * 0.44f, h * 0.95f, w * 0.47f, h * 0.91f, w * 0.52f, h * 0.91f)
            cubicTo(w * 0.57f, h * 0.91f, w * 0.60f, h * 0.95f, w * 0.66f, h * 0.95f)
            cubicTo(w * 0.78f, h * 0.95f, w * 0.87f, h * 0.72f, w * 0.88f, h * 0.68f)
            cubicTo(w * 0.74f, h * 0.62f, w * 0.72f, h * 0.42f, w * 0.85f, h * 0.36f)
            cubicTo(w * 0.78f, h * 0.26f, w * 0.62f, h * 0.26f, w * 0.50f, h * 0.30f)
            close()
        }
        drawPath(body, color = Color.White)

        // Leaf
        val leaf = Path().apply {
            moveTo(w * 0.52f, h * 0.24f)
            cubicTo(w * 0.52f, h * 0.12f, w * 0.62f, h * 0.04f, w * 0.70f, h * 0.04f)
            cubicTo(w * 0.70f, h * 0.16f, w * 0.60f, h * 0.24f, w * 0.52f, h * 0.24f)
            close()
        }
        drawPath(leaf, color = Color.White)
    }
}
