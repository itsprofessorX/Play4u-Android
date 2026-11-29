package com.play4u.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.play4u.app.R
import com.play4u.app.theme.Play4uPurpleLight

@Composable
fun Play4uBrandLogo(
    modifier: Modifier = Modifier,
    iconSize: Dp = 30.dp,
    fontSize: TextUnit = 19.sp
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_play4u_mark),
            contentDescription = "Play4u Logo",
            modifier = Modifier.size(iconSize)
        )

        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                ) {
                    append("Play")
                }
                withStyle(
                    SpanStyle(
                        color = Play4uPurpleLight,
                        fontWeight = FontWeight.ExtraBold
                    )
                ) {
                    append("4u")
                }
            },
            fontSize = fontSize,
            letterSpacing = (-0.3).sp,
            maxLines = 1,
            softWrap = false
        )
    }
}
