package lk.prasad.kmd.blogfolio.v3.feature.home.legal

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Legal pages — Privacy Policy, Terms & Conditions, Disclaimer.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalScreen(
    pageType: LegalPageType,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(pageType.title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (pageType) {
                LegalPageType.PRIVACY -> PrivacyPolicyContent()
                LegalPageType.TERMS -> TermsContent()
                LegalPageType.DISCLAIMER -> DisclaimerContent()
            }
        }
    }
}

enum class LegalPageType(val title: String) {
    PRIVACY("Privacy Policy"),
    TERMS("Terms & Conditions"),
    DISCLAIMER("Disclaimer")
}

@Composable
private fun LegalHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun LegalBody(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun PrivacyPolicyContent() {
    Text(
        text = "Last updated: December 2025",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.outline
    )

    LegalHeading("1. Information We Collect")
    LegalBody("We collect minimal personal information necessary to provide our services. This includes your name and email address when you use the contact form, and anonymous usage data for analytics purposes.")

    LegalHeading("2. How We Use Your Information")
    LegalBody("Your information is used solely to respond to your inquiries and improve the quality of our content and services. We do not sell, trade, or share your personal information with third parties.")

    LegalHeading("3. Cookies and Local Storage")
    LegalBody("This app uses local storage to cache content for offline access and to remember your preferences (theme settings, bookmarks). No tracking cookies are used.")

    LegalHeading("4. Third-Party Services")
    LegalBody("This app may connect to external services including Notion (content source), Firebase (comments), and TMDB (cinema data). Each service has its own privacy policy.")

    LegalHeading("5. Data Security")
    LegalBody("We implement appropriate security measures to protect your data. Admin authentication uses encrypted session tokens and TOTP two-factor authentication.")

    LegalHeading("6. Contact")
    LegalBody("For privacy-related questions, please use the contact form within the app.")
}

@Composable
private fun TermsContent() {
    Text(
        text = "Last updated: December 2025",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.outline
    )

    LegalHeading("1. Acceptance of Terms")
    LegalBody("By accessing and using this application, you accept and agree to be bound by these terms and conditions.")

    LegalHeading("2. Content License")
    LegalBody("All content on this application is licensed under CC BY-NC-ND 4.0 unless otherwise stated. You may not use the content for commercial purposes, create derivative works, or redistribute it without permission.")

    LegalHeading("3. User Conduct")
    LegalBody("You agree to use this application only for lawful purposes. You must not attempt to gain unauthorized access to any part of the application or its related systems.")

    LegalHeading("4. Comments")
    LegalBody("Comments are moderated and must comply with community guidelines. We reserve the right to remove any content that is inappropriate, offensive, or violates these terms.")

    LegalHeading("5. Disclaimer of Warranties")
    LegalBody("This application is provided \"as is\" without warranties of any kind. We do not guarantee that the service will be uninterrupted, secure, or error-free.")

    LegalHeading("6. Limitation of Liability")
    LegalBody("In no event shall we be liable for any indirect, incidental, special, or consequential damages arising from the use of this application.")

    LegalHeading("7. Changes to Terms")
    LegalBody("We reserve the right to modify these terms at any time. Continued use of the application constitutes acceptance of the modified terms.")
}

@Composable
private fun DisclaimerContent() {
    Text(
        text = "Last updated: December 2025",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.outline
    )

    LegalHeading("General Disclaimer")
    LegalBody("The information provided on this application is for general informational and educational purposes only. While we strive to keep the information up to date and correct, we make no representations or warranties of any kind about the completeness, accuracy, or reliability of the content.")

    LegalHeading("AI-Assisted Content")
    LegalBody("Some content on this platform may be AI-assisted. Such content is clearly marked where applicable. AI-generated content should be verified independently for critical applications.")

    LegalHeading("External Links")
    LegalBody("This application may contain links to external websites. We have no control over the content of those sites and cannot accept responsibility for their content or privacy practices.")

    LegalHeading("Professional Advice")
    LegalBody("The content on this application does not constitute professional advice. For engineering, legal, financial, or medical decisions, please consult qualified professionals.")

    LegalHeading("Cinema Content")
    LegalBody("The Cinema Studio feature provides information about movies and TV shows via TMDB API. This data is for informational purposes only and does not provide access to copyrighted content.")
}
