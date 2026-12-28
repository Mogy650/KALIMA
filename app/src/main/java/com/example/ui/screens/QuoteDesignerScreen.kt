package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FormatColorText
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.model.DesignerAlign
import com.example.ui.model.DesignerBackground
import com.example.ui.model.DesignerFont
import com.example.ui.model.DesignerPalette
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ReemKufiFontFamily
import com.example.util.QuoteActions
import kotlinx.coroutines.launch

@Composable
fun QuoteDesignerScreen(
    initialQuoteText: String,
    defaultWatermark: Boolean,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var quoteText by remember(initialQuoteText) { mutableStateOf(initialQuoteText) }
    var selectedBg by remember { mutableStateOf(DesignerBackground.COSMOS) }
    var selectedFont by remember { mutableStateOf(DesignerFont.AMIRI) }
    var selectedColor by remember { mutableStateOf(DesignerPalette.textColors.first()) }
    var fontSizeSp by remember { mutableFloatStateOf(24f) }
    var lineSpacing by remember { mutableFloatStateOf(1.55f) }
    var alignment by remember { mutableStateOf(DesignerAlign.CENTER) }
    var showWatermark by remember(defaultWatermark) { mutableStateOf(defaultWatermark) }

    var activeTab by remember { mutableIntStateOf(0) }
    var isProcessing by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var draftText by remember { mutableStateOf(quoteText) }

    val savedMsg = stringResource(R.string.designer_saved_success)
    val saveErrMsg = stringResource(R.string.designer_save_error)
    val shareErrMsg = stringResource(R.string.designer_share_error)
    val shareChooser = stringResource(R.string.share_quote_chooser)

    LaunchedEffect(initialQuoteText) {
        if (quoteText.isBlank()) {
            quoteText = initialQuoteText
        }
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.designer_edit_text),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                OutlinedTextField(
                    value = draftText,
                    onValueChange = { draftText = it },
                    placeholder = { Text(stringResource(R.string.designer_edit_hint)) },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("designer_edit_input")
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (draftText.isNotBlank()) {
                            quoteText = draftText.trim()
                        }
                        showEditDialog = false
                    },
                    modifier = Modifier.testTag("designer_edit_apply")
                ) {
                    Text(stringResource(R.string.designer_done))
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text(stringResource(R.string.designer_cancel))
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .testTag("designer_screen")
    ) {
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("designer_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.quotes_back)
                    )
                }
                Text(
                    text = stringResource(R.string.designer_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            IconButton(
                onClick = {
                    draftText = quoteText
                    showEditDialog = true
                },
                modifier = Modifier.testTag("designer_edit_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = stringResource(R.string.designer_edit_text),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Live Quote Card Canvas Preview (4:5 aspect ratio matching exported 1080x1350 PNG)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            val previewPainter = if (LocalInspectionMode.current && selectedBg.imageRes != null) {
                painterResource(selectedBg.imageRes!!)
            } else {
                null
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 5f)
                    .clickable {
                        draftText = quoteText
                        showEditDialog = true
                    }
                    .testTag("designer_preview_card"),
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 10.dp,
                color = selectedBg.colors.first()
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Gradient Base
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(selectedBg.colors))
                    )

                    // Optional Raster Artwork Backdrop
                    if (selectedBg.imageRes != null) {
                        AsyncImage(
                            model = selectedBg.imageRes,
                            contentDescription = stringResource(selectedBg.labelRes),
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF08060E).copy(alpha = selectedBg.overlayAlpha))
                        )
                    }

                    // Luxury Inner Frame
                    val frameColor = if (selectedBg == DesignerBackground.IVORY_DUSK) {
                        Color(0xFF581C87).copy(alpha = 0.25f)
                    } else {
                        Color(0xFFE9D5FF).copy(alpha = 0.24f)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .border(1.dp, frameColor, RoundedCornerShape(16.dp))
                    )

                    // Typography Content
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 28.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "“",
                            fontFamily = AmiriFontFamily,
                            fontSize = 44.sp,
                            color = selectedColor.copy(alpha = 0.45f)
                        )

                        Text(
                            text = quoteText,
                            fontFamily = selectedFont.fontFamily,
                            fontSize = fontSizeSp.sp,
                            lineHeight = (fontSizeSp * lineSpacing).sp,
                            color = selectedColor,
                            textAlign = alignment.textAlign,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .width(42.dp)
                                    .height(1.dp)
                                    .background(selectedColor.copy(alpha = 0.35f))
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            if (showWatermark) {
                                Text(
                                    text = "كلمة • KALIMA",
                                    fontFamily = ReemKufiFontFamily,
                                    fontSize = 11.sp,
                                    letterSpacing = 1.5.sp,
                                    color = selectedColor.copy(alpha = 0.72f)
                                )
                            } else {
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Studio Control Tabs
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                val tabs = listOf(
                    Triple(R.string.designer_tab_bg, Icons.Outlined.Image, 0),
                    Triple(R.string.designer_tab_font, Icons.Outlined.TextFields, 1),
                    Triple(R.string.designer_tab_color, Icons.Outlined.FormatColorText, 2),
                    Triple(R.string.designer_tab_size, Icons.Outlined.FormatSize, 3)
                )

                TabRow(
                    selectedTabIndex = activeTab,
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    tabs.forEach { (labelRes, icon, index) ->
                        Tab(
                            selected = activeTab == index,
                            onClick = { activeTab = index },
                            text = {
                                Text(
                                    text = stringResource(labelRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            },
                            icon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            modifier = Modifier.testTag("designer_tab_$index")
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                ) {
                    when (activeTab) {
                        0 -> BackgroundSelectorRow(
                            selected = selectedBg,
                            onSelect = { bg ->
                                selectedBg = bg
                                if (bg == DesignerBackground.IVORY_DUSK &&
                                    selectedColor == DesignerPalette.textColors.first()
                                ) {
                                    selectedColor = bg.defaultTextColor
                                } else if (bg != DesignerBackground.IVORY_DUSK &&
                                    selectedColor == Color(0xFF1E1233)
                                ) {
                                    selectedColor = bg.defaultTextColor
                                }
                            }
                        )
                        1 -> FontSelectorRow(
                            selected = selectedFont,
                            onSelect = { selectedFont = it }
                        )
                        2 -> ColorSelectorRow(
                            selected = selectedColor,
                            onSelect = { selectedColor = it }
                        )
                        3 -> SizeAndLayoutControls(
                            fontSizeSp = fontSizeSp,
                            lineSpacing = lineSpacing,
                            alignment = alignment,
                            showWatermark = showWatermark,
                            onFontSizeChange = { fontSizeSp = it },
                            onLineSpacingChange = { lineSpacing = it },
                            onAlignmentChange = { alignment = it },
                            onWatermarkChange = { showWatermark = it }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Export & Share Action Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    if (isProcessing) return@OutlinedButton
                    isProcessing = true
                    scope.launch {
                        val bmp = QuoteActions.renderQuoteBitmap(
                            context = context,
                            text = quoteText,
                            background = selectedBg,
                            font = selectedFont,
                            textColor = selectedColor,
                            fontSizeSp = fontSizeSp,
                            lineHeightMultiplier = lineSpacing,
                            alignment = alignment,
                            showWatermark = showWatermark
                        )
                        val result = QuoteActions.shareBitmap(context, bmp, shareChooser)
                        bmp.recycle()
                        isProcessing = false
                        if (result.isFailure) {
                            onShowMessage(shareErrMsg)
                        }
                    }
                },
                enabled = !isProcessing,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("designer_share_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.designer_share),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Button(
                onClick = {
                    if (isProcessing) return@Button
                    isProcessing = true
                    scope.launch {
                        val bmp = QuoteActions.renderQuoteBitmap(
                            context = context,
                            text = quoteText,
                            background = selectedBg,
                            font = selectedFont,
                            textColor = selectedColor,
                            fontSizeSp = fontSizeSp,
                            lineHeightMultiplier = lineSpacing,
                            alignment = alignment,
                            showWatermark = showWatermark
                        )
                        val result = QuoteActions.saveBitmapToGallery(context, bmp)
                        bmp.recycle()
                        isProcessing = false
                        onShowMessage(if (result.isSuccess) savedMsg else saveErrMsg)
                    }
                },
                enabled = !isProcessing,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("designer_save_button")
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.designer_saving))
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.designer_save),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun BackgroundSelectorRow(
    selected: DesignerBackground,
    onSelect: (DesignerBackground) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(DesignerBackground.entries, key = { it.id }) { bg ->
            val isSelected = bg == selected
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onSelect(bg) }
                    .testTag("designer_bg_${bg.id}")
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            },
                            shape = RoundedCornerShape(16.dp)
                        )
                        .background(Brush.linearGradient(bg.colors)),
                    contentAlignment = Alignment.Center
                ) {
                    if (bg.imageRes != null) {
                        val previewPainter = if (LocalInspectionMode.current) {
                            painterResource(bg.imageRes)
                        } else {
                            null
                        }
                        AsyncImage(
                            model = bg.imageRes,
                            contentDescription = stringResource(bg.labelRes),
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(bg.labelRes),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

@Composable
private fun FontSelectorRow(
    selected: DesignerFont,
    onSelect: (DesignerFont) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(DesignerFont.entries, key = { it.id }) { font ->
            val isSelected = font == selected
            Surface(
                onClick = { onSelect(font) },
                shape = RoundedCornerShape(16.dp),
                color = if (isSelected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainer
                },
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    }
                ),
                modifier = Modifier.testTag("designer_font_${font.id}")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "كلمة",
                        fontFamily = font.fontFamily,
                        fontSize = 20.sp,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(font.labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorSelectorRow(
    selected: Color,
    onSelect: (Color) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(DesignerPalette.textColors) { color ->
            val isSelected = color == selected
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable { onSelect(color) }
                    .padding(3.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(
                        width = if (isSelected) 3.dp else 1.dp,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outline
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = if (color == Color(0xFF1E1233)) Color.White else Color(0xFF1E1233),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SizeAndLayoutControls(
    fontSizeSp: Float,
    lineSpacing: Float,
    alignment: DesignerAlign,
    showWatermark: Boolean,
    onFontSizeChange: (Float) -> Unit,
    onLineSpacingChange: (Float) -> Unit,
    onAlignmentChange: (DesignerAlign) -> Unit,
    onWatermarkChange: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(stringResource(R.string.designer_font_size), style = MaterialTheme.typography.labelMedium)
            Text("${fontSizeSp.toInt()} sp", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
        Slider(
            value = fontSizeSp,
            onValueChange = onFontSizeChange,
            valueRange = 16f..34f,
            modifier = Modifier.testTag("designer_font_size_slider")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(stringResource(R.string.designer_line_height), style = MaterialTheme.typography.labelMedium)
            Text(String.format(java.util.Locale.US, "%.1fx", lineSpacing), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
        Slider(
            value = lineSpacing,
            onValueChange = onLineSpacingChange,
            valueRange = 1.2f..2.2f
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.designer_align),
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.weight(1f)
            )
            DesignerAlign.entries.forEach { align ->
                FilterChip(
                    selected = alignment == align,
                    onClick = { onAlignmentChange(align) },
                    label = {
                        Text(
                            text = stringResource(align.labelRes),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.designer_watermark),
                style = MaterialTheme.typography.bodyMedium
            )
            Switch(
                checked = showWatermark,
                onCheckedChange = onWatermarkChange,
                modifier = Modifier.testTag("designer_watermark_switch")
            )
        }
    }
}
