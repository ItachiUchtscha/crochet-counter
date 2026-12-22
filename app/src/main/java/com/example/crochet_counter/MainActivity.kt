package com.example.crochet_counter

import android.R
import android.R.attr.onClick
import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import android.os.Bundle
import android.text.format.DateUtils
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults.containerColor
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CheckboxDefaults.colors
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crochet_counter.ui.theme.Crochet_counterTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import java.util.Timer
import kotlin.collections.emptySet
import kotlin.time.Duration.Companion.milliseconds

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme{
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("crochet", Context.MODE_PRIVATE)}
    var project by rememberSaveable { mutableStateOf<String?>(null)}
    val quer = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (project.isNullOrEmpty()){
        Projects(prefs, onOpen = { project = it} )
    }
    else {
        Box(Modifier.fillMaxSize().safeDrawingPadding()) {
            if (quer) {
                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { Zaehler(prefs, project!!) }
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Timer(
                            prefs,
                            project!!
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().padding(top = 80.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Zaehler(prefs, project!!)
                    Spacer(Modifier.height(48.dp))
                    Timer(prefs, project!!)
                }
            }

            IconButton(
                onClick = { project = null },
                modifier = Modifier.align(Alignment.TopStart)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        }
    }
}

@Composable
fun Projects(prefs: SharedPreferences, onOpen: (String) -> Unit) {
    var projekte by remember { mutableStateOf(prefs.getStringSet("projekte", emptySet()).orEmpty()) }
    var name by remember { mutableStateOf("") }
    var creating by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<String?>(null) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        if (creating) {
            TextField(value = name, onValueChange = { name = it}, label = {Text("Project name")}, singleLine = true)
            Button(
                onClick = {
                    name = name.trim()
                    if (name.isNotBlank()){
                        creating = false
                        projekte = projekte + name
                        name = ""
                        prefs.edit().putStringSet("projekte", projekte).apply()
                    }

                }
            ) { Text("Create") }
        } else {
            Button(
                onClick = {creating = true}
            ) { Text("New Project")}

            projekte.forEach {
                p -> Projectbutton(
                    p,
                    onOpen,
                {toDelete = p}
                )
            }
        }
    }

    toDelete?.let { p ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete project?") },
            text = { Text("Do you really want to delete \"$p\"?") },
            confirmButton = {
                TextButton(onClick = {
                    projekte = projekte - p
                    prefs.edit()
                        .putStringSet("projekte", projekte)
                        .remove("${p}_maschen")
                        .remove("${p}_reihen")
                        .remove("${p}_seconds")
                        .remove("${p}_started")
                        .apply()
                    toDelete = null
                }) { Text("Yes", color = Color.Red) }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text("No") }
            }
        )
    }
}
@Composable
fun Zaehler(prefs: SharedPreferences, project: String) {
    var maschen by remember { mutableIntStateOf(prefs.getInt("${project}_maschen", 0)) }
    var reihen by remember {mutableIntStateOf(prefs.getInt("${project}_reihen", 0))}

    LaunchedEffect(maschen, reihen) {
        prefs.edit()
            .putInt("${project}_maschen", maschen)
            .putInt("${project}_reihen", reihen)
            .apply()
    }
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("Stitches: $maschen", fontSize = 30.sp)
        Spacer(Modifier.height(20.dp))
        ZaehlerButtons(
            onPlus = { maschen++ },
            onMinus = { if (maschen > 0) maschen-- },
            onReset = { maschen = 0 }
        )

        Spacer(Modifier.height(24.dp))

        Text("Rows: $reihen", fontSize = 30.sp)
        Spacer(Modifier.height(20.dp))
        ZaehlerButtons(
            onPlus = { reihen++ },
            onMinus = { if (reihen > 0) reihen-- },
            onReset = { reihen = 0 }
        )
    }

}

@Composable
fun ZaehlerButtons(onPlus: () -> Unit, onMinus: () -> Unit, onReset: () -> Unit) {
    Row(
        modifier = Modifier
            .height(44.dp)
            .clip(RoundedCornerShape(32.dp))
    ) {
        Button(onClick = onPlus, shape = RectangleShape,
            modifier = Modifier.fillMaxHeight().width(90.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF90CAF9))
            ) {
            Text("+", fontSize = 28.sp)
        }
        VerticalDivider(color = Color.White)
        Button(onClick = onMinus, shape = RectangleShape,
            modifier = Modifier.fillMaxHeight().width(90.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF90CAF9))
            ) {
            Text("−", fontSize = 28.sp)
        }
        VerticalDivider(color = Color.White)
        Button(onClick = onReset, shape = RectangleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
            modifier = Modifier.fillMaxHeight().width(110.dp)) {
            Text("Reset", fontSize = 20.sp)
        }
    }
}

@Composable
fun Projectbutton(project: String, onOpen: (String) -> Unit, onTrash: (String) -> Unit) {
    Row(
        modifier = Modifier
            .padding(vertical = 4.dp)
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFFBBDEFB)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = {onOpen(project)},
            shape = RectangleShape,
            modifier = Modifier.fillMaxHeight(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF90CAF9),
                contentColor = Color.Black)
        ) { Text(project)}
        IconButton(onClick= {onTrash(project)}) {
            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
        }
    }
}

@Composable
fun Timer(prefs: SharedPreferences, project: String) {
    var seconds by remember { mutableIntStateOf(prefs.getInt("${project}_seconds", 0)) }
    var running by rememberSaveable { mutableStateOf(false)}
    var started by remember {mutableStateOf(prefs.getBoolean("${project}_started", false))}

    LaunchedEffect(seconds, started) {
        prefs.edit()
            .putInt("${project}_seconds", seconds)
            .putBoolean("${project}_started", started)
            .apply()
    }

    LaunchedEffect(running){
        while(running){
            delay(1000.milliseconds)
            seconds++
        }
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(DateUtils.formatElapsedTime(seconds.toLong()), fontSize = 40.sp)

        if (started) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(32.dp)
            ) {
                Button(
                    onClick = { running = !running},
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF90CAF9))
                ){
                    Text(if (running) "Stop" else "Continue")
                }

                Button(
                    onClick = {seconds = 0; running = false; started = false},
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)

                ){
                    Text("Reset")
                }
            }
        } else {
            Button(
                onClick = {running = true; started = true},
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF90CAF9))
            ) {
                Text("Start")
            }
        }
    }


}