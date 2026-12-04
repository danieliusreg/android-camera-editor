package com.example.cameraapp

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.io.File

@Composable
fun CameraScreen(
    onBack: () -> Unit,
    onPhotoTaken: (File) -> Unit
) {
    //pasiekti androind sistema
    val context = LocalContext.current
    //stebi PROGRAMELES VEIKLA
    val lifecycleOwner = LocalLifecycleOwner.current

    // tikrina leiima
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // praso leidimo
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        hasPermission = it
    }

    if (!hasPermission) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Reikalingas kameros leidimas")

            Button(onClick = {
                permissionLauncher.launch(Manifest.permission.CAMERA)
            }) {
                Text("Suteikti leidimą")
            }

            TextButton(onClick = onBack) {
                Text("Grįžti")
            }
        }
        return
    }

    // kameros valdiklis
    val controller = remember {
        LifecycleCameraController(context).apply {
            setEnabledUseCases(CameraController.IMAGE_CAPTURE)
        }
    }

    // paleidzia sustabdo kamera
    DisposableEffect(lifecycleOwner, controller) {
        controller.bindToLifecycle(lifecycleOwner)

        onDispose {
            controller.unbind()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Kameros vaizdas
        AndroidView(
            factory = {
                PreviewView(it).apply {
                    this.controller = controller
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Fotografavimo mygtukas
        Button(
            onClick = {
                val file = File(
                    //vieta pavadinima
                    context.cacheDir,
                    "photo_${System.currentTimeMillis()}.jpg"
                )
                //kur irasyti
                val options =
                    ImageCapture.OutputFileOptions.Builder(file).build()

                controller.takePicture(
                    options,
                    ContextCompat.getMainExecutor(context),
                    object : ImageCapture.OnImageSavedCallback {

                        override fun onImageSaved(
                            output: ImageCapture.OutputFileResults
                        ) {
                            onPhotoTaken(file)
                        }

                        override fun onError(
                            exception: ImageCaptureException
                        ) {
                            Toast.makeText(
                                context,
                                "Fotografavimo klaida",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Fotografuoti")
        }

        // Priekinės ir galinės kameros perjungimas
        OutlinedButton(
            onClick = {
                val selector =
                    if (controller.cameraSelector ==
                        CameraSelector.DEFAULT_BACK_CAMERA
                    ) {
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    } else {
                        CameraSelector.DEFAULT_BACK_CAMERA
                    }

                if (controller.hasCamera(selector)) {
                    controller.cameraSelector = selector
                } else {
                    Toast.makeText(
                        context,
                        "Kamera nepasiekiama",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Perjungti kamerą")
        }

        TextButton(onClick = onBack) {
            Text("Grįžti")
        }
    }
}