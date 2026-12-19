package dev.sebesta.dastlauncher.core.model

public data class AndroidCapabilities(
    public val sdkInt: Int,
    public val targetSdkInt: Int,
    public val smallestWidthDp: Int,
    public val isAtOrAboveMinSdk: Boolean,
    public val supportsConversationBubbles: Boolean,
    public val supportsAppFunctions: Boolean,
    public val supportsLiveUpdates: Boolean,
    public val supportsMetricStyle: Boolean,
    public val supportsPredictiveBackProgress: Boolean,
    public val predictiveBackEnabledByDefault: Boolean,
    public val supportsThemedIconMonochromeLayer: Boolean,
    public val automaticThemedIconsPossible: Boolean,
    public val isLargeScreen: Boolean,
    public val orientationRestrictionsIgnoredOnLargeScreen: Boolean,
    public val largeScreenResizabilityOptOutAvailable: Boolean,
    public val edgeToEdgeEnforced: Boolean,
    public val edgeToEdgeOptOutEffective: Boolean,
    public val platformSupports16KbPageSizeDevices: Boolean,
    public val supportsRemoteViewsApi31Additions: Boolean,
) {
    public companion object {
        public const val MIN_SDK: Int = 29

        public const val DEFAULT_TARGET_SDK: Int = 37

        public const val LARGE_SCREEN_SMALLEST_WIDTH_DP: Int = 600

        public fun from(
            sdkInt: Int,
            smallestWidthDp: Int,
            targetSdkInt: Int = DEFAULT_TARGET_SDK,
        ): AndroidCapabilities {
            require(sdkInt >= 0) { "sdkInt must not be negative: $sdkInt" }
            require(targetSdkInt >= 0) { "targetSdkInt must not be negative: $targetSdkInt" }
            require(smallestWidthDp >= 0) { "smallestWidthDp must not be negative: $smallestWidthDp" }

            val isLargeScreen = smallestWidthDp >= LARGE_SCREEN_SMALLEST_WIDTH_DP
            val edgeToEdgeEnforced = sdkInt >= 35 && targetSdkInt >= 35

            return AndroidCapabilities(
                sdkInt = sdkInt,
                targetSdkInt = targetSdkInt,
                smallestWidthDp = smallestWidthDp,
                isAtOrAboveMinSdk = sdkInt >= MIN_SDK,
                supportsConversationBubbles = sdkInt >= 30,
                supportsAppFunctions = sdkInt >= 36,
                supportsLiveUpdates = sdkInt >= 36,
                supportsMetricStyle = sdkInt >= 37,
                supportsPredictiveBackProgress = sdkInt >= 34,
                predictiveBackEnabledByDefault = sdkInt >= 36 && targetSdkInt >= 36,
                supportsThemedIconMonochromeLayer = sdkInt >= 33,
                automaticThemedIconsPossible = sdkInt >= 36,
                isLargeScreen = isLargeScreen,
                orientationRestrictionsIgnoredOnLargeScreen =
                isLargeScreen && sdkInt >= 36 && targetSdkInt >= 36,
                largeScreenResizabilityOptOutAvailable =
                isLargeScreen && sdkInt >= 36 && targetSdkInt == 36,
                edgeToEdgeEnforced = edgeToEdgeEnforced,
                edgeToEdgeOptOutEffective = edgeToEdgeEnforced && sdkInt == 35,
                platformSupports16KbPageSizeDevices = sdkInt >= 35,
                supportsRemoteViewsApi31Additions = sdkInt >= 31,
            )
        }
    }
}
