package rinn.rei.mihane.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class DelayResult(
    val delay: Int = 0,
) {
    companion object {
        const val TIMEOUT = -1
        const val FAILED = -2
    }
}
