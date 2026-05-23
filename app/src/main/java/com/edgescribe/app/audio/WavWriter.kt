package com.edgescribe.app.audio

import java.io.RandomAccessFile

object WavWriter {
    fun rewriteHeader(
        path: String,
        pcmDataLength: Long,
        sampleRate: Int,
        channels: Short,
        bitsPerSample: Short
    ) {
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = (channels * bitsPerSample / 8).toShort()
        RandomAccessFile(path, "rw").use { file ->
            file.seek(0)
            file.writeBytes("RIFF")
            file.writeInt(Integer.reverseBytes((pcmDataLength + 36).toInt()))
            file.writeBytes("WAVE")
            file.writeBytes("fmt ")
            file.writeInt(Integer.reverseBytes(16))
            file.writeShort(java.lang.Short.reverseBytes(1.toShort()).toInt())
            file.writeShort(java.lang.Short.reverseBytes(channels).toInt())
            file.writeInt(Integer.reverseBytes(sampleRate))
            file.writeInt(Integer.reverseBytes(byteRate))
            file.writeShort(java.lang.Short.reverseBytes(blockAlign).toInt())
            file.writeShort(java.lang.Short.reverseBytes(bitsPerSample).toInt())
            file.writeBytes("data")
            file.writeInt(Integer.reverseBytes(pcmDataLength.toInt()))
        }
    }
}

