package rinn.rei.mihane.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class ProxiesResponse(
    val proxies: Map<String, ProxyNode> = emptyMap(),
)

@Serializable
data class GroupsResponse(
    val proxies: List<ProxyNode> = emptyList(),
)
