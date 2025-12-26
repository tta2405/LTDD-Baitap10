package vn.hcmute.baitap10

import android.content.Context

object Session {
    private const val PREF = "session"
    private const val KEY_UID = "userId"

    fun setUserId(ctx: Context, userId: Long) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .edit().putLong(KEY_UID, userId).apply()
    }

    fun getUserId(ctx: Context): Long =
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getLong(KEY_UID, -1)

    fun clear(ctx: Context) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().clear().apply()
    }
}
