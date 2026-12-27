/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.screens.content.settings.dialogs

import android.Manifest
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview as CameraPreview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.movtery.layer_controller.utils.newRandomFileName
import com.movtery.layer_controller.utils.saveToFile
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.control.ControlData
import com.movtery.zalithlauncher.game.control.ControlManager
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.ui.components.AppDialog
import com.movtery.zalithlauncher.ui.screens.main.control_editor.orUnspecified
import com.movtery.zalithlauncher.utils.file.shareFile
import com.movtery.zalithlauncher.utils.qr.QRCodeUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.concurrent.Executors

/**
 * 显示控制布局 QR 码的对话框
 */
@Composable
fun QRCodeDisplayDialog(
    data: ControlData,
    locale: Locale,
    onDismissRequest: () -> Unit
) {
    val context = LocalContext.current
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(data) {
        withContext(Dispatchers.IO) {
            try {
                val layoutStr = QRCodeUtils.encodeLayoutToQRCodeString(data.controlLayout.pack())
                qrBitmap = QRCodeUtils.generateQRCodeBitmap(layoutStr, width = 640, height = 640)
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Failed to generate QR Code"
            }
        }
    }

    AppDialog(
        onDismissRequest = onDismissRequest
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 420.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.control_qr_share_title),
                    style = MaterialTheme.typography.titleLarge
                )

                val name = if (data.isSupport) data.controlLayout.info.name.translate(locale).orUnspecified() else data.file.name
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyLarge
                )

                if (errorMessage != null) {
                    val friendlyError = if (errorMessage!!.contains("Data too big", ignoreCase = true) || errorMessage!!.contains("too long", ignoreCase = true)) {
                        "Düzen verisi QR Kod boyut sınırını aşıyor. Lütfen düzeni dosya olarak paylaşın."
                    } else {
                        errorMessage!!
                    }
                    Text(
                        text = friendlyError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        onClick = { shareFile(context, data.file) }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_share_filled),
                            contentDescription = null,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                        Text("Düzen Dosyasını Paylaş")
                    }
                } else if (qrBitmap != null) {
                    Box(
                        modifier = Modifier
                            .size(240.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            bitmap = qrBitmap!!.asImageBitmap(),
                            contentDescription = "QR Code",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp)
                        )
                    }
                } else {
                    Text(
                        text = stringResource(R.string.generic_loading),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        modifier = Modifier.weight(1f),
                        onClick = onDismissRequest
                    ) {
                        Text(stringResource(R.string.generic_close))
                    }

                    if (qrBitmap != null) {
                        Button(
                            modifier = Modifier.weight(1f),
                            onClick = {
                                saveAndShareBitmap(context, qrBitmap!!, name)
                            }
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_share_filled),
                                contentDescription = null,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                            Text(stringResource(R.string.generic_share))
                        }
                    }
                }
            }
        }
    }
}

private fun saveAndShareBitmap(context: Context, bitmap: Bitmap, title: String) {
    CoroutineScope(Dispatchers.IO).launch {
        try {
            val cacheDir = File(context.cacheDir, "qr_shares").apply { mkdirs() }
            val imageFile = File(cacheDir, "control_layout_${title.take(12)}.png")
            FileOutputStream(imageFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            withContext(Dispatchers.Main) {
                shareFile(context, imageFile)
            }
        } catch (_: Exception) {}
    }
}

/**
 * 从 QR 码导入控制布局的对话框（支持相机扫描与相册选择）
 */
@Composable
fun QRCodeImportDialog(
    onDismissRequest: () -> Unit,
    onImportSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    val context = LocalContext.current
    var isCameraScanning by remember { mutableStateOf(false) }
    var hasCameraPermission by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()

                if (bitmap == null) {
                    withContext(Dispatchers.Main) {
                        onError(context.resources.getString(R.string.control_qr_import_failed_read))
                    }
                    return@launch
                }

                val qrContent = QRCodeUtils.decodeQRCodeFromBitmap(bitmap)
                if (qrContent.isNullOrBlank()) {
                    withContext(Dispatchers.Main) {
                        onError(context.resources.getString(R.string.control_qr_import_not_found))
                    }
                    return@launch
                }

                val layout = QRCodeUtils.decodeLayoutFromQRCodeString(qrContent)
                val file = File(PathManager.DIR_CONTROL_LAYOUTS, "${newRandomFileName()}.json")
                layout.saveToFile(file)

                withContext(Dispatchers.Main) {
                    ControlManager.refresh()
                    onImportSuccess()
                    onDismissRequest()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onError(context.resources.getString(R.string.control_qr_import_invalid_format) + ": " + (e.localizedMessage ?: ""))
                }
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        if (isGranted) {
            isCameraScanning = true
        } else {
            onError(context.resources.getString(R.string.control_qr_camera_permission_denied))
        }
    }

    AppDialog(
        onDismissRequest = onDismissRequest
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 420.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.control_qr_import_title),
                    style = MaterialTheme.typography.titleLarge
                )

                if (isCameraScanning && hasCameraPermission) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        CameraQRScannerView(
                            onQRCodeScanned = { qrContent ->
                                isCameraScanning = false
                                CoroutineScope(Dispatchers.IO).launch {
                                    try {
                                        val layout = QRCodeUtils.decodeLayoutFromQRCodeString(qrContent)
                                        val file = File(PathManager.DIR_CONTROL_LAYOUTS, "${newRandomFileName()}.json")
                                        layout.saveToFile(file)
                                        withContext(Dispatchers.Main) {
                                            ControlManager.refresh()
                                            onImportSuccess()
                                            onDismissRequest()
                                        }
                                    } catch (e: Exception) {
                                        withContext(Dispatchers.Main) {
                                            onError(context.resources.getString(R.string.control_qr_import_invalid_format) + ": " + (e.localizedMessage ?: ""))
                                        }
                                    }
                                }
                            }
                        )
                    }

                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { isCameraScanning = false }
                    ) {
                        Text(stringResource(R.string.generic_cancel))
                    }
                } else {
                    Text(
                        text = stringResource(R.string.control_qr_import_subtitle),
                        style = MaterialTheme.typography.bodyMedium
                    )

                    FilledTonalButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_center_focus_strong_outlined),
                            contentDescription = null,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(stringResource(R.string.control_qr_scan_camera))
                    }

                    FilledTonalButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            galleryLauncher.launch("image/*")
                        }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_image_outlined),
                            contentDescription = null,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(stringResource(R.string.control_qr_select_gallery))
                    }

                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onDismissRequest
                    ) {
                        Text(stringResource(R.string.generic_close))
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraQRScannerView(
    onQRCodeScanned: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isProcessing by remember { mutableStateOf(false) }

    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
        }
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = CameraPreview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }

                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
                    if (isProcessing) {
                        imageProxy.close()
                        return@setAnalyzer
                    }

                    try {
                        val bitmap = imageProxy.toBitmap()
                        val qrContent = QRCodeUtils.decodeQRCodeFromBitmap(bitmap)
                        if (!qrContent.isNullOrBlank()) {
                            isProcessing = true
                            onQRCodeScanned(qrContent)
                        }
                    } catch (_: Exception) {
                    } finally {
                        imageProxy.close()
                    }
                }

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageAnalysis
                    )
                } catch (_: Exception) {}
            }, ContextCompat.getMainExecutor(ctx))

            previewView
        }
    )
}
