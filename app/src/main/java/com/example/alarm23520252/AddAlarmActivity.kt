package com.example.alarm23520252

import android.app.Activity
import android.os.Bundle
import android.widget.TimePicker
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import java.util.Calendar

private val Teal = Color(0xFF26C6DA)
private val Pink = Color(0xFFF50057)

class AddAlarmActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val existingId = intent.getLongExtra(EXTRA_ALARM_ID, -1L).takeIf { it > 0 }
        val existing = existingId?.let { id ->
            AlarmStorage.load(this).firstOrNull { it.id == id }
        }
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    AddAlarmScreen(
                        existing = existing,
                        onSave = { alarm ->
                            AlarmStorage.upsert(this, alarm)
                            AlarmScheduler.schedule(this, alarm)
                            setResult(Activity.RESULT_OK)
                            finish()
                        },
                        onDelete = { id ->
                            AlarmStorage.load(this).firstOrNull { it.id == id }?.let {
                                AlarmScheduler.cancel(this, it)
                            }
                            AlarmStorage.remove(this, id)
                            setResult(Activity.RESULT_OK)
                            finish()
                        },
                        onBack = { finish() }
                    )
                }
            }
        }
    }

    companion object {
        const val EXTRA_ALARM_ID = "extra_alarm_id"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddAlarmScreen(
    existing: Alarm?,
    onSave: (Alarm) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: () -> Unit
) {
    val now = Calendar.getInstance()
    var hour by remember { mutableStateOf(existing?.hour ?: now.get(Calendar.HOUR_OF_DAY)) }
    var minute by remember { mutableStateOf(existing?.minute ?: now.get(Calendar.MINUTE)) }
    var label by remember { mutableStateOf(existing?.label ?: "") }
    var days by remember { mutableStateOf(existing?.daysOfWeek ?: emptySet()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Alarm", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val id = existing?.id ?: System.currentTimeMillis()
                        onSave(
                            Alarm(
                                id = id,
                                hour = hour,
                                minute = minute,
                                label = label.ifBlank { "A New Alarm!" },
                                daysOfWeek = days,
                                enabled = true
                            )
                        )
                    }) {
                        Icon(Icons.Default.Save, contentDescription = "Save", tint = Color.White)
                    }
                    IconButton(onClick = { existing?.id?.let(onDelete) ?: onBack() }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Teal)
            )
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .background(Color.White)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text("Time", color = Pink, fontSize = 14.sp)
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            AndroidView(
                modifier = Modifier.fillMaxWidth(),
                factory = { ctx ->
                    TimePicker(ctx).apply {
                        setIs24HourView(false)
                        this.hour = hour
                        this.minute = minute
                        setOnTimeChangedListener { _, h, m -> hour = h; minute = m }
                    }
                }
            )
            Spacer(Modifier.height(16.dp))
            Text("Label", color = Pink, fontSize = 14.sp)
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                placeholder = { Text("A New Alarm!", color = Color.Gray) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            Text("Days", color = Pink, fontSize = 14.sp)
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            val dayList = listOf(
                Calendar.MONDAY to "Monday",
                Calendar.TUESDAY to "Tuesday",
                Calendar.WEDNESDAY to "Wednesday",
                Calendar.THURSDAY to "Thursday",
                Calendar.FRIDAY to "Friday",
                Calendar.SATURDAY to "Saturday",
                Calendar.SUNDAY to "Sunday"
            )
            dayList.forEach { (id, name) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(name, modifier = Modifier.weight(1f), fontSize = 16.sp, color = Color.Black)
                    Checkbox(
                        checked = id in days,
                        onCheckedChange = { checked ->
                            days = if (checked) days + id else days - id
                        },
                        colors = CheckboxDefaults.colors(checkedColor = Pink)
                    )
                }
            }
        }
    }
}
