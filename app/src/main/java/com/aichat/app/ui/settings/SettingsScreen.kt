package com.aichat.app.ui.settings

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            Toast.makeText(context, "保存成功", Toast.LENGTH_SHORT).show()
            viewModel.resetSaveSuccess()
        }
    }

    LaunchedEffect(uiState.modelFetchError) {
        uiState.modelFetchError?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
        }
    }

    LaunchedEffect(uiState.imageModelFetchError) {
        uiState.imageModelFetchError?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "设置",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // === 聊天 API ===
            SectionHeader(title = "聊天服务", icon = Icons.Filled.Chat)

            SettingsCard {
                OutlinedTextField(
                    value = uiState.chatBaseUrl,
                    onValueChange = viewModel::onChatBaseUrlChanged,
                    label = { Text("API 地址") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("https://api.openai.com/v1") },
                    supportingText = { Text("请填写以 /v1 结尾的地址") },
                    shape = MaterialTheme.shapes.medium
                )

                OutlinedTextField(
                    value = uiState.chatApiKey,
                    onValueChange = viewModel::onChatApiKeyChanged,
                    label = { Text("API 密钥") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    shape = MaterialTheme.shapes.medium
                )
            }

            // === 共用开关 ===
            SettingsCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "共用聊天 API",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "图片生成使用相同的地址和密钥",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = uiState.useSharedApi,
                        onCheckedChange = viewModel::onUseSharedApiChanged
                    )
                }
            }

            // === 聊天模型 ===
            SectionHeader(title = "聊天模型", icon = Icons.Filled.Psychology)

            SettingsCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !uiState.isManualModelMode,
                        onClick = { viewModel.onModelSourceModeChanged(false) },
                        label = { Text("从服务器获取") },
                        leadingIcon = if (!uiState.isManualModelMode) {
                            { Icon(Icons.Filled.CloudDownload, null, Modifier.size(16.dp)) }
                        } else null
                    )
                    FilterChip(
                        selected = uiState.isManualModelMode,
                        onClick = { viewModel.onModelSourceModeChanged(true) },
                        label = { Text("手动指定") },
                        leadingIcon = if (uiState.isManualModelMode) {
                            { Icon(Icons.Filled.Edit, null, Modifier.size(16.dp)) }
                        } else null
                    )
                }

                AnimatedVisibility(visible = uiState.isManualModelMode) {
                    OutlinedTextField(
                        value = uiState.chatModelName,
                        onValueChange = viewModel::onChatModelNameChanged,
                        label = { Text("模型名称") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        singleLine = true,
                        placeholder = { Text("gpt-4, deepseek-chat, ...") },
                        shape = MaterialTheme.shapes.medium
                    )
                }

                AnimatedVisibility(visible = !uiState.isManualModelMode) {
                    Column(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = viewModel::fetchModels,
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !uiState.isFetchingModels,
                            shape = MaterialTheme.shapes.medium
                        ) {
                            if (uiState.isFetchingModels) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("获取中...")
                            } else {
                                Icon(Icons.Filled.Refresh, null, Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("从服务器获取模型列表")
                            }
                        }

                        if (uiState.modelList.isNotEmpty()) {
                            Column {
                                var expanded by remember { mutableStateOf(false) }
                                ExposedDropdownMenuBox(
                                    expanded = expanded,
                                    onExpandedChange = { expanded = it }
                                ) {
                                    OutlinedTextField(
                                        value = uiState.chatModelName.ifEmpty { "请选择模型" },
                                        onValueChange = {},
                                        readOnly = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor(),
                                        label = { Text("当前模型") },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                        shape = MaterialTheme.shapes.medium
                                    )
                                    ExposedDropdownMenu(
                                        expanded = expanded,
                                        onDismissRequest = { expanded = false }
                                    ) {
                                        uiState.modelList.forEach { model ->
                                            DropdownMenuItem(
                                                text = {
                                                    Column {
                                                        Text(text = model.displayLabel())
                                                        if (model.id.isNotEmpty()) {
                                                            Text(
                                                                text = model.id,
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                    }
                                                },
                                                onClick = {
                                                    viewModel.onModelSelected(model)
                                                    expanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // === 图片模型 ===
            SectionHeader(title = "图片生成模型", icon = Icons.Filled.Image)

            SettingsCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !uiState.isManualImageModelMode,
                        onClick = { viewModel.onImageModelSourceModeChanged(false) },
                        label = { Text("从服务器获取") },
                        leadingIcon = if (!uiState.isManualImageModelMode) {
                            { Icon(Icons.Filled.CloudDownload, null, Modifier.size(16.dp)) }
                        } else null
                    )
                    FilterChip(
                        selected = uiState.isManualImageModelMode,
                        onClick = { viewModel.onImageModelSourceModeChanged(true) },
                        label = { Text("手动指定") },
                        leadingIcon = if (uiState.isManualImageModelMode) {
                            { Icon(Icons.Filled.Edit, null, Modifier.size(16.dp)) }
                        } else null
                    )
                }

                AnimatedVisibility(visible = uiState.isManualImageModelMode) {
                    OutlinedTextField(
                        value = uiState.imageModelName,
                        onValueChange = viewModel::onImageModelNameChanged,
                        label = { Text("模型名称") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        singleLine = true,
                        placeholder = { Text("dall-e-2, dall-e-3, ...") },
                        shape = MaterialTheme.shapes.medium
                    )
                }

                AnimatedVisibility(visible = !uiState.isManualImageModelMode) {
                    Column(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = viewModel::fetchImageModels,
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !uiState.isFetchingImageModels,
                            shape = MaterialTheme.shapes.medium
                        ) {
                            if (uiState.isFetchingImageModels) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("获取中...")
                            } else {
                                Icon(Icons.Filled.Refresh, null, Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("从服务器获取模型列表")
                            }
                        }

                        if (uiState.imageModelList.isNotEmpty()) {
                            Column {
                                var expanded by remember { mutableStateOf(false) }
                                ExposedDropdownMenuBox(
                                    expanded = expanded,
                                    onExpandedChange = { expanded = it }
                                ) {
                                    OutlinedTextField(
                                        value = uiState.imageModelName.ifEmpty { "请选择模型" },
                                        onValueChange = {},
                                        readOnly = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor(),
                                        label = { Text("当前模型") },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                        shape = MaterialTheme.shapes.medium
                                    )
                                    ExposedDropdownMenu(
                                        expanded = expanded,
                                        onDismissRequest = { expanded = false }
                                    ) {
                                        uiState.imageModelList.forEach { model ->
                                            DropdownMenuItem(
                                                text = {
                                                    Column {
                                                        Text(text = model.displayLabel())
                                                        if (model.id.isNotEmpty()) {
                                                            Text(
                                                                text = model.id,
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                    }
                                                },
                                                onClick = {
                                                    viewModel.onImageModelSelected(model)
                                                    expanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // === 图片 API（非共享模式） ===
            AnimatedVisibility(visible = !uiState.useSharedApi) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(title = "图片服务", icon = Icons.Filled.Tune)

                    SettingsCard {
                        OutlinedTextField(
                            value = uiState.imageBaseUrl,
                            onValueChange = viewModel::onImageBaseUrlChanged,
                            label = { Text("API 地址") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { Text("https://api.example.com/v1") },
                            supportingText = { Text("请填写以 /v1 结尾的地址") },
                            shape = MaterialTheme.shapes.medium
                        )

                        OutlinedTextField(
                            value = uiState.imageApiKey,
                            onValueChange = viewModel::onImageApiKeyChanged,
                            label = { Text("API 密钥") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            shape = MaterialTheme.shapes.medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = viewModel::saveConfig,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    Icons.Filled.Save,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "保存配置",
                    style = MaterialTheme.typography.titleSmall
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun SectionHeader(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}
