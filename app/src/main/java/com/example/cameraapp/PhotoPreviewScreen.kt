package com.example.cameraapp

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import android.graphics.ImageDecoder

@Composable
fun PhotoPreviewScreen(
    photo: File,
    onRetake: () -> Unit,
    onEdit: () -> Unit
) {

    // nautrauka uzkrauna
    val bitmap = remember(photo) {
        ImageDecoder.decodeBitmap(
            ImageDecoder.createSource(photo)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Nuotraukos peržiūra",
            fontSize = 24.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Rodome padarytą nuotrauką
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Padaryta nuotrauka",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        } else {
            Text("Nepavyko užkrauti nuotraukos")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onEdit,
            enabled = bitmap != null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Redaguoti nuotrauką")
        }

        OutlinedButton(
            onClick = onRetake,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Fotografuoti iš naujo")
        }
    }
}