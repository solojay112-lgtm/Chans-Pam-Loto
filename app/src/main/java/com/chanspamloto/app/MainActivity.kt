
package com.chanspamloto.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

data class TicketLine(
    val draw: String,
    val number: String,
    val amount: Long
)

data class LotteryResult(
    val draw: String,
    val number: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                ChansPamLotoApp(this)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChansPamLotoApp(context: Context) {

    val prefs = remember {
        context.getSharedPreferences(
            "chans_pam_loto",
            Context.MODE_PRIVATE
        )
    }

    var draws by remember {
        mutableStateOf(
            prefs.getString(
                "draws",
                "Chicago,New York,Florida,Georgia,Maryland,New Jersey"
            )!!.split(",").filter { it.isNotBlank() }
        )
    }

    var adminPin by remember {
        mutableStateOf(
            prefs.getString("admin_pin", "1234") ?: "1234"
        )
    }

    var selectedDraw by remember { mutableStateOf("Chicago") }
    var number by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var resultNumber by remember { mutableStateOf("") }

    var tickets by remember { mutableStateOf(listOf<TicketLine>()) }
    var results by remember { mutableStateOf(listOf<LotteryResult>()) }

    var message by remember {
        mutableStateOf("Byenveni nan CHANS PAM LOTO")
    }

    var showAdminLogin by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var newDraw by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }

    val total = tickets.sumOf { it.amount }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(
                                id = R.drawable.logo_app
                            ),
                            contentDescription = "Logo CHANS PAM LOTO",
                            modifier = Modifier.size(42.dp)
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Text(
                            "CHANS PAM LOTO",
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                actions = {
                    TextButton(onClick = {
                        showAdminLogin = true
                    }) {
                        Text("ADMIN")
                    }
                }
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            item {
                Text(
                    "Sistèm lavant bòlèt",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Text("Chwazi tiraj la")

                var expanded by remember { mutableStateOf(false) }

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedDraw,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tiraj") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        draws.forEach { draw ->
                            DropdownMenuItem(
                                text = { Text(draw) },
                                onClick = {
                                    selectedDraw = draw
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = number,
                    onValueChange = {
                        if (it.length <= 5 && it.all(Char::isDigit)) {
                            number = it
                        }
                    },
                    label = { Text("Nimewo (5 chif)") },
                    placeholder = { Text("Egzanp: 00125") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = amount,
                    onValueChange = {
                        if (it.all(Char::isDigit)) amount = it
                    },
                    label = { Text("Montan an HTG") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Button(
                    onClick = {
                        val value = amount.toLongOrNull()

                        if (number.length != 5) {
                            message = "Nimewo a dwe gen 5 chif."
                        } else if (value == null || value <= 0) {
                            message = "Antre yon montan ki valab."
                        } else {
                            tickets = tickets + TicketLine(
                                selectedDraw,
                                number,
                                value
                            )
                            number = ""
                            amount = ""
                            message = "Nimewo a ajoute avèk siksè."
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("AJOUTE SOU TIKÈ")
                }
            }

            item {
                HorizontalDivider()

                Text(
                    "VANT JODI A",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Total: $total HTG",
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            items(tickets) { ticket ->
                ListItem(
                    headlineContent = {
                        Text("${ticket.draw} - ${ticket.number}")
                    },
                    supportingContent = {
                        Text("${ticket.amount} HTG")
                    }
                )
            }

            item {
                HorizontalDivider()

                Text(
                    "REZILTA TIRAJ YO",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                OutlinedTextField(
                    value = resultNumber,
                    onValueChange = {
                        if (it.length <= 5 && it.all(Char::isDigit)) {
                            resultNumber = it
                        }
                    },
                    label = { Text("Nimewo rezilta (5 chif)") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Button(
                    onClick = {
                        if (resultNumber.length == 5) {
                            results = results + LotteryResult(
                                selectedDraw,
                                resultNumber
                            )
                            resultNumber = ""
                            message = "Rezilta a anrejistre."
                        } else {
                            message = "Rezilta a dwe gen 5 chif."
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("ANREJISTRE REZILTA")
                }
            }

            items(results) { result ->
                ListItem(
                    headlineContent = { Text(result.draw) },
                    supportingContent = {
                        Text("Rezilta: ${result.number}")
                    }
                )
            }

            item {
                Text(
                    message,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            item {
                OutlinedButton(
                    onClick = {
                        message =
                            "Mizajou otomatik poko konekte ak yon sous rezilta."
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("VERIFYE REZILTA OTOMATIK")
                }
            }
        }
    }

    if (showAdminLogin) {
        AlertDialog(
            onDismissRequest = {
                showAdminLogin = false
                pinInput = ""
            },
            title = { Text("Antre nan administrasyon") },
            text = {
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { pinInput = it },
                    label = { Text("Kòd PIN") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (pinInput == adminPin) {
                        showAdminLogin = false
                        showSettings = true
                    } else {
                        message = "PIN lan pa kòrèk."
                    }
                    pinInput = ""
                }) {
                    Text("ANTRE")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showAdminLogin = false
                    pinInput = ""
                }) {
                    Text("ANILE")
                }
            }
        )
    }

    if (showSettings) {
        AlertDialog(
            onDismissRequest = { showSettings = false },
            title = { Text("Paramèt administratè") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Ajoute yon tiraj")

                    OutlinedTextField(
                        value = newDraw,
                        onValueChange = { newDraw = it },
                        label = { Text("Non tiraj la") }
                    )

                    Button(onClick = {
                        val name = newDraw.trim()

                        if (name.isNotEmpty() &&
                            !draws.any { it.equals(name, true) }
                        ) {
                            draws = draws + name
                            prefs.edit()
                                .putString(
                                    "draws",
                                    draws.joinToString(",")
                                )
                                .apply()
                            newDraw = ""
                        }
                    }) {
                        Text("AJOUTE TIRAJ")
                    }

                    Text("Tiraj ki disponib")

                    draws.forEach { draw ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(draw)

                            TextButton(onClick = {
                                draws = draws - draw

                                prefs.edit()
                                    .putString(
                                        "draws",
                                        draws.joinToString(",")
                                    )
                                    .apply()

                                if (selectedDraw == draw && draws.isNotEmpty()) {
                                    selectedDraw = draws.first()
                                }
                            }) {
                                Text("Retire")
                            }
                        }
                    }

                    HorizontalDivider()

                    Text("Chanje PIN administratè")

                    OutlinedTextField(
                        value = newPin,
                        onValueChange = {
                            if (it.length <= 8 && it.all(Char::isDigit)) {
                                newPin = it
                            }
                        },
                        label = { Text("Nouvo PIN") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        )
                    )

                    Button(onClick = {
                        if (newPin.length >= 4) {
                            adminPin = newPin

                            prefs.edit()
                                .putString("admin_pin", adminPin)
                                .apply()

                            newPin = ""
                            message = "PIN administratè a chanje."
                        }
                    }) {
                        Text("ANREJISTRE NOUVO PIN")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showSettings = false
                }) {
                    Text("FÈMEN")
                }
            }
        )
    }
}
