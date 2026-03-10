package com.example.geminiapi

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.geminiapi.ui.theme.GeminiAPITheme
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GeminiAPITheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    GeminiTestScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun GeminiTestScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var apiKey by remember { mutableStateOf("") }
    var urlInput by remember { mutableStateOf("") }
    var selectedPdfUri by remember { mutableStateOf<Uri?>(null) }
    var selectedPdfName by remember { mutableStateOf("") }
    var prompt by remember { mutableStateOf("Please provide a detailed summary of this content. Include the main topics, key points, and any important details.") }
    var response by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            selectedPdfUri = it
            selectedPdfName = it.lastPathSegment ?: "Selected PDF"
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Gemini API Test",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = apiKey,
            onValueChange = { apiKey = it },
            label = { Text("API Key") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        HorizontalDivider()

        Text(
            text = "Option 1: Test with URL",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = urlInput,
            onValueChange = { urlInput = it },
            label = { Text("Enter URL") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Button(
            onClick = {
                if (apiKey.isBlank()) {
                    errorMessage = "Please enter API key"
                    return@Button
                }
                if (urlInput.isBlank()) {
                    errorMessage = "Please enter a URL"
                    return@Button
                }
                errorMessage = ""
                isLoading = true
                response = ""

                scope.launch {
                    try {
                        val model = GenerativeModel(
                            modelName = "gemini-2.5-flash",
                            apiKey = apiKey
                        )
                        val result = model.generateContent(
                            content {
                                text("$prompt\n\nURL: $urlInput")
                            }
                        )
                        response = result.text ?: "No response"
                    } catch (e: Exception) {
                        errorMessage = "Error: ${e.message}"
                    } finally {
                        isLoading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            Text("Test URL")
        }

        HorizontalDivider()

        Text(
            text = "Option 2: Test with PDF",
            style = MaterialTheme.typography.titleMedium
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                enabled = !isLoading
            ) {
                Text("Pick PDF")
            }
            Text(
                text = if (selectedPdfName.isNotEmpty()) selectedPdfName else "No PDF selected",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Button(
            onClick = {
                if (apiKey.isBlank()) {
                    errorMessage = "Please enter API key"
                    return@Button
                }
                if (selectedPdfUri == null) {
                    errorMessage = "Please select a PDF"
                    return@Button
                }
                errorMessage = ""
                isLoading = true
                response = ""

                scope.launch {
                    try {
                        val inputStream = context.contentResolver.openInputStream(selectedPdfUri!!)
                        val pdfBytes = inputStream?.readBytes() ?: throw Exception("Could not read PDF")
                        inputStream.close()

                        val model = GenerativeModel(
                            modelName = "gemini-2.5-flash",
                            apiKey = apiKey
                        )
                        val result = model.generateContent(
                            content {
                                blob("application/pdf", pdfBytes)
                                text(prompt)
                            }
                        )
                        response = result.text ?: "No response"
                    } catch (e: Exception) {
                        errorMessage = "Error: ${e.message}"
                    } finally {
                        isLoading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            Text("Test PDF")
        }

        HorizontalDivider()

        OutlinedTextField(
            value = prompt,
            onValueChange = { prompt = it },
            label = { Text("Prompt") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )

        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (response.isNotEmpty()) {
            Text(
                text = "Response:",
                style = MaterialTheme.typography.titleMedium
            )
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = response,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
