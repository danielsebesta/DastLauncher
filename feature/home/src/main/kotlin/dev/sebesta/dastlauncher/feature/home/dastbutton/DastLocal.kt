package dev.sebesta.dastlauncher.feature.home.dastbutton

/**
 * The Dast Button's part of home's local state: the torch and what the device can run, and the chooser over home.
 * Memory only.
 */
internal data class DastLocal(
    val torch: TorchState = TorchState(),
    val capabilities: DastButtonCapabilities = DastButtonCapabilities(),
    val chooserOpen: Boolean = false,
) {
    /** The chooser is over home: a Home press closes it before it runs any binding. */
    val coversHome: Boolean get() = chooserOpen

    /** What survives home leaving the foreground: what the device can do, which the next start reads again. */
    fun afterStop() = DastLocal(torch = torch, capabilities = capabilities)

    fun closed() = copy(chooserOpen = false)
}
