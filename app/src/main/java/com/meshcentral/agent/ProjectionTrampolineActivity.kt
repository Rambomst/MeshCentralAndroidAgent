package com.meshcentral.agent

import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.content.ActivityNotFoundException
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class ProjectionTrampolineActivity : AppCompatActivity() {
    private var requestId: String? = null

    private val launcher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val id = requestId
        if (id != null && AgentController.isDesktopSessionAuthorized(id)) {
            if (result.resultCode == RESULT_OK && result.data != null) {
                ContextCompat.startForegroundService(
                    this,
                    ScreenCaptureService.getStartIntent(this, result.resultCode, result.data, id)
                )
            } else {
                AgentController.cancelDesktopSession(id)
            }
        }
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestId = savedInstanceState?.getString("requestId") ?: intent.getStringExtra("startProjectionFor")
        val id = requestId
        if (savedInstanceState != null) return
        if (id == null || !AgentController.isDesktopSessionAuthorized(id) || AgentController.isRemoteDesktopRunning()) {
            finish()
            return
        }
        try {
            val manager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            launcher.launch(manager.createScreenCaptureIntent())
        } catch (ex: ActivityNotFoundException) {
            AgentController.cancelDesktopSession(id)
            finish()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("requestId", requestId)
        super.onSaveInstanceState(outState)
    }
}