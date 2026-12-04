package lk.prasad.kmd.blogfolio.v3.feature.home.resume

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Resume / CV screen — formatted display of Prasad Madhuranga's credentials.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumeScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Resume") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* TODO: Download PDF */ }) {
                        Icon(Icons.Default.Download, contentDescription = "Download PDF")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Prasad Madhuranga",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Mechatronics Engineering Undergraduate",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    ResumeContactInfo()
                }
            }

            // Summary
            ResumeSection(title = "Summary") {
                Text(
                    text = "Mechatronics Engineering Undergraduate with a passion for software development, embedded systems, and intelligent automation. Experienced in full-stack development, IoT, and robotics.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            // Education
            ResumeSection(title = "Education") {
                ResumeTimelineItem(
                    title = "B.Sc. in Mechatronics Engineering",
                    subtitle = "University of Peradeniya",
                    date = "2022 — Present",
                    description = "Focused on robotics, control systems, embedded systems, and software engineering."
                )
            }

            // Skills
            ResumeSection(title = "Technical Skills") {
                SkillCategory(
                    category = "Languages",
                    skills = listOf("Kotlin", "TypeScript", "Python", "C/C++", "JavaScript")
                )
                SkillCategory(
                    category = "Mobile",
                    skills = listOf("Android (Kotlin)", "Jetpack Compose", "Material You")
                )
                SkillCategory(
                    category = "Web",
                    skills = listOf("Next.js", "React", "Node.js", "Tailwind CSS")
                )
                SkillCategory(
                    category = "Embedded",
                    skills = listOf("ESP32", "Arduino", "Raspberry Pi", "STM32")
                )
                SkillCategory(
                    category = "Tools",
                    skills = listOf("Git", "Docker", "Firebase", "Notion API", "Linux")
                )
            }

            // Projects
            ResumeSection(title = "Key Projects") {
                ResumeTimelineItem(
                    title = "PM-Web V3 — DesktopOS Portfolio",
                    subtitle = "Next.js 16, Notion CMS, Firebase",
                    date = "2025",
                    description = "Personal engineering portfolio presented as an interactive desktop workspace with Material 3 design, Notion-powered CMS, and admin tools."
                )
                ResumeTimelineItem(
                    title = "PM-Mobile — Android App",
                    subtitle = "Kotlin, Jetpack Compose, Material You",
                    date = "2025",
                    description = "Native Android companion app with offline-first architecture, Room caching, and full feature parity with the web version."
                )
                ResumeTimelineItem(
                    title = "Smart Home Automation",
                    subtitle = "ESP32, MQTT, Custom App",
                    date = "2024",
                    description = "IoT-based home automation system with sensor integration, MQTT communication, and mobile control interface."
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun ResumeContactInfo() {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Kandy, Sri Lanka", style = MaterialTheme.typography.bodyMedium)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("prasad@kmd.lk", style = MaterialTheme.typography.bodyMedium)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("github.com/prasad-kmd", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ResumeSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun ResumeTimelineItem(
    title: String,
    subtitle: String,
    date: String,
    description: String
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = date,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.outline
            )
        }
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun SkillCategory(category: String, skills: List<String>) {
    Column {
        Text(
            text = category,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = skills.joinToString(" · "),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
