# DastLauncher's own R8 rules. The libraries ship their consumer rules (Hilt, Room, DataStore, kotlinx.serialization,
# Coil), and the manifest keeps the activities, services, receivers and widget providers, so nothing is needed here
# yet. Add a rule only with a comment that names the reflection or JNI access it protects.
