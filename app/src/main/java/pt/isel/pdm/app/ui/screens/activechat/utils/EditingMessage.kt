package pt.isel.pdm.app.ui.screens.activechat.utils

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import pt.isel.pdm.app.ui.theme.DynamicColorProvider
import pt.isel.pdm.app.ui.theme.PDMAssignmentTheme
import pt.isel.pdm.app.ui.theme.ThemePreviews
import pt.isel.pdm.app.ui.theme.dimensions
import pt.isel.pdm.app.ui.theme.spacing
import pt.isel.pdm.core.Message


@Composable
fun InteractiveMessageBubble(
    text: String,
    isUser: Boolean,
    isSelected: Boolean,
    isAnySelected: Boolean,
    onLongPress: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
    modifierText: Modifier = Modifier,
    isAnimated: Boolean = false,
    onAnimationComplete: () -> Unit = {},
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.30f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "bubble_scale",
    )

    val dimOthers = isAnySelected && !isSelected

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (dimOthers) 0.35f else 1f),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
    ) {
        val bubbleAndActionsModifier = Modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
            transformOrigin = if (isUser) {
                TransformOrigin(pivotFractionX = 1f, pivotFractionY = 0.5f)
            } else {
                TransformOrigin(pivotFractionX = 0f, pivotFractionY = 0.5f)
            }
        }

        Column(
            modifier = bubbleAndActionsModifier,
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
        ) {
            AnimatedVisibility(
                visible = isSelected && isUser,
                enter = fadeIn() + scaleIn(
                    initialScale = 0.85f,
                    transformOrigin = TransformOrigin(1f, 1f),
                ),
                exit = fadeOut() + scaleOut(
                    targetScale = 0.85f,
                    transformOrigin = TransformOrigin(1f, 1f),
                ),
            ) {
                BubbleActionRow(
                    onEditClick = onEditClick,
                    onDeleteClick = onDeleteClick,
                )
            }

            val bubbleModifier = if (isUser) {
                Modifier.combinedClickable(
                    onClick = {},
                    onLongClick = onLongPress,
                )
            } else {
                Modifier
            }

            MessageBubble(
                text = text,
                isUser = isUser,
                modifier = bubbleModifier,
                modifierText = modifierText,
                isAnimated = isAnimated,
                onAnimationComplete = onAnimationComplete,
            )
        }
    }
}


@Composable
private fun BubbleActionRow(
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        tonalElevation = 4.dp,
        shadowElevation = 6.dp,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MaterialTheme.spacing.medium, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(role = Role.Button, onClick = onEditClick)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Editar mensagem",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Editar",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(role = Role.Button, onClick = onDeleteClick)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Apagar mensagem",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Apagar",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
fun EditingMessageBubble(
    message: Message.MessageUser,
    onDismiss: () -> Unit,
    onSendEdit: (Message.MessageUser, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var draftText by remember(message) { mutableStateOf(message.content) }
    val canSend = draftText.isNotBlank() && draftText.trim() != message.content.trim()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.75f))
            .clickable(
                onClick = onDismiss,
            )
            .imePadding()
            .navigationBarsPadding()
            .padding(MaterialTheme.spacing.medium),
    ) {

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
            shape = RoundedCornerShape(MaterialTheme.dimensions.cornerRadius),
            tonalElevation = 8.dp,
            shadowElevation = 10.dp,
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.medium),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Editar mensagem",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cancelar edição",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
                ) {
                    OutlinedTextField(
                        value = draftText,
                        onValueChange = { draftText = it },
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(min = 120.dp),
                        placeholder = { Text("Escreve a nova mensagem...") },
                        maxLines = 5,
                        shape = RoundedCornerShape(MaterialTheme.dimensions.cornerRadius),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        ),
                    )

                    Surface(
                        shape = CircleShape,
                        color = if (canSend) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        modifier = Modifier.size(48.dp),
                    ) {
                        IconButton(
                            onClick = {
                                if (canSend) {
                                    onSendEdit(message, draftText.trim())
                                }
                            },
                            enabled = canSend,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Enviar mensagem editada",
                                tint = if (canSend) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}


@ThemePreviews
@Preview
@Composable
private fun InteractiveMessageBubbleSelectedPreview(
    @PreviewParameter(DynamicColorProvider::class) dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.medium),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            ) {
                InteractiveMessageBubble(
                    text = "Posso usar animateFloatAsState com spring numa bolha selecionada?",
                    isUser = true,
                    isSelected = true,
                    isAnySelected = true,
                    onLongPress = {},
                    onEditClick = {},
                    onDeleteClick = {},
                )

                InteractiveMessageBubble(
                    text = "Sim! Com spring consegues um efeito de escala suave e natural.",
                    isUser = false,
                    isSelected = false,
                    isAnySelected = true,
                    onLongPress = {},
                    onEditClick = {},
                    onDeleteClick = {},
                )
            }
        }
    }
}

@ThemePreviews
@Preview
@Composable
private fun InteractiveMessageBubbleNormalPreview(
    @PreviewParameter(DynamicColorProvider::class) dynamicColor: Boolean,
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.medium),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            ) {
                InteractiveMessageBubble(
                    text = "Olá! Preciso de ajuda com o ecrã de chat.",
                    isUser = true,
                    isSelected = false,
                    isAnySelected = false,
                    onLongPress = {},
                    onEditClick = {},
                    onDeleteClick = {},
                )

                InteractiveMessageBubble(
                    text = "Claro, diz-me o que queres implementar.",
                    isUser = false,
                    isSelected = false,
                    isAnySelected = false,
                    onLongPress = {},
                    onEditClick = {},
                    onDeleteClick = {},
                )
            }
        }
    }
}

@ThemePreviews
@Preview
@Composable
private fun EditingMessageBubblePreview(
    @PreviewParameter(DynamicColorProvider::class) dynamicColor: Boolean,
) {
    val sampleUserMessage = Message.MessageUser(
        content = "Quero alterar o texto desta mensagem antes de reenviar.",
        chatId = 1,
    )

    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        EditingMessageBubble(
            message = sampleUserMessage,
            onDismiss = {},
            onSendEdit = { _, _ -> },
        )
    }
}