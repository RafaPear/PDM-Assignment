package pt.isel.pdm.app.ui.screens.drawer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import pt.isel.pdm.R
import pt.isel.pdm.app.ui.theme.DynamicColorProvider
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.app.ui.theme.ThemePreviews
import pt.isel.pdm.app.ui.theme.dimensions
import pt.isel.pdm.app.ui.theme.spacing
import pt.isel.pdm.core.Chat
import pt.isel.pdm.core.llm.LLMModel
import pt.isel.pdm.core.llm.LLMProvider

private const val DIVIDER_ALPHA = 0.2f
private const val CHAT_TITLE_MAX_LINES = 1
private const val DEFAULT_DRAWER_WIDTH_FRACTION = 0.8f
private const val DROPDOWN_WIDTH_FRACTION = 0.7f

object AppDrawerTestTags {
    const val NEW_CHAT_BUTTON = "app_drawer_new_chat_button"
    const val RECENT_CHATS_LIST = "app_drawer_recent_chats_list"
    const val SETTINGS_ITEM = "app_drawer_settings_item"
    const val ABOUT_ITEM = "app_drawer_about_item"
    const val CHAT_HISTORY_ITEM = "app_drawer_chat_history_item"
    const val PROVIDER_SELECTOR = "app_drawer_provider_selector"
    const val MODEL_SELECTOR = "app_drawer_model_selector"
    const val MODELS_LOADING = "app_drawer_models_loading"
    const val MODELS_LOADING_INDICATOR = "app_drawer_models_loading_indicator"
    const val REFRESH_MODELS_BUTTON = "app_drawer_refresh_models_button"
    fun providerOption(provider: LLMProvider) = "app_drawer_provider_option_${provider.name}"
    fun modelOption(name: String) = "app_drawer_model_option_$name"
    fun recentChat(id: Int) = "app_drawer_recent_chat_$id"
}

object AppDrawerColors {
    @Composable
    fun drawerBackground() = MaterialTheme.colorScheme.surface

    @Composable
    fun drawerContent() = MaterialTheme.colorScheme.onSurface

    @Composable
    fun divider() = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = DIVIDER_ALPHA)

    @Composable
    fun headerIcon() = MaterialTheme.colorScheme.primary

    @Composable
    fun headerText() = MaterialTheme.colorScheme.onSurface

    @Composable
    fun newChatButtonBackground() = MaterialTheme.colorScheme.primary

    @Composable
    fun newChatButtonContent() = MaterialTheme.colorScheme.onPrimary

    @Composable
    fun sectionHeader() = MaterialTheme.colorScheme.onSurfaceVariant
}

object AppDrawerItemColors {
    @Composable
    fun recentChatBackground(isSelected: Boolean) =
        if (isSelected) MaterialTheme.colorScheme.surfaceVariant
        else MaterialTheme.colorScheme.surface

    @Composable
    fun recentChatIcon(isSelected: Boolean) =
        if (isSelected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant

    @Composable
    fun recentChatText() = MaterialTheme.colorScheme.onSurface

    @Composable
    fun navigationItemBackground() = MaterialTheme.colorScheme.surface

    @Composable
    fun navigationItemContent() = MaterialTheme.colorScheme.onSurface
}

data class DrawerModelSelection(
    val availableModels: List<LLMModel> = emptyList(),
    val isFetchingModels: Boolean = false,
    val selectedModel: LLMModel? = null,
    val onSelectModel: (LLMModel) -> Unit = {},
    val selectedProvider: LLMProvider = LLMProvider.GEMINI,
    val onSelectProvider: (LLMProvider) -> Unit = {},
    val onRefreshModels: () -> Unit = {},
)

@Composable
fun AppDrawerContent(
    chats: List<Chat>,
    onNavigateToChatHistory: () -> Unit,
    onNewChat: () -> Unit,
    onSelectChat: (Int) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAbout: () -> Unit,
    modifier: Modifier = Modifier,
    newChatButtonModifier: Modifier = Modifier,
    activeChatId: Int? = null,
    drawerWidthFraction: Float = DEFAULT_DRAWER_WIDTH_FRACTION,
    modelSelection: DrawerModelSelection = DrawerModelSelection(),
) {
    ModalDrawerSheet(
        modifier = modifier.fillMaxWidth(drawerWidthFraction),
        drawerContainerColor = AppDrawerColors.drawerBackground(),
        drawerContentColor = AppDrawerColors.drawerContent(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(MaterialTheme.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DrawerHeader()

            NewChatButton(
                onClick = onNewChat,
                modifier = newChatButtonModifier.testTag(AppDrawerTestTags.NEW_CHAT_BUTTON),
            )

            ProviderSelectorSection(
                selectedProvider = modelSelection.selectedProvider,
                onSelectProvider = modelSelection.onSelectProvider,
            )

            ModelSelectorSection(
                availableModels = modelSelection.availableModels,
                isFetchingModels = modelSelection.isFetchingModels,
                selectedModel = modelSelection.selectedModel,
                onSelectModel = modelSelection.onSelectModel,
                onRefreshModels = modelSelection.onRefreshModels,
            )

            RecentChatsHeader()

            HorizontalDivider(
                color = AppDrawerColors.divider(),
            )

            RecentChatsList(
                chats = chats,
                activeChatId = activeChatId,
                onSelectChat = onSelectChat,
                modifier = Modifier.weight(1f),
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = MaterialTheme.spacing.small),
                color = AppDrawerColors.divider(),
            )

            DrawerFooter(
                onNavigateToSettings = onNavigateToSettings,
                onNavigateToAbout = onNavigateToAbout,
                onNavigateToChatHistory = onNavigateToChatHistory,
            )
        }
    }
}

@Composable
private fun ProviderSelectorSection(
    selectedProvider: LLMProvider,
    onSelectProvider: (LLMProvider) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val providers = LLMProvider.entries.filter { it != LLMProvider.EMPTY }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.select_provider),
            style = MaterialTheme.typography.labelMedium,
            color = AppDrawerColors.sectionHeader(),
            modifier = Modifier.padding(
                horizontal = MaterialTheme.spacing.small,
                vertical = MaterialTheme.spacing.extraSmall,
            ),
        )

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(AppDrawerTestTags.PROVIDER_SELECTOR),
                shape = RoundedCornerShape(MaterialTheme.dimensions.smallCornerRadius),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = selectedProvider.simpleName,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null,
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.fillMaxWidth(DROPDOWN_WIDTH_FRACTION),
            ) {
                providers.forEach { provider ->
                    DropdownMenuItem(
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(provider.simpleName)
                                Text(
                                    text = stringResource(
                                        if (provider == LLMProvider.GEMINI) {
                                            R.string.provider_implemented
                                        } else {
                                            R.string.provider_not_implemented
                                        },
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AppDrawerColors.sectionHeader(),
                                )
                            }
                        },
                        onClick = {
                            onSelectProvider(provider)
                            expanded = false
                        },
                        modifier = Modifier.testTag(AppDrawerTestTags.providerOption(provider)),
                    )
                }
            }
        }

        Text(
            text = stringResource(
                if (selectedProvider == LLMProvider.GEMINI) {
                    R.string.provider_implemented
                } else {
                    R.string.provider_not_implemented
                },
            ),
            style = MaterialTheme.typography.labelSmall,
            color = AppDrawerColors.sectionHeader(),
            modifier = Modifier.padding(
                horizontal = MaterialTheme.spacing.small,
                vertical = MaterialTheme.spacing.extraSmall,
            ),
        )
    }
}

@Composable
private fun DrawerHeader(
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = MaterialTheme.spacing.small),
    ) {
        Icon(
            imageVector = Icons.Default.SmartToy,
            contentDescription = null,
            tint = AppDrawerColors.headerIcon(),
            modifier = Modifier.padding(end = MaterialTheme.spacing.small),
        )
        Text(
            text = stringResource(R.string.app_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = AppDrawerColors.headerText(),
        )
    }
}

@Composable
private fun ModelSelectorSection(
    availableModels: List<LLMModel>,
    isFetchingModels: Boolean,
    selectedModel: LLMModel?,
    onSelectModel: (LLMModel) -> Unit,
    onRefreshModels: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.select_model),
            style = MaterialTheme.typography.labelMedium,
            color = AppDrawerColors.sectionHeader(),
            modifier = Modifier.padding(
                horizontal = MaterialTheme.spacing.small,
                vertical = MaterialTheme.spacing.extraSmall,
            ),
        )

        if (isFetchingModels) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = MaterialTheme.spacing.small,
                        vertical = MaterialTheme.spacing.small,
                    )
                    .testTag(AppDrawerTestTags.MODELS_LOADING),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .height(MaterialTheme.spacing.medium)
                        .testTag(AppDrawerTestTags.MODELS_LOADING_INDICATOR),
                    strokeWidth = MaterialTheme.spacing.extraSmall,
                )
                Text(
                    text = stringResource(R.string.fetching_models),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppDrawerColors.sectionHeader(),
                )
            }
        } else if (availableModels.isEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = MaterialTheme.spacing.small,
                        vertical = MaterialTheme.spacing.extraSmall,
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.no_models_available),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppDrawerColors.sectionHeader(),
                    modifier = Modifier.weight(1f),
                )
                androidx.compose.material3.IconButton(
                    onClick = onRefreshModels,
                    modifier = Modifier.testTag(AppDrawerTestTags.REFRESH_MODELS_BUTTON),
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.refresh_models),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { expanded = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(AppDrawerTestTags.MODEL_SELECTOR),
                    shape = RoundedCornerShape(MaterialTheme.dimensions.smallCornerRadius),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = selectedModel?.displayName ?: selectedModel?.name ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null,
                        )
                    }
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.fillMaxWidth(DROPDOWN_WIDTH_FRACTION),
                ) {
                    availableModels.forEach { model ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = model.displayName,
                                    fontWeight = if (model == selectedModel) FontWeight.Bold else FontWeight.Normal,
                                )
                            },
                            onClick = {
                                onSelectModel(model)
                                expanded = false
                            },
                            modifier = Modifier.testTag(AppDrawerTestTags.modelOption(model.name)),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NewChatButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(MaterialTheme.dimensions.buttonHeight),
        colors = ButtonDefaults.buttonColors(
            containerColor = AppDrawerColors.newChatButtonBackground(),
            contentColor = AppDrawerColors.newChatButtonContent(),
        ),
        shape = RoundedCornerShape(MaterialTheme.dimensions.mediumCornerRadius),
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = stringResource(R.string.new_chat),
            modifier = Modifier.padding(end = MaterialTheme.spacing.small),
        )
        Text(
            text = stringResource(R.string.new_chat),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun RecentChatsHeader(
    modifier: Modifier = Modifier,
) {
    Text(
        text = stringResource(R.string.recent_chats),
        style = MaterialTheme.typography.labelMedium,
        color = AppDrawerColors.sectionHeader(),
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = MaterialTheme.spacing.small,
            ),
        textAlign = TextAlign.Start,

    )
}

@Composable
private fun RecentChatsList(
    chats: List<Chat>,
    activeChatId: Int?,
    onSelectChat: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.testTag(AppDrawerTestTags.RECENT_CHATS_LIST),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
    ) {
        items(chats, key = { it.id }) { chat ->
            ChatItemRow(
                chat = chat,
                isSelected = chat.id == activeChatId,
                onClick = { onSelectChat(chat.id) },
            )
        }
    }
}

@Composable
private fun ChatItemRow(
    chat: Chat,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val itemBg = AppDrawerItemColors.recentChatBackground(isSelected)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(MaterialTheme.dimensions.smallCornerRadius))
            .background(itemBg)
            .clickable(onClick = onClick)
            .testTag(AppDrawerTestTags.recentChat(chat.id))
            .padding(
                horizontal = MaterialTheme.spacing.small,
                vertical = MaterialTheme.spacing.small,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Chat,
                contentDescription = null,
                tint = AppDrawerItemColors.recentChatIcon(isSelected),
                modifier = Modifier.padding(end = MaterialTheme.spacing.small),
            )
            Text(
                text = chat.title,
                style = MaterialTheme.typography.bodyMedium,
                color = AppDrawerItemColors.recentChatText(),
                maxLines = CHAT_TITLE_MAX_LINES,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DrawerFooter(
    onNavigateToSettings: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToChatHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        NavigationDrawerItem(
            label = { Text(stringResource(R.string.settings)) },
            icon = { Icon(Icons.Default.Settings, contentDescription = null) },
            selected = false,
            onClick = onNavigateToSettings,
            modifier = Modifier.testTag(AppDrawerTestTags.SETTINGS_ITEM),
            colors = NavigationDrawerItemDefaults.colors(
                unselectedContainerColor = AppDrawerItemColors.navigationItemBackground(),
                unselectedIconColor = AppDrawerItemColors.navigationItemContent(),
                unselectedTextColor = AppDrawerItemColors.navigationItemContent(),
            ),
        )

        NavigationDrawerItem(
            label = { Text(stringResource(R.string.about)) },
            icon = { Icon(Icons.Default.Info, contentDescription = null) },
            selected = false,
            onClick = onNavigateToAbout,
            modifier = Modifier.testTag(AppDrawerTestTags.ABOUT_ITEM),
            colors = NavigationDrawerItemDefaults.colors(
                unselectedContainerColor = AppDrawerItemColors.navigationItemBackground(),
                unselectedIconColor = AppDrawerItemColors.navigationItemContent(),
                unselectedTextColor = AppDrawerItemColors.navigationItemContent(),
            ),
        )

        NavigationDrawerItem(
            label = { Text(stringResource(R.string.chat_history)) },
            icon = { Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null) },
            selected = false,
            onClick = onNavigateToChatHistory,
            modifier = Modifier.testTag(AppDrawerTestTags.CHAT_HISTORY_ITEM),
            colors = NavigationDrawerItemDefaults.colors(
                unselectedContainerColor = AppDrawerItemColors.navigationItemBackground(),
                unselectedIconColor = AppDrawerItemColors.navigationItemContent(),
                unselectedTextColor = AppDrawerItemColors.navigationItemContent(),
            ),
        )
    }
}

@Suppress("UnusedPrivateMember")
@ThemePreviews
@Preview
@Composable
private fun AppDrawerContentPreview(
    @PreviewParameter(DynamicColorProvider::class)
    dynamicColor: Boolean,
) {
    val sampleChats = listOf(
        Chat(1, "Jetpack Compose Navigation"),
        Chat(2, "Coroutines and StateFlow"),
        Chat(3, "DataStore vs Room"),
    )
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        AppDrawerContent(
            chats = sampleChats,
            onNewChat = {},
            onSelectChat = { _ -> },
            onNavigateToSettings = {},
            onNavigateToAbout = {},
            onNavigateToChatHistory = {},
        )
    }
}
