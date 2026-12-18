
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MusicSkipperScreen()
                }
            }
        }
    }
}

@Composable
fun MusicSkipperScreen() {
    val context = LocalContext.current
    val isRunning by SkipTimerService.isRunning.collectAsState()
    
    var intervalSec by remember { mutableIntStateOf(120) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Music Skipper", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = if (isRunning) "● Auto-Skipping Active" else "● Ready to Skip",
            color = if (isRunning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
        
        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (isRunning) {
                    SkipTimerService.stop(context)
                } else {
                    SkipTimerService.start(context, intervalSec)
                }
            },
            modifier = Modifier.width(200.dp)
        ) {
            Text(if (isRunning) "Stop timer" else "Start timer")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = { intervalSec = (intervalSec - 10).coerceAtLeast(10) }) {
                Text("-")
            }
            Text("$intervalSec seconds")
            Button(onClick = { intervalSec += 10 }) {
                Text("+")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedButton(
            onClick = {
                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        ) {
            Text("Enable Notification Access")
        }
    }
}
