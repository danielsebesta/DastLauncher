package dev.sebesta.dastlauncher.feature.home.dastbutton

internal data class DastLocal(
    val torch: TorchState = TorchState(),
    val capabilities: DastButtonCapabilities = DastButtonCapabilities(),
    val chooserOpen: Boolean = false,
) {
    val coversHome: Boolean get() = chooserOpen

    fun afterStop() = DastLocal(torch = torch, capabilities = capabilities)

    fun closed() = copy(chooserOpen = false)
}
