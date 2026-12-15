package pt.isel.pdm.app.ui.screens.activechat.viewModel.models

import pt.isel.pdm.core.llm.LLMClient
import pt.isel.pdm.core.llm.LLMModel
import pt.isel.pdm.core.llm.LLMProvider

data class ActiveModelContext(
    val model: LLMModel? = null,
    val provider: LLMProvider? = model?.provider,
    val client: LLMClient? = null,
) {
    fun check(): Pair<LLMModel, LLMClient>? =
        if (model != null && client != null) model to client else null
}
