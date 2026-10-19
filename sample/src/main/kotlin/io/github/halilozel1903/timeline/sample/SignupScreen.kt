package io.github.halilozel1903.timeline.sample

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.timeline.Stepper
import io.github.halilozel1903.timeline.TimelineDefaults
import io.github.halilozel1903.timeline.TimelineIndicator

/** A demo signup flow: a numbered stepper above the current step's form. Nothing is sent anywhere. */
@Composable
fun SignupScreen(wide: Boolean, animate: Boolean) {
    var step by rememberSaveable { mutableIntStateOf(2) }
    var completed by rememberSaveable { mutableStateOf(false) }
    var interests by rememberSaveable(
        stateSaver = listSaver<Set<String>, String>(save = { it.toList() }, restore = { it.toSet() }),
    ) { mutableStateOf(DemoSignup.initialInterests) }
    val steps = DemoSignup.steps

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .widthIn(max = if (wide) 720.dp else 600.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            Text("Create account", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Demo signup flow · nothing is sent",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                Stepper(
                    steps = steps,
                    currentStep = step,
                    completed = completed,
                    pulse = animate,
                    connector = TimelineDefaults.connector(thickness = 3.dp),
                    onStepClick = { index -> if (index < step || completed) { step = index; completed = false } },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp, horizontal = 4.dp),
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                if (completed) "All steps done" else "Step ${step + 1} of ${steps.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            AnimatedContent(
                targetState = if (completed) steps.size else step,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "stepContent",
            ) { shown ->
                Column(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                    when (shown) {
                        0 -> AccountStep()
                        1 -> ProfileStep()
                        2 -> InterestsStep(interests) { interest ->
                            interests = if (interest in interests) interests - interest else interests + interest
                        }
                        3 -> ReviewStep(interests)
                        else -> DoneStep()
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { if (completed) completed = false else step = (step - 1).coerceAtLeast(0) },
                    enabled = completed || step > 0,
                    modifier = Modifier.weight(1f),
                ) { Text("Back") }
                Button(
                    onClick = { if (step == steps.lastIndex) completed = true else step += 1 },
                    enabled = !completed,
                    modifier = Modifier.weight(1f),
                ) { Text(if (step == steps.lastIndex) "Create account" else "Next") }
            }
            Spacer(Modifier.height(28.dp))
            HorizontalDivider()
            Spacer(Modifier.height(20.dp))
            Text("More stepper styles", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))
            Caption("Icons, dashed track and an error")
            Stepper(
                steps = listOf("Upload", "Verify", "Publish"),
                currentStep = 1,
                errorSteps = setOf(1),
                indicator = { index ->
                    TimelineIndicator.Icon(listOf(DemoIcons.Upload, DemoIcons.Shield, DemoIcons.Globe)[index])
                },
                connector = TimelineDefaults.dashedConnector(thickness = 2.dp, pendingOnly = false),
                pulse = animate,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(20.dp))
            Caption("Dots and a gradient track")
            Stepper(
                steps = listOf("Cart", "Address", "Shipping", "Payment", "Done"),
                currentStep = 3,
                indicator = { TimelineIndicator.Dot },
                indicatorSize = 24.dp,
                connector = TimelineDefaults.gradientConnector(
                    listOf(MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.primary),
                    thickness = 4.dp,
                ),
                pulse = animate,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun Caption(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 10.dp),
    )
}

@Composable
private fun StepTitle(title: String, subtitle: String) {
    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(12.dp))
}

@Composable
private fun AccountStep() {
    var email by rememberSaveable { mutableStateOf("alex@example.com") }
    var password by rememberSaveable { mutableStateOf("demo-password") }
    StepTitle("Your account", "Sign in details for the demo")
    OutlinedTextField(email, { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
    Spacer(Modifier.height(8.dp))
    OutlinedTextField(
        password,
        { password = it },
        label = { Text("Password") },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ProfileStep() {
    var name by rememberSaveable { mutableStateOf("Alex Demo") }
    var handle by rememberSaveable { mutableStateOf("alexdemo") }
    StepTitle("Profile", "How others see you")
    OutlinedTextField(name, { name = it }, label = { Text("Display name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
    Spacer(Modifier.height(8.dp))
    OutlinedTextField(handle, { handle = it }, label = { Text("Username") }, singleLine = true, modifier = Modifier.fillMaxWidth())
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InterestsStep(selected: Set<String>, onToggle: (String) -> Unit) {
    StepTitle("Interests", "Pick a few topics for your feed")
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DemoSignup.interests.forEach { interest ->
            FilterChip(
                selected = interest in selected,
                onClick = { onToggle(interest) },
                label = { Text(interest) },
            )
        }
    }
}

@Composable
private fun ReviewStep(interests: Set<String>) {
    StepTitle("Review", "Check everything before creating the account")
    ReviewRow("Email", "alex@example.com")
    ReviewRow("Name", "Alex Demo")
    ReviewRow("Interests", interests.sorted().joinToString())
}

@Composable
private fun ReviewRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.35f))
        Text(value, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(0.65f))
    }
}

@Composable
private fun DoneStep() {
    StepTitle("Account created", "This is a demo, so nothing was sent. Tap Back to change something.")
}
