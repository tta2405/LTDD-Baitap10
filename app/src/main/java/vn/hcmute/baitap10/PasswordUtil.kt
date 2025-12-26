package vn.hcmute.baitap10


import java.security.MessageDigest

object PasswordUtil {
    fun sha256(input: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        return md.digest(input.toByteArray()).joinToString("") { "%02x".format(it) }
    }
}
