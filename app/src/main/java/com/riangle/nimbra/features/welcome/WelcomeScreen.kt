package com.riangle.nimbra.features.welcome

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.riangle.nimbra.R
import com.riangle.nimbra.design.MicrosoftLogo
import com.riangle.nimbra.design.NimbraTextStyle
import com.riangle.nimbra.design.NimbraTheme
import com.riangle.nimbra.design.ProviderButton
import com.riangle.nimbra.engine.OAuthProvider

/** 01 · Welcome: connect the first account. */
@Composable
fun WelcomeScreen(
    isSigningIn: Boolean,
    onSignIn: (OAuthProvider) -> Unit,
    onOtherAddress: () -> Unit,
) {
    val colors = NimbraTheme.colors
    Box(Modifier.fillMaxSize().background(colors.bgList)) {
        // A soft sky behind the icon, like the desktop's first screen.
        Box(
            Modifier
                .fillMaxSize()
                .blur(40.dp)
                .background(
                    Brush.radialGradient(
                        0f to colors.accent.copy(alpha = 0.34f),
                        0.5f to colors.accentRose.copy(alpha = 0.08f),
                        1f to Color.Transparent,
                        center = androidx.compose.ui.geometry.Offset.Unspecified,
                        radius = 780f,
                    ),
                ),
        )
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(1f))
            Hero()
            Spacer(Modifier.weight(1f))
            Column(
                Modifier.widthIn(max = 354.dp).padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ProviderButton(stringResource(R.string.continue_with_google), { onSignIn(OAuthProvider.Google) }, enabled = !isSigningIn) {
                    Image(painterResource(R.drawable.ic_google), contentDescription = null, modifier = Modifier.size(20.dp))
                }
                ProviderButton(stringResource(R.string.continue_with_microsoft), { onSignIn(OAuthProvider.Microsoft) }, enabled = !isSigningIn) {
                    MicrosoftLogo()
                }
                Text(
                    stringResource(R.string.use_another_address),
                    style = NimbraTextStyle.BodyMedium.style,
                    color = colors.accent,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .clickable(enabled = !isSigningIn, role = Role.Button, onClick = onOtherAddress)
                        .padding(8.dp),
                )
                Text(stringResource(R.string.private_by_default), style = NimbraTextStyle.Footnote.style, color = colors.textTertiary)
            }
        }
    }
}

@Composable
private fun Hero() {
    val colors = NimbraTheme.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Image(painterResource(R.drawable.app_icon_preview), contentDescription = null, modifier = Modifier.size(112.dp))
        val title = stringResource(R.string.connect_your_inbox)
        val word = stringResource(R.string.connect_your_inbox_word)
        Text(
            text = buildAnnotatedString {
                val at = title.indexOf(word)
                if (at < 0) {
                    append(title)
                } else {
                    append(title.substring(0, at))
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(word) }
                    append(title.substring(at + word.length))
                }
            },
            style = NimbraTextStyle.LargeTitle.style,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            stringResource(R.string.welcome_subtitle),
            style = NimbraTextStyle.Subhead.style,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 300.dp),
        )
    }
}
