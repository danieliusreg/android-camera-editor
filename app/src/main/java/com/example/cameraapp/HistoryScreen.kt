package com.example.cameraapp

import android.net.Uri
import android.graphics.BitmapFactory
import android.provider.MediaStore
import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.cameraapp.ui.theme.CameraAppTheme

@Composable
fun HistoryScreen(onBack: () -> Unit) {

    val context = LocalContext.current

    // uzkrauna nuotraukas
    val photos = remember {
        loadPhotos(context)
    }

    // mekgstamos
    val preferences = remember {
        context.getSharedPreferences(
            "favorites",
            Context.MODE_PRIVATE
        )
    }

    var favorites by remember {
        mutableStateOf(
            preferences.getStringSet(
                "photos",
                emptySet()
            )?.toSet() ?: emptySet()
        )
    }

    var onlyFavorites by remember {
        mutableStateOf(false)
    }

    // filtravimas
    val visiblePhotos = if (onlyFavorites) {
        photos.filter {
            it.toString() in favorites
        }
    } else {
        photos
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("Nuotraukų istorija", fontSize = 24.sp)

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !onlyFavorites,
                onClick = { onlyFavorites = false },
                label = { Text("Visos") }
            )

            FilterChip(
                selected = onlyFavorites,
                onClick = { onlyFavorites = true },
                label = { Text("Mėgstamos") }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (visiblePhotos.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("Nuotraukų nėra")
            }
        } else {
            // Nuotraukų tinklelis
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(visiblePhotos, key = { it.toString() }) { uri ->

                    val bitmap = remember(uri) {
                        runCatching {
                            context.contentResolver
                                .openInputStream(uri)
                                ?.use {
                                    BitmapFactory.decodeStream(it)
                                }
                        }.getOrNull()
                    }

                    Card {
                        Column {
                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "Nuotrauka",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(150.dp)
                                )
                            }

                            // migtukas megstmu
                            TextButton(
                                onClick = {
                                    val id = uri.toString()

                                    favorites =
                                        if (id in favorites) {
                                            favorites - id
                                        } else {
                                            favorites + id
                                        }

                                    preferences.edit()
                                        .putStringSet("photos", favorites)
                                        .apply()
                                },
                                modifier = Modifier.align(
                                    Alignment.End
                                )
                            ) {
                                Text(
                                    text = if (
                                        uri.toString() in favorites
                                    ) "♥" else "♡",
                                    color = if (
                                        uri.toString() in favorites
                                    ) Color.Red else Color.Gray,
                                    fontSize = 26.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Grįžti")
        }
    }
}

// Surandame mūsų programėlėje išsaugotas nuotraukas
fun loadPhotos(context: Context): List<Uri> {

    //sarasas
    val photos = mutableListOf<Uri>()

    //iesko
    val collection =
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI

    val projection = arrayOf(
        MediaStore.Images.Media._ID
    )

    //kur
    val selection =
        "${MediaStore.Images.Media.RELATIVE_PATH} = ?"

    val selectionArgs = arrayOf(
        "Pictures/CameraApp/"
    )


    //atlieka paieska
    context.contentResolver.query(
        collection,
        projection,
        selection,
        selectionArgs,
        "${MediaStore.Images.Media.DATE_ADDED} DESC"
    )?.use { cursor ->

        val idColumn = cursor.getColumnIndexOrThrow(
            MediaStore.Images.Media._ID
        )

        //surenka nuoradas nuotrauku
        while (cursor.moveToNext()) {
            val id = cursor.getLong(idColumn)

            photos.add(
                Uri.withAppendedPath(
                    collection,
                    id.toString()
                )
            )
        }
    }

    return photos
}

// Ekrano peržiūra
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HistoryScreenPreview() {
    CameraAppTheme {
        HistoryScreen(onBack = {})
    }
}