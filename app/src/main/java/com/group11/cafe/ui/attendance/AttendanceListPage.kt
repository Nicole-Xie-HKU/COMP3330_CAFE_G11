package com.group11.cafe.ui.attendance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import com.group11.cafe.ui.components.AvatarInitial
import com.group11.cafe.ui.components.EmptyState
import com.group11.cafe.ui.components.ProgressRing
import com.group11.cafe.ui.components.enterUp

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group11.cafe.data.model.AttendanceRecord
import com.group11.cafe.data.model.EventMember
import com.group11.cafe.viewmodel.AttendanceViewModel
import com.group11.cafe.data.repository.EventMemberRepository
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun AttendanceListPage(
    eventId: String,
    sessionId: String
) {
    val attendanceViewModel: AttendanceViewModel = viewModel()
    val members = remember { EventMemberRepository() }
    var records by remember { mutableStateOf<List<AttendanceRecord>>(emptyList()) }
    var participants by remember { mutableStateOf<List<EventMember>>(emptyList()) }
    var attendanceReady by remember { mutableStateOf(false) }
    var rosterReady by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    DisposableEffect(eventId, sessionId) {
        val attendanceListener = attendanceViewModel.listenForSession(
            eventId,
            sessionId,
            onChange = {
                records = it
                attendanceReady = true
            },
            onFailure = {
                errorMessage = it.message ?: "Could not load attendance."
                attendanceReady = true
            }
        )
        val rosterListener = members.listenRoster(
            eventId, participantsOnly = true,
            changed = {
                participants = it
                rosterReady = true
            },
            failed = {
                errorMessage = it.message ?: "Could not load participants."
                rosterReady = true
            }
        )

        onDispose {
            attendanceListener.remove()
            rosterListener.remove()
        }
    }

    val checkedIn = records.sortedBy { it.participantName }
    val checkedInIds = records.map { it.participantId }.toSet()
    val notCheckedIn = participants.filter { it.userId !in checkedInIds }

    var showMissing by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!attendanceReady || !rosterReady) {
            CircularProgressIndicator()
        } else {
            if (errorMessage != null) {
                Text(
                    text = errorMessage ?: "",
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                ProgressRing(participants.size - notCheckedIn.size, participants.size, 104.dp)
                Column(Modifier.padding(start = 16.dp)) {
                    Text("Checked in", style = MaterialTheme.typography.headlineSmall)
                    Text("${participants.size - notCheckedIn.size} of ${participants.size} participants checked in", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                SegmentedButton(showMissing, { showMissing = true }, SegmentedButtonDefaults.itemShape(0, 2)) {
                    Text("Not yet (${notCheckedIn.size})")
                }
                SegmentedButton(!showMissing, { showMissing = false }, SegmentedButtonDefaults.itemShape(1, 2)) {
                    Text("Arrived (${checkedIn.size})")
                }
            }

            if (showMissing) {
                if (notCheckedIn.isEmpty()) {
                    EmptyState(Icons.Outlined.Celebration, "Every participant has checked in.")
                } else {
                    notCheckedIn.forEachIndexed { index, participant ->
                        PersonRow(participant.name, "Not checked in", Modifier.enterUp(index))
                    }
                }
            } else {
                checkedIn.forEachIndexed { index, record ->
                    PersonRow(record.participantName, attendanceLine(record).removePrefix(record.participantName).removePrefix(", "), Modifier.enterUp(index))
                }
            }
        }
    }
}

@Composable
private fun PersonRow(name: String, detail: String, modifier: Modifier) {
    Row(modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        AvatarInitial(name)
        Text(name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f).padding(horizontal = 12.dp))
        Text(detail, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun attendanceLine(record: AttendanceRecord): String {
    val stamp = record.checkedInAt ?: return record.participantName
    val time = stamp.toDate()
        .toInstant()
        .atZone(ZoneId.systemDefault())
        .toLocalTime()
        .format(DateTimeFormatter.ofPattern("HH:mm"))
    return "${record.participantName}, $time"
}
