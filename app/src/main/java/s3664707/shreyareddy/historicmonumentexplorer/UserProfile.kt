package s3664707.shreyareddy.historicmonumentexplorer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.firebase.database.FirebaseDatabase

@Composable
fun TravellerProfileScreen(
    email: String,
    onLogout: () -> Unit
) {
    var traveller by remember { mutableStateOf<TravellerDetails?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var reloadKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(email, reloadKey) {
        isLoading = true
        errorMessage = null
        traveller = null

        val safeEmailKey = email.trim().replace(".", ",")
        FirebaseDatabase.getInstance()
            .getReference("UsersData")
            .child(safeEmailKey)
            .get()
            .addOnSuccessListener { snapshot ->
                traveller = snapshot.getValue(TravellerDetails::class.java)
                if (traveller == null) {
                    errorMessage = "Profile not found."
                }
                isLoading = false
            }
            .addOnFailureListener {
                errorMessage = "Could not load your profile. Check your connection and try again."
                isLoading = false
            }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        color = Color(0xFFF7F4EE)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "My Profile",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(24.dp))

            when {
                isLoading -> CircularProgressIndicator()

                errorMessage != null -> {
                    Text(errorMessage!!, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(onClick = { reloadKey++ }) {
                        Text("Try again")
                    }
                }

                traveller != null -> {
                    val profile = traveller!!
                    val initials = profile.name
                        .trim()
                        .split(Regex("\\s+"))
                        .take(2)
                        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                        .joinToString("")
                        .ifBlank { "?" }

                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .background(Color(0xFFEAD8C4), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            initials,
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color(0xFFB85D3F),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        profile.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(profile.email, color = Color(0xFF77736B))

                    Spacer(Modifier.height(24.dp))

                    ProfileInfoRow("Date of birth", profile.dob)
                    ProfileInfoRow("Country", profile.country)
                    ProfileInfoRow("Travel preference", profile.preferredTravelType)

                    Spacer(Modifier.height(32.dp))

                    Button(
                        onClick = {
//                            FirebaseAuth.getInstance().signOut()
                            onLogout()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Log out")
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .background(Color.White, MaterialTheme.shapes.medium)
            .padding(16.dp)
    ) {
        Text(label, color = Color(0xFF77736B), style = MaterialTheme.typography.labelMedium)
        Spacer(Modifier.height(4.dp))
        Text(value.ifBlank { "Not provided" }, fontWeight = FontWeight.Medium)
    }
}