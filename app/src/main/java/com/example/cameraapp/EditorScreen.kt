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
import androidx.compose.ui.tooling.preview.Preview
import com.example.cameraapp.ui.theme.CameraAppTheme
import java.io.File
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.text.font.FontWeight
import kotlin.math.roundToInt
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.border
import android.content.ContentValues
import android.graphics.Bitmap
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import android.content.Intent
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import androidx.core.content.FileProvider
import android.graphics.ImageDecoder


// Vienos nupieštos linijos duomenys
data class DrawingLine(
    val points: List<Offset>,
    val color: Color,
    val width: Float
)


@Composable
fun EditorScreen(
    photo: File?,
    onBack: () -> Unit
) {

    // nustatymai
    val context = LocalContext.current
    //leidzia vygdyti uzduotis
    val coroutineScope = rememberCoroutineScope()
    //issaugo pakeitimus
    val graphicsLayer = rememberGraphicsLayer()

    // Remelis
    var showFrameSettings by remember { mutableStateOf(false) }
    var showFrame by remember { mutableStateOf(false) }
    var frameSize by remember { mutableStateOf(200f) }
    var frameWidth by remember { mutableStateOf(5f) }
    var frameColor by remember { mutableStateOf(Color.White) }
    var framePosition by remember { mutableStateOf(Offset(10f, 10f)) }

    // Objektai
    var showObjects by remember { mutableStateOf(false) }
    var selectedObject by remember { mutableStateOf<Int?>(null) }
    var objectSize by remember { mutableStateOf(120f) }
    var objectPosition by remember { mutableStateOf(Offset(50f, 50f)) }
    var objectColor by remember { mutableStateOf<Color?>(null) }

    // tekstas
    var showTextSettings by remember { mutableStateOf(false) }
    var greetingText by remember { mutableStateOf("") }
    var textSize by remember { mutableStateOf(24f) }
    var textColor by remember { mutableStateOf(Color.White) }
    var textPosition by remember { mutableStateOf(Offset(20f, 20f)) }

    // piesti
    var isDrawing by remember { mutableStateOf(false) }
    var showColors by remember { mutableStateOf(false) }

    var selectedColor by remember {
        mutableStateOf(Color.Red)
    }

    var strokeWidth by remember {
        mutableStateOf(8f)
    }

    // linijos
    val lines = remember {
        mutableStateListOf<DrawingLine>()
    }

    val redoLines = remember {
        mutableStateListOf<DrawingLine>()
    }

    var currentPoints by remember {
        mutableStateOf<List<Offset>>(emptyList())
    }



    // filtras
    var filter by remember {
        mutableStateOf("Originalas")
    }

    // meniu
    var showFilters by remember {
        mutableStateOf(false)
    }




    // filtraii
    val colorFilter = when (filter) {
        "Juodai baltas" -> ColorFilter.colorMatrix(
            ColorMatrix().apply {
                setToSaturation(0f)
            }
        )

        "Sepia" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.393f, 0.769f, 0.189f, 0f, 0f,
                    0.349f, 0.686f, 0.168f, 0f, 0f,
                    0.272f, 0.534f, 0.131f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )

        else -> null
    }

    // nuotrauka
    val bitmap = remember(photo) {
        photo?.let {
            ImageDecoder.decodeBitmap(
                ImageDecoder.createSource(it)
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("Redagavimas", fontSize = 24.sp)

        Spacer(modifier = Modifier.height(16.dp))

        // Redaguojama nuotrauka
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            if (bitmap != null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            //dydis
                            .aspectRatio(
                                bitmap.width.toFloat() / bitmap.height
                            )
                            //nukerpa
                            .clipToBounds()
                            //leidzia valdyti
                            .drawWithContent {
                                graphicsLayer.record {
                                    this@drawWithContent.drawContent()
                                }
                                drawLayer(graphicsLayer)
                            }
                    ) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Redaguojama nuotrauka",
                            contentScale = ContentScale.Fit,
                            colorFilter = colorFilter,
                            modifier = Modifier.fillMaxSize()
                        )

                        // sluoksnis piesti
                        Canvas(
                            modifier = Modifier
                                .matchParentSize()
                                .pointerInput(
                                    isDrawing,
                                    selectedColor,
                                    strokeWidth
                                ) {
                                    if (isDrawing) {
                                        detectDragGestures(
                                            onDragStart = {
                                                currentPoints = listOf(it)
                                            },
                                            onDragEnd = {
                                                lines.add(
                                                    DrawingLine(
                                                        currentPoints,
                                                        selectedColor,
                                                        strokeWidth
                                                    )
                                                )
                                                redoLines.clear()
                                                currentPoints = emptyList()
                                            },
                                            onDragCancel = {
                                                currentPoints = emptyList()
                                            },
                                            onDrag = { change, _ ->
                                                change.consume()
                                                currentPoints =
                                                    currentPoints + change.position
                                            }
                                        )
                                    }
                                }
                        ) {
                            // rodomos linijos
                            val allLines = lines + DrawingLine(
                                currentPoints,
                                selectedColor,
                                strokeWidth
                            )

                            allLines.forEach { line ->
                                if (line.points.isNotEmpty()) {
                                    val path = Path()

                                    path.moveTo(
                                        line.points.first().x,
                                        line.points.first().y
                                    )

                                    line.points.drop(1).forEach { point ->
                                        path.lineTo(point.x, point.y)
                                    }

                                    drawPath(
                                        path = path,
                                        color = line.color,
                                        style = Stroke(
                                            width = line.width,
                                            cap = StrokeCap.Round
                                        )
                                    )
                                }
                            }
                        }

                        // remelis
                        if (showFrame) {
                            Box(
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            framePosition.x.roundToInt(),
                                            framePosition.y.roundToInt()
                                        )
                                    }
                                    .size(frameSize.dp)
                                    .border(frameWidth.dp, frameColor)
                                    .pointerInput(isDrawing) {
                                        if (!isDrawing) {
                                            detectDragGestures { change, dragAmount ->
                                                change.consume()
                                                framePosition += dragAmount
                                            }
                                        }
                                    }
                            )
                        }

                        // objektai
                        selectedObject?.let { objectId ->
                            Image(
                                painter = painterResource(id = objectId),
                                contentDescription = "Pasirinktas objektas",
                                colorFilter = objectColor?.let {
                                    ColorFilter.tint(it)
                                },
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            objectPosition.x.roundToInt(),
                                            objectPosition.y.roundToInt()
                                        )
                                    }
                                    .size(objectSize.dp)
                                    .pointerInput(isDrawing) {
                                        if (!isDrawing) {
                                            detectDragGestures { change, dragAmount ->
                                                change.consume()
                                                objectPosition += dragAmount
                                            }
                                        }
                                    }
                            )
                        }

                        // tekstas
                        if (greetingText.isNotEmpty()) {
                            Text(
                                text = greetingText,
                                color = textColor,
                                fontSize = textSize.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            textPosition.x.roundToInt(),
                                            textPosition.y.roundToInt()
                                        )
                                    }
                                    .pointerInput(isDrawing) {
                                        if (!isDrawing) {
                                            detectDragGestures { change, dragAmount ->
                                                change.consume()
                                                textPosition += dragAmount
                                            }
                                        }
                                    }
                            )
                        }

                    }
                }
            } else {
                Box(contentAlignment = Alignment.Center) {
                    Text("Nuotrauka")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Redagavimo įrankiai
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            OutlinedButton(
                onClick = {
                    isDrawing = !isDrawing
                }
            ) {
                Text(if (isDrawing) "Baigti" else "Piešti")
            }

            OutlinedButton(onClick = {
                showTextSettings = !showTextSettings
                isDrawing = false
            }) {
                Text("Tekstas")
            }

            OutlinedButton(onClick = {
                showObjects = !showObjects
                showTextSettings = false
                isDrawing = false
            }) {
                Text("Objektai")
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            OutlinedButton(onClick = {
                showFrameSettings = !showFrameSettings
                showObjects = false
                showTextSettings = false
                isDrawing = false
            }) {
                Text("Rėmelis")
            }

            Box {
                OutlinedButton(onClick = {
                    showFilters = true
                }) {
                    Text("Filtrai")
                }

                DropdownMenu(
                    expanded = showFilters,
                    onDismissRequest = {
                        showFilters = false
                    }
                ) {
                    listOf("Originalas", "Juodai baltas", "Sepia").forEach {
                        DropdownMenuItem(
                            text = { Text(it) },
                            onClick = {
                                filter = it
                                showFilters = false
                            }
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    showColors = !showColors
                }
            ) {
                Text("Spalva")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Undo ir Redo
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    redoLines.add(lines.removeAt(lines.lastIndex))
                },
                enabled = lines.isNotEmpty()
            ) {
                Text("Undo")
            }

            OutlinedButton(
                onClick = {
                    lines.add(redoLines.removeAt(redoLines.lastIndex))
                },
                enabled = redoLines.isNotEmpty()
            ) {
                Text("Redo")
            }
        }



        // remelio
        if (showFrameSettings) {

            OutlinedButton(onClick = {
                showFrame = !showFrame
            }) {
                Text(
                    if (showFrame) "Pašalinti rėmelį"
                    else "Pridėti rėmelį"
                )
            }

            Text("Rėmelio dydis: ${frameSize.toInt()}")

            Slider(
                value = frameSize,
                onValueChange = { frameSize = it },
                valueRange = 50f..300f
            )

            Text("Rėmelio storis: ${frameWidth.toInt()}")

            Slider(
                value = frameWidth,
                onValueChange = { frameWidth = it },
                valueRange = 1f..15f
            )

            TextButton(onClick = {
                frameColor = selectedColor
            }) {
                Text("Pritaikyti pasirinktą spalvą")
            }
        }

        // ObjektI
        if (showObjects) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                OutlinedButton(onClick = {
                    selectedObject = R.drawable.glasses
                }) {
                    Text("Akiniai")
                }

                OutlinedButton(onClick = {
                    selectedObject = R.drawable.bunny_ears
                }) {
                    Text("Ausys")
                }

                OutlinedButton(onClick = {
                    selectedObject = null
                }) {
                    Text("Pašalinti")
                }
            }

            Text("Objekto dydis: ${objectSize.toInt()}")

            Slider(
                value = objectSize,
                onValueChange = { objectSize = it },
                valueRange = 40f..250f
            )

            TextButton(onClick = {
                objectColor = selectedColor
            }) {
                Text("Pritaikyti pasirinktą spalvą")
            }

            TextButton(onClick = {
                objectColor = null
            }) {
                Text("Originali spalva")
            }
        }

        // TEKSTAS
        if (showTextSettings) {
            OutlinedTextField(
                value = greetingText,
                onValueChange = { greetingText = it },
                label = { Text("Sveikinimo tekstas") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Teksto dydis: ${textSize.toInt()}")

            Slider(
                value = textSize,
                onValueChange = { textSize = it },
                valueRange = 12f..48f
            )

            TextButton(onClick = {
                textColor = selectedColor
            }) {
                Text("Pritaikyti pasirinktą spalvą")
            }
        }

        // SpalvOS
        if (showColors) {
            Row(
                modifier = Modifier.padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf(
                    Color.Red,
                    Color.Blue,
                    Color.Green,
                    Color.Yellow,
                    Color.Black,
                    Color.White
                ).forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .background(color, CircleShape)
                            .clickable {
                                selectedColor = color
                            }
                    )
                }
            }
        }

// linijos
        if (isDrawing) {
            Text("Linijos storis: ${strokeWidth.toInt()}")

            Slider(
                value = strokeWidth,
                onValueChange = {
                    strokeWidth = it
                },
                valueRange = 2f..30f
            )
        }

        // saugoti siusti
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    coroutineScope.launch {
                        try {
                            // sujungai
                            //uzfiksuoja pakeitimus
                            val resultBitmap = graphicsLayer
                                .toImageBitmap()
                                .asAndroidBitmap()

                            // nuotraukos nustatymai
                            val values = ContentValues().apply {
                                put(
                                    MediaStore.Images.Media.DISPLAY_NAME,
                                    "CameraApp_${System.currentTimeMillis()}.png"
                                )
                                put(
                                    MediaStore.Images.Media.MIME_TYPE,
                                    "image/png"
                                )
                                put(
                                    MediaStore.Images.Media.RELATIVE_PATH,
                                    "Pictures/CameraApp"
                                )
                            }

                            // sukuria galerijoje
                            val uri = context.contentResolver.insert(
                                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                                values
                            ) ?: error("Nepavyko sukurti failo")

                            // issaugo
                            context.contentResolver.openOutputStream(uri)
                                ?.use { stream ->
                                    check(
                                        resultBitmap.compress(
                                            Bitmap.CompressFormat.PNG,
                                            100,
                                            stream
                                        )
                                    )
                                } ?: error("Nepavyko įrašyti failo")

                            Toast.makeText(
                                context,
                                "Nuotrauka išsaugota!",
                                Toast.LENGTH_SHORT
                            ).show()

                        } catch (e: Exception) {
                            Toast.makeText(
                                context,
                                "Išsaugojimo klaida",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                },
                enabled = bitmap != null,
                modifier = Modifier.weight(1f)
            ) {
                Text("Išsaugoti")
            }

            Button(
                onClick = {
                    coroutineScope.launch {
                        try {
                            // gaunama sutvarkyta nuotrauka
                            val resultBitmap = graphicsLayer
                                .toImageBitmap()
                                .asAndroidBitmap()
                                .copy(Bitmap.Config.ARGB_8888, true)

                            // prideda varda
                            val canvas = AndroidCanvas(resultBitmap)

                            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                color = android.graphics.Color.WHITE
                                textSize = resultBitmap.width / 28f
                                isFakeBoldText = true
                                setShadowLayer(
                                    4f, 1f, 1f,
                                    android.graphics.Color.BLACK
                                )
                            }

                            canvas.drawText(
                                "Danielius Regesas MKDf-23/2",
                                10f,
                                resultBitmap.height - 15f,
                                paint
                            )

                            // laikinas nuotraukos failas
                            val directory = File(
                                context.cacheDir,
                                "shared_images"
                            )
                            directory.mkdirs()

                            val file = File(
                                directory,
                                "nuotrauka_${System.currentTimeMillis()}.png"
                            )
                            //iraso nuotrauka
                            file.outputStream().use {
                                check(resultBitmap.compress(
                                    Bitmap.CompressFormat.PNG,
                                    100,
                                    it
                                ))
                            }

                            // Suteikiame prieigą
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                file
                            )

                            // pariuosia
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "image/png"

                                putExtra(
                                    Intent.EXTRA_SUBJECT,
                                    "Camera App – 3 namų darbas"
                                )

                                putExtra(Intent.EXTRA_STREAM, uri)

                                addFlags(
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                                )
                            }
                            //atidaro meniu
                            context.startActivity(
                                Intent.createChooser(
                                    intent,
                                    "Siųsti nuotrauką"
                                )
                            )

                        } catch (e: Exception) {
                            Toast.makeText(
                                context,
                                "Siuntimo klaida",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                },
                enabled = bitmap != null,
                modifier = Modifier.weight(1f)
            ) {
                Text("Siųsti el. paštu")
            }
        }

        TextButton(onClick = onBack) {
            Text("Grįžti")
        }
    }
}

// Redagavimo ekrano peržiūra
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun EditorScreenPreview() {
    CameraAppTheme {
        EditorScreen(
            photo = null,
            onBack = {}
        )
    }
}