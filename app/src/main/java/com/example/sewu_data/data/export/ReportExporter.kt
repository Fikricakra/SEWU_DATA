package com.example.sewu_data.data.export

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import java.text.NumberFormat
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Ekspor laporan SEWU DATA ke PDF dan XLSX.
 *
 * XLSX ditulis sebagai paket OOXML minimal yang memiliki seluruh relasi,
 * content types, workbook, worksheet, dan stylesheet yang diperlukan.
 * Tidak membutuhkan library spreadsheet pihak ketiga.
 */
object ReportExporter {
    private val locale = Locale.forLanguageTag("id-ID")

    private fun number(value: Long): String =
        NumberFormat.getNumberInstance(locale).format(value)

    private fun money(value: Long): String = "Rp${number(value)}"

    fun writePdf(context: Context, uri: Uri, data: ReportExportData) {
        val document = PdfDocument()
        var logoBitmap: android.graphics.Bitmap? = null

        try {
            val pageWidth = 595
            val pageHeight = 842
            val margin = 42f

            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(44, 26, 17)
                textSize = 10f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }
            val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(123, 102, 85)
                textSize = 9f
            }
            val rightMutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(123, 102, 85)
                textSize = 9f
                textAlign = Paint.Align.RIGHT
            }
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(184, 80, 40)
                textSize = 19f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(44, 26, 17)
                textSize = 11f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(44, 26, 17)
                textSize = 9f
                textAlign = Paint.Align.RIGHT
            }
            val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(184, 80, 40)
                textSize = 10f
                textAlign = Paint.Align.RIGHT
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(229, 218, 200)
                strokeWidth = 1f
            }

            logoBitmap = requireNotNull(
                BitmapFactory.decodeResource(
                    context.resources,
                    com.example.sewu_data.R.drawable.sewu_app_icon
                )
            ) { "Logo SEWU DATA tidak dapat dimuat untuk laporan PDF." }

            val logoPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

            var pageNumber = 0
            var page = document.startPage(
                PdfDocument.PageInfo.Builder(pageWidth, pageHeight, ++pageNumber).create()
            )
            var canvas = page.canvas
            var y = 52f

            fun drawBrandHeader(isContinuation: Boolean) {
                canvas.drawBitmap(
                    logoBitmap!!,
                    null,
                    RectF(margin, 22f, margin + 58f, 80f),
                    logoPaint
                )
                canvas.drawText("SEWU DATA", margin + 70f, 46f, titlePaint)
                canvas.drawText(
                    if (isContinuation) "Lanjutan laporan · ${data.title}" else data.title,
                    margin + 70f,
                    64f,
                    headingPaint
                )
                y = 96f

                if (!isContinuation) {
                    canvas.drawText(data.filterDescription.take(100), margin, y, mutedPaint)
                    y += 14f
                    canvas.drawText("Dibuat: ${data.generatedAt}", margin, y, mutedPaint)
                    y += 18f
                }

                canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
                y += 20f
            }

            drawBrandHeader(isContinuation = false)

            fun startPage() {
                document.finishPage(page)
                page = document.startPage(
                    PdfDocument.PageInfo.Builder(pageWidth, pageHeight, ++pageNumber).create()
                )
                canvas = page.canvas
                drawBrandHeader(isContinuation = true)
            }

            canvas.drawText("RINGKASAN KEUANGAN", margin, y, headingPaint)
            y += 18f

            val summary = listOf(
                "Jumlah transaksi" to data.totalTransactions.toString(),
                "Total keping" to number(data.totalKeping),
                "Total omzet" to money(data.totalOmzet),
                "Potongan pengelola" to money(data.totalDeduction),
                "Pendapatan bersih" to money(data.totalNetIncome)
            )

            summary.forEachIndexed { index, pair ->
                if (y > 775f) startPage()
                canvas.drawText(pair.first, margin, y, bodyPaint)
                canvas.drawText(
                    pair.second,
                    pageWidth - margin,
                    y,
                    if (index == 4) accentPaint else valuePaint
                )
                y += 16f
            }

            y += 12f
            canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
            y += 20f
            canvas.drawText("RINCIAN LAPORAN", margin, y, headingPaint)
            y += 20f

            data.rows.forEachIndexed { index, row ->
                if (y > 760f) startPage()

                canvas.drawText("${index + 1}. ${row.label.take(68)}", margin, y, headingPaint)
                canvas.drawText(
                    "${row.transactionCount} transaksi",
                    pageWidth - margin,
                    y,
                    rightMutedPaint
                )
                y += 15f

                canvas.drawText("${number(row.keping)} keping", margin + 12f, y, mutedPaint)
                canvas.drawText(money(row.omzet), pageWidth - margin, y, valuePaint)
                y += 14f

                canvas.drawText("Potongan: ${money(row.deduction)}", margin + 12f, y, mutedPaint)
                canvas.drawText("Bersih: ${money(row.netIncome)}", pageWidth - margin, y, accentPaint)
                y += 13f

                canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
                y += 14f
            }

            if (y > 775f) startPage()
            y += 4f
            canvas.drawText("TOTAL", margin, y, headingPaint)
            canvas.drawText(money(data.totalOmzet), pageWidth - margin, y, accentPaint)
            y += 18f
            canvas.drawText(
                "Potongan ${money(data.totalDeduction)} · Bersih ${money(data.totalNetIncome)}",
                margin,
                y,
                mutedPaint
            )
            canvas.drawText("Halaman $pageNumber", pageWidth - margin, pageHeight - 28f, rightMutedPaint)
            document.finishPage(page)

            val output = context.contentResolver.openOutputStream(uri)
                ?: throw IllegalStateException("Tidak dapat membuka lokasi penyimpanan PDF.")
            output.use { document.writeTo(it) }
        } finally {
            document.close()
            logoBitmap?.recycle()
        }
    }

    /**
     * Membuat file XLSX standar menggunakan ZIP + XML (OOXML).
     * Nilai finansial ditulis sebagai numeric cells agar bisa dihitung
     * kembali di Excel/WPS, bukan sebagai teks berformat rupiah.
     */
    fun writeExcel(context: Context, uri: Uri, data: ReportExportData) {
        require(data.rows.size <= 1_048_000) {
            "Jumlah baris laporan melebihi batas worksheet Excel."
        }

        val output = context.contentResolver.openOutputStream(uri)
            ?: throw IllegalStateException("Tidak dapat membuka lokasi penyimpanan Excel.")

        output.use { stream ->
            ZipOutputStream(stream).use { zip ->
                val sheetRows = StringBuilder()
                val lastDataRow = data.rows.size + 6
                val totalRow = data.rows.size + 8

                fun textCell(ref: String, value: String, style: Int = 0): String {
                    return "<c r=\"$ref\" s=\"$style\" t=\"inlineStr\"><is><t xml:space=\"preserve\">${xmlEscape(value)}</t></is></c>"
                }

                fun numberCell(ref: String, value: Long, style: Int = 0): String {
                    return "<c r=\"$ref\" s=\"$style\"><v>$value</v></c>"
                }

                fun addRow(index: Int, cells: List<String>, height: Int = 22) {
                    sheetRows.append(
                        "<row r=\"$index\" ht=\"$height\" customHeight=\"1\">"
                    )
                    sheetRows.append(cells.joinToString(""))
                    sheetRows.append("</row>")
                }

                // Judul dan metadata laporan.
                addRow(
                    1,
                    listOf(textCell("A1", "SEWU DATA - LAPORAN KEUANGAN", 1)),
                    30
                )
                addRow(2, listOf(textCell("A2", data.title, 2)), 25)
                addRow(3, listOf(textCell("A3", "Filter: ${data.filterDescription}", 3)))
                addRow(4, listOf(textCell("A4", "Dibuat: ${data.generatedAt}", 3)))
                addRow(5, listOf(textCell("A5", "", 0)), 8)

                // Header tabel.
                addRow(
                    6,
                    listOf(
                        textCell("A6", "No", 4),
                        textCell("B6", "Periode / Pedagang", 4),
                        textCell("C6", "Jumlah Transaksi", 4),
                        textCell("D6", "Total Keping", 4),
                        textCell("E6", "Omzet (Rp)", 4),
                        textCell("F6", "Potongan (Rp)", 4),
                        textCell("G6", "Pendapatan Bersih (Rp)", 4)
                    ),
                    34
                )

                // Baris detail.
                data.rows.forEachIndexed { index, row ->
                    val rowNumber = index + 7
                    addRow(
                        rowNumber,
                        listOf(
                            numberCell("A$rowNumber", index + 1L, 5),
                            textCell("B$rowNumber", row.label, 5),
                            numberCell("C$rowNumber", row.transactionCount.toLong(), 5),
                            numberCell("D$rowNumber", row.keping, 6),
                            numberCell("E$rowNumber", row.omzet, 6),
                            numberCell("F$rowNumber", row.deduction, 6),
                            numberCell("G$rowNumber", row.netIncome, 6)
                        )
                    )
                }

                // Baris total.
                addRow(
                    totalRow,
                    listOf(
                        textCell("A$totalRow", "TOTAL", 7),
                        textCell("B$totalRow", "", 7),
                        numberCell("C$totalRow", data.totalTransactions.toLong(), 7),
                        numberCell("D$totalRow", data.totalKeping, 8),
                        numberCell("E$totalRow", data.totalOmzet, 8),
                        numberCell("F$totalRow", data.totalDeduction, 8),
                        numberCell("G$totalRow", data.totalNetIncome, 8)
                    ),
                    26
                )

                val worksheet = """
                    <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                    <worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
                        <dimension ref="A1:G$totalRow"/>
                        <sheetViews>
                            <sheetView workbookViewId="0" showGridLines="1"/>
                        </sheetViews>
                        <sheetFormatPr defaultRowHeight="22"/>
                        <cols>
                            <col min="1" max="1" width="9" customWidth="1"/>
                            <col min="2" max="2" width="32" customWidth="1"/>
                            <col min="3" max="3" width="19" customWidth="1"/>
                            <col min="4" max="4" width="17" customWidth="1"/>
                            <col min="5" max="7" width="23" customWidth="1"/>
                        </cols>
                        <sheetData>$sheetRows</sheetData>
                        <autoFilter ref="A6:G${maxOf(lastDataRow, 6)}"/>
                        <mergeCells count="4">
                            <mergeCell ref="A1:G1"/>
                            <mergeCell ref="A2:G2"/>
                            <mergeCell ref="A3:G3"/>
                            <mergeCell ref="A4:G4"/>
                        </mergeCells>
                        <pageMargins left="0.25" right="0.25" top="0.5" bottom="0.5" header="0.2" footer="0.2"/>
                    </worksheet>
                """.trimIndent()

                val contentTypes = """
                    <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                    <Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
                        <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
                        <Default Extension="xml" ContentType="application/xml"/>
                        <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
                        <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
                        <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
                        <Override PartName="/docProps/core.xml" ContentType="application/vnd.openxmlformats-package.core-properties+xml"/>
                        <Override PartName="/docProps/app.xml" ContentType="application/vnd.openxmlformats-officedocument.extended-properties+xml"/>
                    </Types>
                """.trimIndent()

                val rootRelationships = """
                    <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                    <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                        <Relationship Id="rId1"
                            Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument"
                            Target="xl/workbook.xml"/>
                        <Relationship Id="rId2"
                            Type="http://schemas.openxmlformats.org/package/2006/relationships/metadata/core-properties"
                            Target="docProps/core.xml"/>
                        <Relationship Id="rId3"
                            Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/extended-properties"
                            Target="docProps/app.xml"/>
                    </Relationships>
                """.trimIndent()

                val workbook = """
                    <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                    <workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"
                        xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
                        <bookViews><workbookView/></bookViews>
                        <sheets>
                            <sheet name="Laporan SEWU DATA" sheetId="1" r:id="rId1"/>
                        </sheets>
                        <calcPr calcId="191029" fullCalcOnLoad="1"/>
                    </workbook>
                """.trimIndent()

                val workbookRelationships = """
                    <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                    <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                        <Relationship Id="rId1"
                            Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet"
                            Target="worksheets/sheet1.xml"/>
                        <Relationship Id="rId2"
                            Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles"
                            Target="styles.xml"/>
                    </Relationships>
                """.trimIndent()

                val styles = """
                    <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                    <styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
                        <numFmts count="1">
                            <numFmt numFmtId="164" formatCode="#,##0"/>
                        </numFmts>
                        <fonts count="3">
                            <font><sz val="11"/><name val="Calibri"/></font>
                            <font><b/><sz val="16"/><color rgb="FFB85028"/><name val="Calibri"/></font>
                            <font><i/><sz val="10"/><color rgb="FF7B6655"/><name val="Calibri"/></font>
                        </fonts>
                        <fills count="3">
                            <fill><patternFill patternType="none"/></fill>
                            <fill><patternFill patternType="gray125"/></fill>
                            <fill><patternFill patternType="solid"><fgColor rgb="FFEFE1D0"/><bgColor indexed="64"/></patternFill></fill>
                        </fills>
                        <borders count="2">
                            <border><left/><right/><top/><bottom/><diagonal/></border>
                            <border>
                                <left/><right/>
                                <top style="thin"><color rgb="FFE5DAC8"/></top>
                                <bottom style="thin"><color rgb="FFE5DAC8"/></bottom>
                                <diagonal/>
                            </border>
                        </borders>
                        <cellStyleXfs count="1">
                            <xf numFmtId="0" fontId="0" fillId="0" borderId="0"/>
                        </cellStyleXfs>
                        <cellXfs count="9">
                            <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
                            <xf numFmtId="0" fontId="1" fillId="0" borderId="0" xfId="0" applyFont="1"/>
                            <xf numFmtId="0" fontId="2" fillId="0" borderId="0" xfId="0" applyFont="1"/>
                            <xf numFmtId="0" fontId="2" fillId="0" borderId="0" xfId="0" applyFont="1" applyAlignment="1"><alignment wrapText="1"/></xf>
                            <xf numFmtId="0" fontId="0" fillId="2" borderId="1" xfId="0" applyFill="1" applyBorder="1" applyAlignment="1"><alignment horizontal="center" vertical="center" wrapText="1"/></xf>
                            <xf numFmtId="0" fontId="0" fillId="0" borderId="1" xfId="0" applyBorder="1"/>
                            <xf numFmtId="164" fontId="0" fillId="0" borderId="1" xfId="0" applyNumberFormat="1" applyBorder="1"><alignment horizontal="right"/></xf>
                            <xf numFmtId="0" fontId="1" fillId="2" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1"/>
                            <xf numFmtId="164" fontId="1" fillId="2" borderId="1" xfId="0" applyNumberFormat="1" applyFont="1" applyFill="1" applyBorder="1"><alignment horizontal="right"/></xf>
                        </cellXfs>
                        <cellStyles count="1">
                            <cellStyle name="Normal" xfId="0" builtinId="0"/>
                        </cellStyles>
                    </styleSheet>
                """.trimIndent()

                val coreProperties = """
                    <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                    <cp:coreProperties xmlns:cp="http://schemas.openxmlformats.org/package/2006/metadata/core-properties"
                        xmlns:dc="http://purl.org/dc/elements/1.1/">
                        <dc:creator>SEWU DATA</dc:creator>
                        <dc:title>${xmlEscape(data.title)}</dc:title>
                    </cp:coreProperties>
                """.trimIndent()

                val appProperties = """
                    <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                    <Properties xmlns="http://schemas.openxmlformats.org/officeDocument/2006/extended-properties">
                        <Application>SEWU DATA</Application>
                    </Properties>
                """.trimIndent()

                zipEntry(zip, "[Content_Types].xml", contentTypes)
                zipEntry(zip, "_rels/.rels", rootRelationships)
                zipEntry(zip, "xl/workbook.xml", workbook)
                zipEntry(zip, "xl/_rels/workbook.xml.rels", workbookRelationships)
                zipEntry(zip, "xl/styles.xml", styles)
                zipEntry(zip, "xl/worksheets/sheet1.xml", worksheet)
                zipEntry(zip, "docProps/core.xml", coreProperties)
                zipEntry(zip, "docProps/app.xml", appProperties)
            }
        }
    }

    private fun zipEntry(zip: ZipOutputStream, name: String, content: String) {
        zip.putNextEntry(ZipEntry(name))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }

    /**
     * Escape XML sekaligus membuang karakter kontrol yang tidak diperbolehkan
     * oleh XML 1.0. Ini mencegah teks pedagang merusak worksheet.
     */
    private fun xmlEscape(value: String): String {
        val safeText = buildString(value.length) {
            value.forEach { char ->
                if (
                    char == '\t' || char == '\n' || char == '\r' ||
                    char.code in 0x20..0xD7FF ||
                    char.code in 0xE000..0xFFFD
                ) {
                    append(char)
                }
            }
        }

        return safeText
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
    }
}
