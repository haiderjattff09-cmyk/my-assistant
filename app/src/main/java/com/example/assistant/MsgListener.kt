package com.example.assistant

import android.app.Notification
import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class MsgListener : NotificationListenerService() {
    companion object {
        var action: Notification.Action? = null
        var draft = ""
        val apps = setOf(
            "com.whatsapp", "com.google.android.apps.messaging",
            "com.samsung.android.messaging", "com.android.mms"
        )

        fun send(ctx: Context) {
            val a = action ?: return
            val ri = a.remoteInputs?.firstOrNull() ?: return
            val b = Bundle().apply { putCharSequence(ri.resultKey, draft) }
            val i = Intent()
            RemoteInput.addResultsToIntent(a.remoteInputs, i, b)
            a.actionIntent.send(ctx, 0, i)
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName !in apps) return
        val n = sbn.notification
        val act = n.actions?.firstOrNull { it.remoteInputs != null } ?: return
        val who = n.extras.getString(Notification.EXTRA_TITLE) ?: return
        val txt = n.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: return
        val prefs = getSharedPreferences("p", 0)
        val key = prefs.getString("key", "") ?: ""
        if (key.isEmpty()) return
        Thread {
            val r = Claude.ask(
                key,
                "Tum mera personal assistant ho. Neeche aaye message ka chhota, dostana jawab likho, usi zubaan mein jis mein message hai. Sirf jawab likho.",
                "$who: $txt"
            )
            action = act; draft = r
            prefs.edit().putString("last", "$who: $txt\n\nDraft jawab:\n$r").apply()
        }.start()
    }
}
