package com.example.ui.screens

import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.LingoBloomUiState
import com.example.ui.components.BloomHeroCard
import com.example.ui.components.BloomHeroMascotAvatar
import com.example.ui.theme.LocalBloomExtendedColors
import com.example.ui.theme.OutfitFontFamily
import kotlinx.coroutines.delay

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WelcomeEntryScreen(
    state: LingoBloomUiState,
    onEnterWithUsername: (String) -> Unit,
    onRestoreFromJsonAndEnter: (String) -> Unit,
    onNotifyMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var selectedTab by remember { mutableIntStateOf(0) }
    var usernameInput by remember { mutableStateOf("") }
    var showEmptyUsernameHint by remember { mutableStateOf(false) }
    var restoreJsonInput by remember { mutableStateOf("") }

    var showBrandHeader by remember { mutableStateOf(true) }
    var showMainPanel by remember { mutableStateOf(true) }

    val openBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                    it.readText()
                } ?: error("Tidak dapat membaca berkas")
            }.onSuccess { rawJson ->
                restoreJsonInput = rawJson
                onRestoreFromJsonAndEnter(rawJson)
            }.onFailure {
                onNotifyMessage("Gagal membaca file backup JSON yang dipilih.")
            }
        }
    }

    val submitUsername: () -> Unit = {
        val cleaned = usernameInput.trim()
        if (cleaned.isNotEmpty()) {
            keyboardController?.hide()
            showEmptyUsernameHint = false
            onEnterWithUsername(cleaned)
        } else {
            showEmptyUsernameHint = true
        }
    }

    val extended = LocalBloomExtendedColors.current
    val topBlobColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    val bottomBlobColor = extended.successContainer.copy(alpha = 0.55f)

    val density = LocalDensity.current
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0
    val scrollState = rememberScrollState()
    val formBringIntoView = remember { BringIntoViewRequester() }

    LaunchedEffect(isImeVisible, selectedTab) {
        if (isImeVisible && selectedTab == 0) {
            delay(100)
            formBringIntoView.bringIntoView()
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .drawBehind {
                drawEntryPastelBlobs(
                    topBlobColor = topBlobColor,
                    bottomBlobColor = bottomBlobColor,
                )
            },
    ) {
        val viewportHeight = maxHeight
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .heightIn(min = viewportHeight)
                .padding(horizontal = 20.dp, vertical = if (isImeVisible) 10.dp else 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = if (isImeVisible) Arrangement.Top else Arrangement.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (isImeVisible) 10.dp else 16.dp),
            ) {
                // Brand logo, 3 pastel language chips & purple owl hero banner (collapses when IME opens)
                AnimatedVisibility(
                    visible = showBrandHeader && !isImeVisible,
                    enter = fadeIn(tween(300)) + slideInVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                    ) { -it / 4 },
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_lingoblom),
                            contentDescription = "LingoBloom",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .height(54.dp)
                                .widthIn(max = 220.dp),
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            WelcomeLanguagePill(
                                label = "Inggris",
                                bg = MaterialTheme.colorScheme.primaryContainer,
                                fg = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            WelcomeLanguagePill(
                                label = "Jepang",
                                bg = extended.successContainer,
                                fg = extended.onSuccessContainer,
                            )
                            WelcomeLanguagePill(
                                label = "Mandarin",
                                bg = extended.goldContainer,
                                fg = extended.onGoldContainer,
                            )
                        }

                        BloomHeroCard(cornerRadius = 24.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "Belajar Bahasa\nJadi Seru",
                                        fontFamily = OutfitFontFamily,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        lineHeight = 28.sp,
                                    )
                                    Text(
                                        text = "Latih percakapan & kosakata harian cukup 5 menit setiap hari.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.92f),
                                        lineHeight = 18.sp,
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                BloomHeroMascotAvatar(size = 68.dp)
                            }
                        }
                    }
                }

                // Elevated White Entry Form Card
                AnimatedVisibility(
                    visible = showMainPanel,
                    enter = fadeIn(tween(340)) + slideInVertically(
                        animationSpec = spring(
                            dampingRatio = 0.85f,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                    ) { it / 6 },
                ) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            EntrySegmentedTabs(
                                selectedTab = selectedTab,
                                onSelectTab = {
                                    selectedTab = it
                                    showEmptyUsernameHint = false
                                },
                            )

                            AnimatedContent(
                                targetState = selectedTab,
                                transitionSpec = {
                                    val direction = if (targetState > initialState) 1 else -1
                                    (slideInHorizontally(
                                        animationSpec = spring(
                                            dampingRatio = 0.88f,
                                            stiffness = Spring.StiffnessMedium,
                                        ),
                                    ) { width -> direction * (width / 4) } + fadeIn(tween(220)))
                                        .togetherWith(
                                            slideOutHorizontally(
                                                animationSpec = tween(180),
                                            ) { width -> -direction * (width / 5) } + fadeOut(tween(150)),
                                        )
                                        .using(SizeTransform(clip = false))
                                },
                                label = "entry_tab_content",
                            ) { tabIndex ->
                                if (tabIndex == 0) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(14.dp),
                                    ) {
                                        // Username Form + CTA placed prominently and brought into view on keyboard open
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .bringIntoViewRequester(formBringIntoView),
                                            verticalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                Text(
                                                    text = "Username Anda",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )

                                                OutlinedTextField(
                                                    value = usernameInput,
                                                    onValueChange = {
                                                        usernameInput = it.take(24)
                                                        if (showEmptyUsernameHint) {
                                                            showEmptyUsernameHint = false
                                                        }
                                                    },
                                                    placeholder = {
                                                        Text(
                                                            text = "Contoh: budi_pratama",
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                                        )
                                                    },
                                                    leadingIcon = {
                                                        Icon(
                                                            imageVector = Icons.Rounded.PersonOutline,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        )
                                                    },
                                                    trailingIcon = {
                                                        if (usernameInput.isNotEmpty()) {
                                                            IconButton(
                                                                onClick = { usernameInput = "" },
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Rounded.Close,
                                                                    contentDescription = "Hapus teks username",
                                                                    modifier = Modifier.size(18.dp),
                                                                )
                                                            }
                                                        }
                                                    },
                                                    isError = showEmptyUsernameHint,
                                                    singleLine = true,
                                                    shape = RoundedCornerShape(26.dp),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                                                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                                    ),
                                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                                    keyboardActions = KeyboardActions(onDone = { submitUsername() }),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("entry_username_input"),
                                                )

                                                AnimatedVisibility(visible = showEmptyUsernameHint) {
                                                    Text(
                                                        text = "Masukkan username Anda terlebih dahulu.",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.error,
                                                    )
                                                }
                                            }

                                            val submitInteraction = remember { MutableInteractionSource() }
                                            val submitPressed by submitInteraction.collectIsPressedAsState()
                                            val submitScale by animateFloatAsState(
                                                targetValue = if (submitPressed) 0.985f else 1f,
                                                animationSpec = spring(stiffness = Spring.StiffnessMedium),
                                                label = "submit_scale",
                                            )

                                            Button(
                                                onClick = submitUsername,
                                                interactionSource = submitInteraction,
                                                shape = CircleShape,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MaterialTheme.colorScheme.primary,
                                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                                ),
                                                contentPadding = PaddingValues(horizontal = 20.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(52.dp)
                                                    .graphicsLayer {
                                                        scaleX = submitScale
                                                        scaleY = submitScale
                                                    }
                                                    .testTag("entry_submit_button"),
                                            ) {
                                                Text(
                                                    text = "Masuk & Mulai Belajar",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    // Tab 1: Restore dari Perangkat Lain
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        Text(
                                            text = "Pulihkan Progres Belajar",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = "Pilih berkas backup .json dari perangkat sebelumnya atau tempel isi JSON backup secara langsung.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )

                                        OutlinedButton(
                                            onClick = {
                                                openBackupLauncher.launch(
                                                    arrayOf("application/json", "text/plain", "*/*"),
                                                )
                                            },
                                            shape = CircleShape,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("entry_restore_file_button"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.FileUpload,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = "Pilih Berkas Backup (.json)",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "Atau tempel teks JSON",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            TextButton(
                                                onClick = {
                                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                                    val pasted = clipboard?.primaryClip?.getItemAt(0)?.text?.toString()
                                                    if (!pasted.isNullOrBlank()) {
                                                        restoreJsonInput = pasted
                                                    } else {
                                                        onNotifyMessage("Clipboard kosong atau tidak berisi teks JSON.")
                                                    }
                                                },
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ContentPaste,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(15.dp),
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text("Tempel", style = MaterialTheme.typography.labelMedium)
                                            }
                                        }

                                        OutlinedTextField(
                                            value = restoreJsonInput,
                                            onValueChange = { restoreJsonInput = it },
                                            placeholder = {
                                                Text(
                                                    text = "{\"profile\": {\"username\": \"...\"}}",
                                                    fontFamily = FontFamily.Monospace,
                                                    style = MaterialTheme.typography.bodySmall,
                                                )
                                            },
                                            minLines = 3,
                                            maxLines = 5,
                                            shape = RoundedCornerShape(18.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("entry_restore_paste_input"),
                                        )

                                        Button(
                                            onClick = {
                                                keyboardController?.hide()
                                                onRestoreFromJsonAndEnter(restoreJsonInput)
                                            },
                                            enabled = restoreJsonInput.isNotBlank(),
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(50.dp)
                                                .testTag("entry_restore_submit_button"),
                                        ) {
                                            Text(
                                                text = "Restore & Masuk Belajar",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = extended.success,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(18.dp),
                                )
                                Text(
                                    text = "Data tersimpan secara lokal di perangkat Android Anda dan dapat di-backup kapan saja lewat menu Profil.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 18.sp,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeLanguagePill(
    label: String,
    bg: Color,
    fg: Color,
) {
    Surface(
        shape = CircleShape,
        color = bg,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun EntrySegmentedTabs(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
) {
    val containerPadding = 4.dp
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(containerPadding),
    ) {
        val segmentWidth = maxWidth / 2
        val indicatorOffset by animateDpAsState(
            targetValue = if (selectedTab == 0) 0.dp else segmentWidth,
            animationSpec = spring(
                dampingRatio = 0.82f,
                stiffness = Spring.StiffnessMedium,
            ),
            label = "entry_tab_indicator_offset",
        )

        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            shadowElevation = 2.dp,
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(segmentWidth)
                .fillMaxHeight(),
        ) {}

        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SegmentedTabLabel(
                title = "Masuk / Buat Username",
                selected = selectedTab == 0,
                onClick = { onSelectTab(0) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("entry_tab_username"),
            )
            SegmentedTabLabel(
                title = "Restore dari Perangkat Lain",
                selected = selectedTab == 1,
                onClick = { onSelectTab(1) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("entry_tab_restore"),
            )
        }
    }
}

@Composable
private fun SegmentedTabLabel(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun DrawScope.drawEntryPastelBlobs(
    topBlobColor: Color,
    bottomBlobColor: Color,
) {
    drawCircle(
        color = topBlobColor,
        radius = size.width * 0.48f,
        center = Offset(size.width * 0.92f, size.height * 0.04f),
    )
    drawCircle(
        color = bottomBlobColor,
        radius = size.width * 0.54f,
        center = Offset(size.width * 0.06f, size.height * 0.96f),
    )
}
