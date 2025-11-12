package com.example.charactersito.view

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.charactersito.viewmodel.ProfileUiState
import com.example.charactersito.viewmodel.ProfileViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onNavigateBack: () -> Unit
) {

    val uiState by viewModel.uiState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    val galleryImagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri>? ->
        uris?.let {
            viewModel.onGalleryImagesSelected(it)
        }
    }

    if (uiState.isFullScreenGalleryOpen) {
        FullScreenGalleryViewer(
            uris = uiState.galleryImageUris,
            initialIndex = uiState.fullScreenGalleryInitialIndex,
            onDismiss = viewModel::closeFullScreenGallery
        )
    }

    Scaffold(
        topBar = {
            ProfileTopAppBar(
                uiState = uiState,
                onNavigateBack = onNavigateBack,
                onToggleEdit = { viewModel.toggleEditMode(it) },
                onSave = {
                    viewModel.saveCharacter(onSaveFinished = onSave)
                },
                onShowDeleteDialog = { showDeleteDialog = true }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))

            ImagePicker(
                imageUri = uiState.imagenUri?.let { Uri.parse(it) },
                isEditing = uiState.isEditing,
                imageSizeError = uiState.imageSizeError,
                onImageSelected = { uri, size -> viewModel.onImageSelected(uri, size) },
                onImageRemoved = { viewModel.onImageRemoved() }
            )

            Spacer(Modifier.height(16.dp))

            ProfileTextField(
                value = uiState.nombre,
                onValueChange = { viewModel.onNombreChange(it) },
                label = "Nombre (Obligatorio)",
                isEditing = uiState.isEditing,
                isError = uiState.nombreError != null,
                errorText = uiState.nombreError
            )
            ProfileTextField(
                value = uiState.edad,
                onValueChange = { viewModel.onEdadChange(it) },
                label = "Edad",
                isEditing = uiState.isEditing
            )
            ProfileTextField(
                value = uiState.estatura,
                onValueChange = { viewModel.onEstaturaChange(it) },
                label = "Estatura",
                isEditing = uiState.isEditing
            )
            ProfileTextField(
                value = uiState.ocupacion,
                onValueChange = { viewModel.onOcupacionChange(it) },
                label = "Ocupación",
                isEditing = uiState.isEditing
            )
            ProfileTextField(
                value = uiState.especie,
                onValueChange = { viewModel.onEspecieChange(it) },
                label = "Especie",
                isEditing = uiState.isEditing
            )
            ProfileTextField(
                value = uiState.lore,
                onValueChange = { viewModel.onLoreChange(it) },
                label = "Lore",
                isEditing = uiState.isEditing,
                singleLine = false
            )
            ProfileTextField(
                value = uiState.descripcion,
                onValueChange = { viewModel.onDescripcionChange(it) },
                label = "Descripción",
                isEditing = uiState.isEditing,
                singleLine = false
            )
            ProfileTextField(
                value = uiState.trivia,
                onValueChange = { viewModel.onTriviaChange(it) },
                label = "Trivia",
                isEditing = uiState.isEditing,
                singleLine = false
            )

            // --- SECCIÓN GALERÍA ---
            Spacer(Modifier.height(24.dp))

            Text(
                text = "Galería",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .align(Alignment.Start)
            )

            Spacer(Modifier.height(8.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(uiState.galleryImageUris) { index, uriString ->
                    GalleryImageItem(
                        uriString = uriString,
                        isEditing = uiState.isEditing,
                        onRemove = { viewModel.onGalleryImageRemove(uriString) },
                        onClick = {
                            if (!uiState.isEditing) {
                                viewModel.openFullScreenGallery(index)
                            }
                        }
                    )
                }

                if (uiState.isEditing) {
                    item {
                        AddGalleryImageItem(
                            onClick = {
                                galleryImagePickerLauncher.launch("image/*")
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Confirmar eliminación") },
            text = { Text("¿Estás seguro de que quieres eliminar a ${uiState.nombre}? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteCharacter(onDeleteFinished = onDelete)
                        showDeleteDialog = false
                    }
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileTopAppBar(
    uiState: ProfileUiState,
    onNavigateBack: () -> Unit,
    onToggleEdit: (Boolean) -> Unit,
    onSave: () -> Unit,
    onShowDeleteDialog: () -> Unit
) {
    TopAppBar(
        title = { Text(if (uiState.isNewProfile) "Nuevo Personaje" else "Perfil") },
        navigationIcon = {
            if (uiState.isEditing && !uiState.isNewProfile) {
                IconButton(onClick = { onToggleEdit(false) }) {
                    Icon(Icons.Default.Close, "Cancelar")
                }
            } else {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Default.ArrowBack, "Volver")
                }
            }
        },
        actions = {
            if (uiState.isEditing) {
                IconButton(onClick = onSave, enabled = uiState.nombreError == null && !uiState.imageSizeError) {
                    Icon(Icons.Default.Check, "Guardar")
                }
            } else {
                IconButton(onClick = { onToggleEdit(true) }) {
                    Icon(Icons.Default.Edit, "Editar")
                }
                IconButton(onClick = onShowDeleteDialog) {
                    Icon(Icons.Default.Delete, "Eliminar")
                }
            }
        }
    )
}

@Composable
fun ImagePicker(
    imageUri: Uri?,
    isEditing: Boolean,
    imageSizeError: Boolean,
    onImageSelected: (Uri, Long) -> Unit,
    onImageRemoved: () -> Unit
) {
    val context = LocalContext.current

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val fileSize = context.contentResolver.openFileDescriptor(it, "r")?.statSize ?: 0
            onImageSelected(it, fileSize)
        }
    }

    Box(
        modifier = Modifier
            .size(150.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(enabled = isEditing) {
                imagePickerLauncher.launch("image/*")
            },
        contentAlignment = Alignment.Center
    ) {
        if (imageUri != null) {
            Image(
                painter = rememberAsyncImagePainter(
                    ImageRequest.Builder(context)
                        .data(imageUri)
                        .crossfade(true)
                        .build()
                ),
                contentDescription = "Imagen de perfil",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (isEditing) {
                IconButton(
                    onClick = onImageRemoved,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(Icons.Default.Close, "Quitar imagen", tint = Color.White)
                }
            }
        } else {
            Text("Agregar Imagen", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        if (imageSizeError) {
            Text(
                "Imagen muy grande (Max 5MB)",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp)
            )
        }
    }
}

@Composable
fun ProfileTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isEditing: Boolean,
    isError: Boolean = false,
    errorText: String? = null,
    singleLine: Boolean = true
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        readOnly = !isEditing,
        isError = isError,
        supportingText = {
            if (isError && errorText != null) {
                Text(errorText, color = MaterialTheme.colorScheme.error)
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        singleLine = singleLine,
        colors = TextFieldDefaults.colors(
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    )
}


@Composable
fun GalleryImageItem(
    uriString: String,
    isEditing: Boolean,
    onRemove: () -> Unit,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = rememberAsyncImagePainter(
                ImageRequest.Builder(context)
                    .data(Uri.parse(uriString))
                    .crossfade(true)
                    .build()
            ),
            contentDescription = "Imagen de galería",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        if (isEditing) {
            IconButton(
                onClick = onRemove,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                    .size(24.dp)
            ) {
                Icon(
                    Icons.Default.Close,
                    "Quitar imagen",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddGalleryImageItem(
    onClick: () -> Unit
) {

    Card(
        onClick = onClick,
        modifier = Modifier
            .aspectRatio(1f)
            .border(
                width = 2.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                shape = RoundedCornerShape(8.dp)
            ),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Agregar imagen a la galería",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(48.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FullScreenGalleryViewer(
    uris: List<String>,
    initialIndex: Int,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    // Estado para el Pager, inicializado en la imagen que el usuario clickeó
    val pagerState = rememberPagerState(
        initialPage = initialIndex,
        pageCount = { uris.size }
    )
    val scope = rememberCoroutineScope()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.9f)),
            contentAlignment = Alignment.Center
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) { pageIndex ->
                Image(
                    painter = rememberAsyncImagePainter(
                        ImageRequest.Builder(context)
                            .data(Uri.parse(uris[pageIndex]))
                            .crossfade(true)
                            .build()
                    ),
                    contentDescription = "Imagen ${pageIndex + 1}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
            ) {
                Icon(Icons.Default.Close, "Cerrar", tint = Color.White)
            }

            if (pagerState.currentPage > 0) {
                IconButton(
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage - 1)
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(16.dp)
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(Icons.Default.ChevronLeft, "Anterior", tint = Color.White, modifier = Modifier.size(32.dp))
                }
            }

            if (pagerState.currentPage < uris.size - 1) {
                IconButton(
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(16.dp)
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(Icons.Default.ChevronRight, "Siguiente", tint = Color.White, modifier = Modifier.size(32.dp))
                }
            }
        }
    }
}