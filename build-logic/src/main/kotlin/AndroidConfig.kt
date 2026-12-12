import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.kotlin.dsl.assign
import org.gradle.kotlin.dsl.configure

internal fun Project.configureAndroid(android: CommonExtension) {
    android.compileSdk {
        version = release(libs.versionNumber("androidCompileSdk")) {
            minorApiLevel = libs.versionNumber("androidCompileSdkMinor")
        }
    }
    android.defaultConfig.minSdk = libs.versionNumber("androidMinSdk")
    android.lint.apply {
        abortOnError = true
        lintConfig = rootProject.file("config/lint/lint.xml")
        // CI fails on any warning; local builds only report them so work in progress is not blocked.
        warningsAsErrors = providers.environmentVariable("CI").isPresent
    }
    configureJavaToolchain()
}

internal fun Project.configureJavaToolchain() {
    extensions.configure<JavaPluginExtension> {
        toolchain.languageVersion = JavaLanguageVersion.of(libs.versionNumber("jvmToolchain"))
    }
}
