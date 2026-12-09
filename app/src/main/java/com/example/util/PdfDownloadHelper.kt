package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.model.ProposalExample
import java.io.File
import java.io.FileOutputStream

object PdfDownloadHelper {

    data class DownloadResult(
        val success: Boolean,
        val fileUri: Uri?,
        val displayLocation: String,
        val errorMessage: String? = null
    )

    fun getSafeFileName(proposal: ProposalExample): String {
        return if (proposal.fileName.endsWith(".pdf", ignoreCase = true)) {
            proposal.fileName
        } else {
            "${proposal.fileName}.pdf"
        }
    }

    fun prepareInternalPdfFile(context: Context, proposal: ProposalExample): File {
        val safeFileName = getSafeFileName(proposal)
        val pdfDir = File(context.filesDir, "pdfs").apply { if (!exists()) mkdirs() }
        val internalFile = File(pdfDir, safeFileName)
        val assetPath = proposal.assetPath?.takeIf { it.isNotBlank() }

        if (assetPath != null) {
            context.assets.open(assetPath).use { input ->
                FileOutputStream(internalFile).use { out ->
                    input.copyTo(out)
                }
            }
        } else {
            val generatedPdf = createPdfDocument(proposal)
            try {
                FileOutputStream(internalFile).use { out ->
                    generatedPdf.writeTo(out)
                }
            } finally {
                generatedPdf.close()
            }
        }
        return internalFile
    }

    fun generateAndSaveProposalPdf(context: Context, proposal: ProposalExample): DownloadResult {
        return try {
            val safeFileName = getSafeFileName(proposal)
            val internalFile = prepareInternalPdfFile(context, proposal)

            // Also save to public Downloads folder on Android 10+ (API 29+) via MediaStore
            var publicUri: Uri? = null
            var displayPath = "Folder Download/$safeFileName"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, safeFileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/InkubasiUNNES")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                val itemUri = resolver.insert(collection, values)
                if (itemUri != null) {
                    resolver.openOutputStream(itemUri)?.use { out ->
                        internalFile.inputStream().use { input ->
                            input.copyTo(out)
                        }
                    }
                    values.clear()
                    values.put(MediaStore.Downloads.IS_PENDING, 0)
                    resolver.update(itemUri, values, null, null)
                    publicUri = itemUri
                    displayPath = "Downloads/InkubasiUNNES/$safeFileName"
                }
            } else {
                @Suppress("DEPRECATION")
                val downloadsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                if (downloadsDir != null) {
                    if (!downloadsDir.exists()) downloadsDir.mkdirs()
                    val destFile = File(downloadsDir, safeFileName)
                    internalFile.copyTo(destFile, overwrite = true)
                    displayPath = destFile.absolutePath
                }
            }

            val providerUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                internalFile
            )

            DownloadResult(
                success = true,
                fileUri = providerUri ?: publicUri,
                displayLocation = displayPath
            )
        } catch (e: Exception) {
            DownloadResult(
                success = false,
                fileUri = null,
                displayLocation = "",
                errorMessage = e.localizedMessage ?: "Gagal menyimpan file PDF"
            )
        }
    }

    fun openPdfWithSystemViewer(context: Context, uri: Uri): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Buka Dokumen PDF"))
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun createPdfDocument(proposal: ProposalExample): PdfDocument {
        val document = PdfDocument()
        val pageWidth = 595 // A4 width in points (72 dpi)
        val pageHeight = 842 // A4 height in points

        val titlePaint = Paint().apply {
            color = Color.rgb(30, 58, 138) // UNNES Blue
            textSize = 18f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val subtitlePaint = Paint().apply {
            color = Color.rgb(79, 70, 229)
            textSize = 13f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val sectionPaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            textSize = 13f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(30, 41, 59)
            textSize = 11.5f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }
        val metaPaint = Paint().apply {
            color = Color.rgb(100, 116, 139)
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val linePaint = Paint().apply {
            color = Color.rgb(245, 158, 11) // UNNES Gold
            strokeWidth = 2.5f
        }

        // Page 1: Cover & Ringkasan
        val page1Info = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page1 = document.startPage(page1Info)
        val canvas1 = page1.canvas

        var y = 72f
        val leftMargin = 72f // 1 inch / standard margin
        val contentWidth = pageWidth - 130f

        canvas1.drawText("UNIVERSITAS NEGERI SEMARANG (UNNES)", leftMargin, y, metaPaint)
        y += 18f
        canvas1.drawText("INKUBASI KOMPETISI BELMAWA PUSPRESNAS", leftMargin, y, subtitlePaint)
        y += 12f
        canvas1.drawLine(leftMargin, y, pageWidth - 58f, y, linePaint)
        y += 32f

        y = drawWrappedText(canvas1, proposal.title, leftMargin, y, contentWidth, titlePaint, 22f)
        y += 12f
        canvas1.drawText("Skema / Kategori: ${proposal.schemeBadge}  |  Tahun: ${proposal.year}", leftMargin, y, metaPaint)
        y += 16f
        canvas1.drawText("Capaian / Status: ${proposal.achievementBadge}", leftMargin, y, metaPaint)
        y += 16f
        canvas1.drawText("Penyusun: ${proposal.authors}", leftMargin, y, metaPaint)
        y += 28f

        canvas1.drawText("RINGKASAN & KETENTUAN DOKUMEN", leftMargin, y, sectionPaint)
        y += 18f
        y = drawWrappedText(canvas1, proposal.summary, leftMargin, y, contentWidth, bodyPaint, 16f)
        y += 22f

        proposal.sections.take(2).forEach { (secTitle, secBody) ->
            canvas1.drawText(secTitle, leftMargin, y, sectionPaint)
            y += 16f
            y = drawWrappedText(canvas1, secBody, leftMargin, y, contentWidth, bodyPaint, 16f)
            y += 20f
        }

        canvas1.drawText("Halaman 1 - Dokumen Resmi Inkubasi Belmawa UNNES", leftMargin, pageHeight - 40f, metaPaint)
        document.finishPage(page1)

        // Page 2: Lanjutan Sistematika & Ketentuan Pusat
        if (proposal.sections.size > 2) {
            val page2Info = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 2).create()
            val page2 = document.startPage(page2Info)
            val canvas2 = page2.canvas
            var y2 = 72f

            canvas2.drawText(proposal.title.take(55), leftMargin, y2, metaPaint)
            y2 += 10f
            canvas2.drawLine(leftMargin, y2, pageWidth - 58f, y2, linePaint)
            y2 += 28f

            proposal.sections.drop(2).forEach { (secTitle, secBody) ->
                if (y2 < pageHeight - 100f) {
                    canvas2.drawText(secTitle, leftMargin, y2, sectionPaint)
                    y2 += 16f
                    y2 = drawWrappedText(canvas2, secBody, leftMargin, y2, contentWidth, bodyPaint, 16f)
                    y2 += 20f
                }
            }

            canvas2.drawText("Halaman 2 - Dokumen Resmi Inkubasi Belmawa UNNES", leftMargin, pageHeight - 40f, metaPaint)
            document.finishPage(page2)
        }

        return document
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint,
        lineHeight: Float
    ): Float {
        var y = startY
        val paragraphs = text.split("\n")
        for (para in paragraphs) {
            val words = para.split(" ")
            var line = StringBuilder()
            for (word in words) {
                val testLine = if (line.isEmpty()) word else "$line $word"
                if (paint.measureText(testLine) > maxWidth) {
                    canvas.drawText(line.toString(), x, y, paint)
                    y += lineHeight
                    line = StringBuilder(word)
                } else {
                    line = StringBuilder(testLine)
                }
            }
            if (line.isNotEmpty()) {
                canvas.drawText(line.toString(), x, y, paint)
                y += lineHeight
            }
        }
        return y
    }
}
