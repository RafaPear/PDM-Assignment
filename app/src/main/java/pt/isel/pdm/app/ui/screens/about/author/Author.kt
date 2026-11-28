package pt.isel.pdm.app.ui.screens.about.author

import androidx.annotation.StringRes
import pt.isel.pdm.R

/**
 * UI Data Model representing an author/participant of the project.
 * Uses Android string resource IDs to prevent hardcoded text strings.
 */
data class Author(
    @param:StringRes val nameRes: Int,
    @param:StringRes val numberRes: Int,
    @param:StringRes val githubUsernameRes: Int,
) {
    companion object {
        val DEFAULT_AUTHORS = listOf(
            Author(
                nameRes = R.string.author_gustavo_name,
                numberRes = R.string.author_gustavo_number,
                githubUsernameRes = R.string.author_gustavo_github,
            ),
            Author(
                nameRes = R.string.author_ian_name,
                numberRes = R.string.author_ian_number,
                githubUsernameRes = R.string.author_ian_github,
            ),
            Author(
                nameRes = R.string.author_rafael_name,
                numberRes = R.string.author_rafael_number,
                githubUsernameRes = R.string.author_rafael_github,
            ),
        )
    }
}

/**
 * Helper function to compute avatar URL from GitHub username.
 */
internal fun getAvatarUrl(githubUsername: String): String = "https://github.com/$githubUsername.png"
