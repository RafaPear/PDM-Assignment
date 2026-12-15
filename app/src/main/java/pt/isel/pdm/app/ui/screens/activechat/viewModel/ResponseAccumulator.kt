package pt.isel.pdm.app.ui.screens.activechat.viewModel

import pt.isel.pdm.core.llm.LLMError
import pt.isel.pdm.core.llm.LLMResult
import pt.isel.pdm.utils.Either

internal class ResponseAccumulator {
    private val text = StringBuilder()

    var error: LLMError? = null
        private set

    val isEmpty: Boolean get() = text.isEmpty()

    fun accept(result: LLMResult<String>) {
        when (result) {
            is Either.Success -> text.append(result.value)
            is Either.Failure -> error = result.value
        }
    }

    fun text(): String = text.toString()
}
