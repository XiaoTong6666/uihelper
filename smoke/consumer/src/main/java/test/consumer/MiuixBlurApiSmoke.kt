package test.consumer

import androidx.compose.runtime.Composable
import io.github.xiaotong6666.uihelper.miuix.effect.MiuixBlurredChrome
import io.github.xiaotong6666.uihelper.miuix.effect.rememberMiuixBlurBackdrop
import top.yukonga.miuix.kmp.blur.LayerBackdrop

// Compile this against the published uihelper AAR without declaring miuix-blur in the consumer.
@Suppress("ktlint:standard:function-naming")
@Composable
internal fun MiuixBlurApiSmoke(content: @Composable () -> Unit) {
    val backdrop: LayerBackdrop? = rememberMiuixBlurBackdrop()
    MiuixBlurredChrome(backdrop = backdrop, content = content)
}
