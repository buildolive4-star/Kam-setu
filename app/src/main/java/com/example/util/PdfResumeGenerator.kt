package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.model.ResumeData
import com.example.model.ResumeTemplate
import java.io.File
import java.io.FileOutputStream

object PdfResumeGenerator {

    fun generateAndShareResume(context: Context, resume: ResumeData): Result<File> = runCatching {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        val accentColor = when (resume.selectedTemplate) {
            ResumeTemplate.CLASSIC_BLUE -> Color.parseColor("#155EEF")
            ResumeTemplate.MODERN_EMERALD -> Color.parseColor("#059669")
            ResumeTemplate.EXECUTIVE_MINIMAL -> Color.parseColor("#0F172A")
        }

        val headerBgPaint = Paint().apply { color = accentColor }
        canvas.drawRect(0f, 0f, 595f, 118f, headerBgPaint)

        val namePaint = Paint().apply {
            color = Color.WHITE
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val subHeaderPaint = Paint().apply {
            color = Color.parseColor("#E2E8F0")
            textSize = 11.5f
            isAntiAlias = true
        }
        canvas.drawText(resume.fullName.ifBlank { "Candidate Name" }, 36f, 50f, namePaint)
        canvas.drawText(
            "+91 ${resume.phone}  |  ${resume.email}  |  ${resume.city}",
            36f,
            78f,
            subHeaderPaint
        )
        canvas.drawText(
            "Template: ${resume.selectedTemplate.title}  •  Generated via KaamSetu",
            36f,
            100f,
            subHeaderPaint
        )

        val sectionPaint = Paint().apply {
            color = accentColor
            textSize = 13.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 1f
        }
        val bodyBoldPaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#334155")
            textSize = 11.5f
            isAntiAlias = true
        }

        var y = 152f

        fun drawSectionHeader(title: String) {
            canvas.drawText(title.uppercase(), 36f, y, sectionPaint)
            y += 6f
            canvas.drawLine(36f, y, 559f, y, linePaint)
            y += 18f
        }

        fun drawWrapped(text: String, startX: Float = 36f, maxWidth: Float = 520f) {
            val words = text.split(" ")
            var line = ""
            for (word in words) {
                val test = if (line.isEmpty()) word else "$line $word"
                if (bodyPaint.measureText(test) > maxWidth) {
                    canvas.drawText(line, startX, y, bodyPaint)
                    y += 16f
                    line = word
                } else {
                    line = test
                }
            }
            if (line.isNotEmpty()) {
                canvas.drawText(line, startX, y, bodyPaint)
                y += 18f
            }
        }

        drawSectionHeader("Career Objective")
        drawWrapped(resume.careerObjective.ifBlank { "Seeking a rewarding role." })
        y += 8f

        drawSectionHeader("Work Experience")
        canvas.drawText(
            "${resume.experienceRole} — ${resume.experienceCompany} (${resume.experienceDuration})",
            36f,
            y,
            bodyBoldPaint
        )
        y += 16f
        drawWrapped(resume.experienceSummary)
        y += 8f

        drawSectionHeader("Education")
        canvas.drawText(resume.educationDegree, 36f, y, bodyBoldPaint)
        y += 16f
        canvas.drawText("${resume.educationSchool} • Passing Year: ${resume.educationYear}", 36f, y, bodyPaint)
        y += 26f

        drawSectionHeader("Key Skills")
        drawWrapped(resume.skills.joinToString("  •  ").ifBlank { "Communication, Teamwork" })
        y += 8f

        drawSectionHeader("Projects")
        canvas.drawText(resume.projectTitle.ifBlank { "Operations & Tracking Project" }, 36f, y, bodyBoldPaint)
        y += 16f
        drawWrapped(resume.projectDetails)
        y += 8f

        drawSectionHeader("Certifications & Languages")
        canvas.drawText("Certification: ${resume.certificationTitle}", 36f, y, bodyPaint)
        y += 18f
        canvas.drawText("Languages Known: ${resume.languages.joinToString(", ")}", 36f, y, bodyPaint)

        document.finishPage(page)

        val dir = File(context.cacheDir, "resumes").apply { mkdirs() }
        val safeName = resume.fullName.lowercase().replace(Regex("[^a-z0-9]+"), "_").ifBlank { "candidate" }
        val outFile = File(dir, "kaamsetu_resume_$safeName.pdf")
        FileOutputStream(outFile).use { stream ->
            document.writeTo(stream)
        }
        document.close()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outFile
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "${resume.fullName} - Resume (KaamSetu)")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "Save or Share Resume PDF").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)

        outFile
    }
}
