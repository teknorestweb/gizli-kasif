package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BottomTab
import com.example.ui.screens.AppAppearanceState
import com.example.ui.screens.LocalAppAppearance
import com.example.ui.screens.resolveFooterDesignSpec

@Composable
fun BottomNavBar(
    currentTab: BottomTab,
    onSelectTab: (BottomTab) -> Unit,
    footerStyleId: String = LocalAppAppearance.current.selectedFooterStyle,
    buttonStyleId: String = LocalAppAppearance.current.selectedButtonStyle,
    modifier: Modifier = Modifier
) {
    val spec = resolveFooterDesignSpec(footerStyleId)
    val btnStyle = AppAppearanceState.getActiveButtonOption(buttonStyleId)
    val indicatorShape = RoundedCornerShape(btnStyle.cornerRadius)

    val startColor = Color(spec.startColor)
    val endColor = Color(spec.endColor)
    val borderColor = Color(spec.borderColor)
    val contentBaseColor = Color(spec.contentColor)
    val activePillColor = Color(spec.activePillColor)

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.Transparent,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(startColor, endColor)))
        ) {
            // Üst çerçeve şeridi
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(borderColor)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomTab.entries.forEach { tab ->
                    val selected = tab == currentTab
                    val icon = when (tab) {
                        BottomTab.GAMES -> if (selected) Icons.Rounded.SportsEsports else Icons.Outlined.SportsEsports
                        BottomTab.DAILY -> if (selected) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth
                        BottomTab.STATS -> if (selected) Icons.Rounded.BarChart else Icons.Outlined.BarChart
                        BottomTab.STORE -> if (selected) Icons.Rounded.Storefront else Icons.Outlined.Storefront
                    }
                    val itemColor = if (selected) {
                        contentBaseColor
                    } else {
                        contentBaseColor.copy(alpha = 0.68f)
                    }
                    val interactionSource = remember { MutableInteractionSource() }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp)
                            .clip(indicatorShape)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(bounded = true),
                                onClick = { onSelectTab(tab) }
                            )
                            .padding(vertical = 4.dp)
                            .testTag("nav_${tab.route}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(indicatorShape)
                                .background(
                                    if (selected) activePillColor else Color.Transparent
                                )
                                .then(
                                    when {
                                        selected && btnStyle.borderColor != null && btnStyle.borderWidth > 0.dp ->
                                            Modifier.border(btnStyle.borderWidth, btnStyle.borderColor, indicatorShape)
                                        selected ->
                                            Modifier.border(1.5.dp, borderColor.copy(alpha = 0.75f), indicatorShape)
                                        else -> Modifier
                                    }
                                )
                                .padding(horizontal = 16.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.label,
                                tint = itemColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = tab.label,
                            color = itemColor,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
