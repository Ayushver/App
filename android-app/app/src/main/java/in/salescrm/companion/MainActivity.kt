package in.salescrm.companion

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF172033)
private val Muted = Color(0xFF697586)
private val Blue = Color(0xFF2563EB)
private val Canvas = Color(0xFFF4F6FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Blue,
                    background = Canvas,
                    surface = Color.White
                )
            ) {
                SalesCrmApp()
            }
        }
    }
}

private data class Lead(
    val id: Int,
    val name: String,
    val phone: String,
    val company: String,
    val status: String = "New",
    val followUp: String = ""
)

@Composable
private fun SalesCrmApp() {
    var role by remember { mutableStateOf<String?>(null) }
    var tab by remember { mutableStateOf("Overview") }
    var leads by remember {
        mutableStateOf(
            listOf(
                Lead(1, "Rahul Sharma", "9876543210", "Sharma Traders"),
                Lead(2, "Priya Verma", "9876501234", "Verma Enterprises"),
                Lead(3, "Amit Gupta", "9811122233", "Gupta Stores")
            )
        )
    }
    var followUps by remember { mutableStateOf(listOf<Lead>()) }
    var selectedLead by remember { mutableStateOf<Lead?>(null) }
    var message by remember { mutableStateOf("") }

    if (role == null) {
        LoginScreen(
            onSelect = {
                role = it
                tab = "Overview"
            }
        )
    } else {
        Column(
            modifier = Modifier.fillMaxSize().background(Canvas)
        ) {
            Header(role = role!!, onLogout = { role = null })
            if (role == "Salesman") {
                NavigationBar(containerColor = Color.White) {
                    listOf("Overview", "Leads", "Follow-ups").forEach { item ->
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = { tab = item },
                            icon = {},
                            label = { Text(item, fontSize = 11.sp) }
                        )
                    }
                }
            }
            when {
                role == "Admin" -> AdminDashboard()
                selectedLead != null -> LeadDetails(
                    lead = selectedLead!!,
                    onBack = { selectedLead = null },
                    onCall = { callNumber(selectedLead!!.phone) },
                    onWhatsApp = { openWhatsApp(selectedLead!!.phone) }
                )
                tab == "Leads" -> LeadsScreen(
                    leads = leads,
                    onSelect = { selectedLead = it },
                    onCall = { callNumber(it.phone) }
                )
                tab == "Follow-ups" -> FollowUpsScreen(followUps)
                else -> SalesmanOverview(
                    leadCount = leads.size,
                    followUpCount = followUps.size,
                    leads = leads,
                    onOpenLeads = { tab = "Leads" },
                    onSelectLead = { selectedLead = it }
                )
            }
            if (message.isNotBlank()) {
                Text(
                    message,
                    modifier = Modifier.fillMaxWidth().background(Color(0xFFE7F5EC)).padding(12.dp),
                    color = Color(0xFF176B3A),
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun LoginScreen(onSelect: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Canvas).padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Sales CRM", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("Your team's sales workspace", color = Muted, modifier = Modifier.padding(top = 6.dp, bottom = 28.dp))
        Text("Choose workspace", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Ink)
        Spacer(Modifier.height(14.dp))
        ActionCard("Admin", "Team activity and sales reports", "Open admin dashboard") { onSelect("Admin") }
        Spacer(Modifier.height(12.dp))
        ActionCard("Salesman", "Assigned leads, calls and follow-ups", "Open sales workspace") { onSelect("Salesman") }
        Spacer(Modifier.height(22.dp))
        Text("Preview mode · Demo data only", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun Header(role: String, onLogout: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("Sales CRM", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text("$role workspace", fontSize = 12.sp, color = Muted)
        }
        Text("Switch", color = Blue, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clickable { onLogout() }.padding(8.dp))
    }
}

@Composable
private fun AdminDashboard() {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Text("Team overview", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Sales team", "8", Modifier.weight(1f))
                MetricCard("Active today", "6", Modifier.weight(1f))
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Team activity", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                    Spacer(Modifier.height(12.dp))
                    listOf("Rohit · Active 5 min ago", "Neha · Active 18 min ago", "Karan · Active 42 min ago").forEach {
                        Text(it, color = Muted, modifier = Modifier.padding(vertical = 7.dp), fontSize = 14.sp)
                    }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Sales report", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                    Spacer(Modifier.height(12.dp))
                    Text("Today's calls                         46", color = Muted)
                    Text("Follow-ups completed          19", color = Muted, modifier = Modifier.padding(top = 10.dp))
                    Text("Conversions                              7", color = Muted, modifier = Modifier.padding(top = 10.dp))
                }
            }
        }
        item { Text("Lead details are kept in the sales workspace, not shown on this admin overview.", color = Muted, fontSize = 12.sp) }
    }
}

@Composable
private fun SalesmanOverview(
    leadCount: Int,
    followUpCount: Int,
    leads: List<Lead>,
    onOpenLeads: () -> Unit,
    onSelectLead: (Lead) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Text("Good day!", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink) }
        item { Text("Here is your work summary.", color = Muted) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Assigned leads", leadCount.toString(), Modifier.weight(1f))
                MetricCard("Follow-ups", followUpCount.toString(), Modifier.weight(1f))
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Assigned leads", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Ink, modifier = Modifier.weight(1f))
                Text("View all", color = Blue, modifier = Modifier.clickable { onOpenLeads() }.padding(6.dp))
            }
        }
        items(leads.take(3)) { lead ->
            LeadCard(lead, onClick = { onSelectLead(lead) })
        }
    }
}

@Composable
private fun LeadsScreen(leads: List<Lead>, onSelect: (Lead) -> Unit, onCall: (Lead) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Assigned leads", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink) }
        if (leads.isEmpty()) item { EmptyState("No assigned leads", "New leads assigned to you will appear here.") }
        items(leads) { lead ->
            LeadCard(lead, onClick = { onSelect(lead) }, trailing = {
                Text("Call", color = Blue, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onCall(lead) }.padding(8.dp))
            })
        }
    }
}

@Composable
private fun LeadDetails(lead: Lead, onBack: () -> Unit, onCall: () -> Unit, onWhatsApp: () -> Unit) {
    var outcome by remember { mutableStateOf("Answered") }
    var category by remember { mutableStateOf("Lead") }
    var interval by remember { mutableStateOf("3 days") }
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Text("← Back", color = Blue, modifier = Modifier.clickable { onBack() }.padding(bottom = 16.dp))
        Text(lead.name, fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text(lead.company, color = Muted)
        Text(lead.phone, color = Muted, modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onCall, modifier = Modifier.weight(1f)) { Text("Call") }
            OutlinedButton(onClick = onWhatsApp, modifier = Modifier.weight(1f)) { Text("WhatsApp") }
        }
        Spacer(Modifier.height(20.dp))
        Text("Call result", fontWeight = FontWeight.SemiBold, color = Ink)
        ChoiceRow(listOf("Answered", "Not answered", "Busy"), outcome) { outcome = it }
        Text("Lead category", fontWeight = FontWeight.SemiBold, color = Ink, modifier = Modifier.padding(top = 14.dp))
        ChoiceRow(listOf("Lead", "Hot", "Cold"), category) { category = it }
        Text("Next follow-up", fontWeight = FontWeight.SemiBold, color = Ink, modifier = Modifier.padding(top = 14.dp))
        ChoiceRow(listOf("3 days", "5 days", "7 days", "10 days", "30 days"), interval) { interval = it }
        Text("Demo only: saving and live syncing will be connected to the CRM backend in a later step.", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 16.dp))
    }
}

@Composable
private fun ChoiceRow(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        options.chunked(3).forEach { group ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                group.forEach { option ->
                    FilterChip(
                        selected = selected == option,
                        onClick = { onSelect(option) },
                        label = { Text(option, fontSize = 11.sp) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FollowUpsScreen(followUps: List<Lead>) {
    LazyColumn(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Follow-ups", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink) }
        if (followUps.isEmpty()) item { EmptyState("No follow-ups yet", "Scheduled follow-ups will appear here.") }
        items(followUps) { LeadCard(it, onClick = {}) }
    }
}

@Composable
private fun LeadCard(lead: Lead, onClick: () -> Unit, trailing: @Composable (() -> Unit)? = null) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(lead.name, fontWeight = FontWeight.SemiBold, color = Ink)
                Text(lead.company, color = Muted, fontSize = 12.sp)
                Text(lead.phone, color = Muted, fontSize = 12.sp)
            }
            trailing?.invoke()
        }
    }
}

@Composable
private fun MetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = Muted, fontSize = 12.sp)
            Text(value, color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 5.dp))
        }
    }
}

@Composable
private fun ActionCard(title: String, description: String, action: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text(description, color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
            Text(action, color = Blue, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 14.dp))
        }
    }
}

@Composable
private fun EmptyState(title: String, description: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, fontWeight = FontWeight.SemiBold, color = Ink)
            Text(description, color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 5.dp))
        }
    }
}

@Composable
private fun callNumber(number: String) {
    val context = LocalContext.current
    LaunchedEffect(number) {
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
    }
}

@Composable
private fun openWhatsApp(number: String) {
    val context = LocalContext.current
    LaunchedEffect(number) {
        val clean = number.filter { it.isDigit() }
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/91$clean")))
    }
}
