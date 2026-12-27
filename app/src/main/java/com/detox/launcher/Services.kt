package com.detox.launcher

import android.accessibilityservice.AccessibilityService
import android.app.admin.DeviceAdminReceiver
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

class DetoxAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == packageName) return
        val profile = Store.activeProfile(this) ?: return
        val allowed = Store.allowedPackages(this)
        val systemOk = pkg.startsWith("com.android.systemui") || pkg == "android"
        val settingsBlocked = Store.activeStrict(this) && Store.getBool(this, "adv_block_settings", false) &&
            (pkg == "com.android.settings" || pkg.contains("packageinstaller"))
        if ((!allowed.contains(pkg) && !systemOk) || settingsBlocked) {
            startActivity(Intent(this, BlockActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                putExtra("pkg", pkg); putExtra("profile", profile)
            })
        }
    }
    override fun onInterrupt() {}
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Sessão ativa continua valendo pelo horário salvo; nada a religar aqui na v0.1.
    }
}

class AdminReceiver : DeviceAdminReceiver()
