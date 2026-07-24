/**
 * ChunkReader.kt
 *
 * Author      : Amit Kundu
 * Created On  : 24/07/2026
 *
 * Description :
 * Part of the project codebase. This file contributes to the overall
 * functionality and follows standard coding practices and architecture.
 *
 * Notes :
 * Ensure changes are consistent with project guidelines and maintain
 * code readability and quality.
 */

package com.amit_kundu_io.home.videoUpload.ChunkReader

import java.io.File

object ChunkReader {

    const val CHUNK_SIZE = 10 * 1024 * 1024 //10MB

    fun read(file: File): Sequence<ByteArray> = sequence {

        file.inputStream().buffered().use { input ->

            val buffer = ByteArray(CHUNK_SIZE)

            while (true) {

                val bytesRead = input.read(buffer)

                if (bytesRead <= 0) break

                yield(buffer.copyOf(bytesRead))
            }
        }
    }
}