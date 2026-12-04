package com.example.cameraapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cameraapp.ui.theme.CameraAppTheme
import androidx.compose.ui.tooling.preview.Preview
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CameraAppTheme {

                var screen by remember {
                    mutableStateOf("home")
                }

                var photo by remember {
                    mutableStateOf<File?>(null)
                }

                when (screen) {

                    "home" -> HomeScreen(
                        onOpenCamera = {
                            screen = "camera"
                        },
                        onOpenHistory = {
                            screen = "history"
                        }
                    )

                    "camera" -> CameraScreen(
                        onBack = {
                            screen = "home"
                        },
                        onPhotoTaken = {
                            photo = it
                            screen = "preview"
                        }
                    )

                    "preview" -> photo?.let {
                        PhotoPreviewScreen(
                            photo = it,
                            onRetake = {
                                screen = "camera"
                            },
                            onEdit = {
                                screen = "editor"
                            }
                        )
                    }

                    "editor" -> EditorScreen(
                        photo = photo,
                        onBack = {
                            screen = "preview"
                        }
                    )

                    "history" -> HistoryScreen(
                        onBack = {
                            screen = "home"
                        }
                    )
                }
            }
        }
    }
}

// Pagrindinis ekranas
@Composable
fun HomeScreen(
    onOpenCamera: () -> Unit = {},
    onOpenHistory: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Camera App",
            fontSize = 32.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Fotografuok ir redaguok nuotraukas",
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onOpenCamera,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Atidaryti kamerą")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onOpenHistory,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Nuotraukų istorija")
        }
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    CameraAppTheme {
        HomeScreen()
    }
}