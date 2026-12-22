package com.recall.reminders.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.recall.reminders.domain.DateFormatters
import com.recall.reminders.domain.ExecutiveTemplates
import com.recall.reminders.domain.ReminderTemplate
import com.recall.reminders.ui.theme.RecallTheme
import com.recall.reminders.ui.theme.toVector

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplatesSheet(
    onDismiss: () -> Unit,
    onSelectTemplate: (ReminderTemplate) -> Unit
) {
    val c = RecallTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = c.background,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .size(width = 36.dp, height = 5.dp)
                    .clip(CircleShape)
                    .background(c.labelTertiary.copy(alpha = 0.6f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Executive Templates",
                style = MaterialTheme.typography.headlineMedium,
                color = c.labelPrimary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Text(
                text = "One-tap workflows built for busy freelancers & founders",
                style = MaterialTheme.typography.bodyMedium,
                color = c.labelSecondary,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )
            Spacer(Modifier.height(14.dp))

            IosGroupedCard {
                ExecutiveTemplates.all.forEachIndexed { idx, template ->
                    IosGroupedRow(
                        title = template.title,
                        subtitle = "${template.subtitle} · ${DateFormatters.formatDuration(template.estimatedMinutes)} · ${template.subtasks.size} steps",
                        leading = {
                            IosIconBadge(
                                icon = template.iconKey.toVector(),
                                color = c.accent(template.colorKey),
                                size = 34.dp,
                                iconSize = 18.dp
                            )
                        },
                        onClick = {
                            onSelectTemplate(template)
                            onDismiss()
                        }
                    )
                    if (idx < ExecutiveTemplates.all.lastIndex) IosHairline(startIndent = 60.dp)
                }
            }
            Spacer(Modifier.height(18.dp))
        }
    }
}
