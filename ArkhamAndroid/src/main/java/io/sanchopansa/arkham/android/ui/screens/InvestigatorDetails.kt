package io.sanchopansa.arkham.android.ui.screens

import androidx.annotation.StringRes

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.sanchopansa.arkham.android.R
import io.sanchopansa.arkham.core.Phase
import io.sanchopansa.arkham.core.investigators.InvestigatorDefinition
import io.sanchopansa.arkham.core.investigators.SkillRecord

@Composable
fun InvestigatorDetails(
    investigator: InvestigatorDefinition,
    onSelect: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    Column(modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text(investigator.name, style = MaterialTheme.typography.headlineMedium)
                Text(investigator.title, style = MaterialTheme.typography.titleMedium)
            }

            Text(stringResource(R.string.investigator_health, investigator.stamina))
            Text(stringResource(R.string.investigator_sanity, investigator.sanity))

            Column {
                Text(
                    stringResource(R.string.investigator_skills),
                    style = MaterialTheme.typography.titleLarge
                )
                SkillTable(
                    investigator.speedSneak,
                    R.string.skill_speed,
                    R.string.skill_sneak
                )
                SkillTable(
                    investigator.fightWill,
                    R.string.skill_fight,
                    R.string.skill_will
                )
                SkillTable(
                    investigator.loreLuck,
                    R.string.skill_lore,
                    R.string.skill_luck
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(R.string.investigator_possessions),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(stringResource(R.string.investigator_money, investigator.startingProperty.money))
                Text(stringResource(R.string.investigator_clues, investigator.startingProperty.clues))
                Text(stringResource(R.string.investigator_resources_placeholder))
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(R.string.investigator_ability),
                    style = MaterialTheme.typography.titleLarge
                )
                for (ability in investigator.abilities) {
                    Text(ability.name, style = MaterialTheme.typography.titleMedium)
                    val phaseLabel = when (ability.phase) {
                        Phase.UPKEEP -> R.string.phase_upkeep
                        Phase.MOVEMENT -> R.string.phase_movement
                        Phase.ARKHAM_ENCOUNTER -> R.string.phase_arkham_encounter
                        Phase.OTHER_WORLD_ENCOUNTER -> R.string.phase_other_world_encounter
                        Phase.MYTHOS -> R.string.phase_mythos
                        Phase.ANY -> R.string.phase_any
                    }
                    Text(
                        stringResource(
                            R.string.investigator_ability_description,
                            stringResource(phaseLabel),
                            ability.description
                        )
                    )
                }
            }

            Text(stringResource(R.string.investigator_location_placeholder))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.investigator_examine_back))
            }
            Button(onClick = onSelect, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.investigator_examine_select))
            }
        }
    }
}

@Composable
private fun SkillTable(
    skill: SkillRecord,
    @StringRes blueLabel: Int,
    @StringRes redLabel: Int
) {
    TableRow(stringResource(blueLabel), skill.minBlue, 1, Modifier, Color.Blue)
    TableRow(stringResource(redLabel), skill.maxRed, -1, Modifier, Color.Red)
    Spacer(Modifier.height(5.dp))
}

@Composable
private fun TableRow(title: String, start: Int, step: Int, modifier: Modifier, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier.fillMaxWidth(0.8f)) {
        Text(text = title, modifier = Modifier.weight(0.6f), fontWeight = FontWeight.Bold, color = color)
        repeat(4) { index ->
            Text(
                text = "${start + step * index}",
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(0.1f),
                color = color
            )
        }
    }
}
