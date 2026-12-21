package test.consumer

import androidx.compose.runtime.Composable
import io.github.xiaotong6666.uihelper.dialog.AdaptiveSceneDecisionDialog
import io.github.xiaotong6666.uihelper.dialog.AdaptiveSceneDialogHost
import io.github.xiaotong6666.uihelper.dialog.UpdatePromptDialog
import io.github.xiaotong6666.uihelper.dialog.rememberAdaptiveSceneDecisionState

// An independent AAR consumer needs no direct MIUIX or Glasmio dependency for this scene API.
@Composable
internal fun sceneDialogApiSmoke(content: @Composable () -> Unit) {
    val decisionState = rememberAdaptiveSceneDecisionState(show = false)
    AdaptiveSceneDialogHost(active = false, content = content) {
        AdaptiveSceneDecisionDialog(
            show = false,
            state = decisionState,
            title = "Decision",
            message = "Choose one option.",
            confirmLabel = "Accept",
            dismissLabel = "Decline",
            onConfirm = {},
            onDismissButton = {},
            onDismissRequest = {},
        )
        UpdatePromptDialog(
            show = false,
            title = "Update",
            summary = "An update is available.",
            metadata = emptyList(),
            changesTitle = "Changes",
            changes = emptyList(),
            dismissLabel = "Later",
            confirmLabel = "Continue",
            onDismiss = {},
            onConfirm = {},
        )
    }
}
