package com.chefai.cooking.presentation.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.chefai.cooking.R
import com.chefai.cooking.presentation.home.DayPeriod
import com.chefai.cooking.ui.theme.ChefAiTheme
import com.chefai.cooking.ui.theme.Dimensions
import com.chefai.cooking.ui.theme.Spacing

/** Greeting, subtitle and the profile entry point (F02 §4.1, WIREFRAME §5). */
@Composable
fun HomeHeader(
    dayPeriod: DayPeriod,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.spacing1)) {
            Text(
                text = stringResource(dayPeriod.greetingRes()),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(R.string.home_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = ChefAiTheme.extendedColors.textSecondary,
            )
        }
        Spacer(Modifier.width(Spacing.spacing3))
        Surface(
            onClick = onProfileClick,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(Dimensions.borderWidth, ChefAiTheme.extendedColors.border),
            modifier = Modifier.size(Dimensions.minTouchTarget),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(R.drawable.ic_profile),
                    contentDescription = stringResource(R.string.nav_profile),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(Dimensions.iconStandard),
                )
            }
        }
    }
}

private fun DayPeriod.greetingRes(): Int = when (this) {
    DayPeriod.MORNING -> R.string.home_greeting_morning
    DayPeriod.AFTERNOON -> R.string.home_greeting_afternoon
    DayPeriod.EVENING -> R.string.home_greeting_evening
}
