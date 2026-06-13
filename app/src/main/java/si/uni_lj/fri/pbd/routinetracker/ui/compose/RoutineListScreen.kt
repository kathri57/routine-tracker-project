package si.uni_lj.fri.pbd.routinetracker.ui.compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import si.uni_lj.fri.pbd.routinetracker.ui.RoutineListItem

@Composable
fun RoutineListScreen(
    routines: List<RoutineListItem>,
    onRoutineClick: (RoutineListItem) -> Unit,
    onAddRoutine: () -> Unit,
    onCheckExecution: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onAddRoutine,
                modifier = Modifier.weight(1f)
            ) {
                Text("Add Routine")
            }

            Button(
                onClick = onCheckExecution,
                modifier = Modifier.weight(1f)
            ) {
                Text("Check execution")
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(routines) { item ->
                RoutineCard(
                    item = item,
                    onClick = { onRoutineClick(item) }
                )
            }
        }
    }
}

@Composable
private fun RoutineCard(
    item: RoutineListItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = item.type,
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = formatTimeRange(item.startTime, item.endTime),
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = formatLastStatus(item.lastCompleted),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

private fun formatTimeRange(startTime: Long, endTime: Long): String {
    val startH = (startTime / 60).toInt()
    val startM = (startTime % 60).toInt()
    val endH = (endTime / 60).toInt()
    val endM = (endTime % 60).toInt()

    return "%02d:%02d - %02d:%02d".format(startH, startM, endH, endM)
}

private fun formatLastStatus(lastCompleted: Boolean?): String {
    return when (lastCompleted) {
        true -> "Last: Completed"
        false -> "Last: Missed"
        null -> "Last: No history"
    }
}