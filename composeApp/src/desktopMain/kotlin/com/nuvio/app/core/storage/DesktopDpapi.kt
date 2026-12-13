package com.nuvio.app.core.storage

import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.Structure
import com.sun.jna.win32.StdCallLibrary
import com.sun.jna.win32.W32APIOptions

/** Windows' per-user encryption (DPAPI): only this Windows account on this PC can open the result. */
internal object DesktopDpapi {
    @Structure.FieldOrder("size", "data")
    class Blob : Structure() {
        @JvmField var size: Int = 0
        @JvmField var data: Pointer? = null
    }

    @Suppress("FunctionName")
    private interface Crypt32 : StdCallLibrary {
        fun CryptProtectData(input: Blob, description: String?, entropy: Blob?, reserved: Pointer?, prompt: Pointer?, flags: Int, output: Blob): Boolean
        fun CryptUnprotectData(input: Blob, description: Pointer?, entropy: Blob?, reserved: Pointer?, prompt: Pointer?, flags: Int, output: Blob): Boolean
    }

    @Suppress("FunctionName")
    private interface Kernel32 : StdCallLibrary {
        fun LocalFree(memory: Pointer): Pointer?
    }

    private const val UI_FORBIDDEN = 1
    private val crypt32 by lazy { Native.load("crypt32", Crypt32::class.java, W32APIOptions.UNICODE_OPTIONS) }
    private val kernel32 by lazy { Native.load("kernel32", Kernel32::class.java) }

    fun seal(plain: ByteArray): ByteArray = run(plain) { input, output ->
        crypt32.CryptProtectData(input, null, null, null, null, UI_FORBIDDEN, output)
    }

    fun open(sealed: ByteArray): ByteArray = run(sealed) { input, output ->
        crypt32.CryptUnprotectData(input, null, null, null, null, UI_FORBIDDEN, output)
    }

    private fun run(bytes: ByteArray, call: (Blob, Blob) -> Boolean): ByteArray {
        require(bytes.isNotEmpty())
        val memory = com.sun.jna.Memory(bytes.size.toLong()).apply { write(0, bytes, 0, bytes.size) }
        val input = Blob().apply { size = bytes.size; data = memory }
        val output = Blob()
        check(call(input, output)) { "Windows could not encrypt or open the saved settings" }
        val result = checkNotNull(output.data)
        return try {
            result.getByteArray(0, output.size)
        } finally {
            kernel32.LocalFree(result)
        }
    }
}
