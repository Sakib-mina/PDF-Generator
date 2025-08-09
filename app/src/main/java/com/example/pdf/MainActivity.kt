package com.example.pdf

import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.pdf.databinding.ActivityMainBinding
import com.itextpdf.io.font.constants.StandardFonts
import com.itextpdf.kernel.colors.DeviceGray
import com.itextpdf.kernel.font.PdfFontFactory
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.borders.Border
import com.itextpdf.layout.borders.SolidBorder
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.properties.TextAlignment
import com.itextpdf.layout.properties.UnitValue

data class ChiefComplaint(val title: String, var detail: String)
data class Medicine(val name: String, val dosage: String, val duration: String, val notes: String)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val chiefComplaintsList = arrayListOf(
        ChiefComplaint("History", ""),
        ChiefComplaint("Examination", ""),
        ChiefComplaint("Disease", ""),
        ChiefComplaint("Investigation", ""),
        ChiefComplaint("Advice", ""),
        ChiefComplaint("Note", "")
    )

    private val medicinesList = arrayListOf(
        Medicine("Frusemide 40mg Tab", "1+0+0", "30 days", "Continue (OT)")
    )

    private val createFileLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        if (uri != null) {
            writePdfToUri(uri)
        } else {
            Toast.makeText(this, "File not created", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Chief Complaint selection
        binding.btnAddComplaint.setOnClickListener {
            val titles = chiefComplaintsList.map { it.title }.toTypedArray()
            AlertDialog.Builder(this)
                .setTitle("Select Chief Complaint")
                .setItems(titles) { _, which ->
                    val selected = chiefComplaintsList[which]
                    val input = EditText(this)
                    input.hint = "Enter details for ${selected.title}"
                    AlertDialog.Builder(this)
                        .setTitle(selected.title)
                        .setView(input)
                        .setPositiveButton("OK") { _, _ ->
                            selected.detail = input.text.toString()
                            Toast.makeText(this, "${selected.title} updated", Toast.LENGTH_SHORT).show()
                        }
                        .setNegativeButton("Cancel", null)
                        .show()
                }
                .show()
        }

        // Add medicine manually
        binding.btnAddRx.setOnClickListener {
            val nameInput = EditText(this)
            nameInput.hint = "Medicine Name"
            val dosageInput = EditText(this)
            dosageInput.hint = "Dosage (e.g. 1+0+0)"
            val durationInput = EditText(this)
            durationInput.hint = "Duration (e.g. 30 days)"
            val notesInput = EditText(this)
            notesInput.hint = "Notes"

            val layout = android.widget.LinearLayout(this)
            layout.orientation = android.widget.LinearLayout.VERTICAL
            layout.addView(nameInput)
            layout.addView(dosageInput)
            layout.addView(durationInput)
            layout.addView(notesInput)

            AlertDialog.Builder(this)
                .setTitle("Add Medicine")
                .setView(layout)
                .setPositiveButton("Add") { _, _ ->
                    medicinesList.add(
                        Medicine(
                            nameInput.text.toString(),
                            dosageInput.text.toString(),
                            durationInput.text.toString(),
                            notesInput.text.toString()
                        )
                    )
                    Toast.makeText(this, "Medicine added", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        binding.btnGeneratePdf.setOnClickListener {
            createFileLauncher.launch("prescription.pdf")
        }
    }

    private fun writePdfToUri(uri: Uri) {
        try {
            val outputStream = contentResolver.openOutputStream(uri) ?: return
            val writer = PdfWriter(outputStream)
            val pdfDoc = PdfDocument(writer)
            val document = Document(pdfDoc)

            val font = PdfFontFactory.createFont(StandardFonts.HELVETICA)
            val boldFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD)

            // Top header
            val topTable = Table(UnitValue.createPercentArray(floatArrayOf(2f, 2f)))
                .useAllAvailableWidth()
            val leftTop = """
                Dr Md Alimuzzaman
                MBBS, MPH, ACC (India)
                Medical Officer
                General Medicine
            """.trimIndent()
            val rightTop = """
                Online My Care
                332/2, East Kafrul, Dhaka 1216
                ☎ 01741339576
                alimuzzamanion@gmail.com
            """.trimIndent()
            topTable.addCell(
                Cell().add(Paragraph(leftTop).setFont(boldFont).setFontSize(12f))
                    .setBorder(null)
            )
            topTable.addCell(
                Cell().add(
                    Paragraph(rightTop).setFont(font).setFontSize(11f)
                        .setTextAlignment(TextAlignment.RIGHT)
                ).setBorder(null)
            )
            document.add(topTable)
            document.add(Paragraph("\n"))

            val patientTable = Table(UnitValue.createPercentArray(floatArrayOf(1f, 1f, 1f, 1f)))
                .useAllAvailableWidth()

            val patientBorder = SolidBorder(DeviceGray(0.5f), 1f)

            patientTable.addCell(
                Cell().add(Paragraph("Pt Name: ${binding.etPatientName.text}"))
                    .setBorder(Border.NO_BORDER)
            )
            patientTable.addCell(
                Cell().add(Paragraph("ID: ${binding.etPatientID.text}"))
                    .setBorder(Border.NO_BORDER)
            )
            patientTable.addCell(
                Cell().add(Paragraph("Gender: ${binding.etGender.text}"))
                    .setBorder(Border.NO_BORDER)
            )
            patientTable.addCell(
                Cell().add(Paragraph("Age: ${binding.etAge.text}  Wt: ${binding.etWeight.text}"))
                    .setBorder(Border.NO_BORDER)
            )
            patientTable.addCell(
                Cell(1, 4).add(Paragraph("Mobile: ${binding.etMobile.text}   Date & Time: ${binding.etDateTime.text}"))
                    .setBorder(Border.NO_BORDER)
            )

            patientTable.setBorder(patientBorder)

            document.add(patientTable)
            document.add(Paragraph("\n"))

            val mainTable = Table(UnitValue.createPercentArray(floatArrayOf(1f, 1f)))
                .useAllAvailableWidth()

            val verticalBorder = SolidBorder(DeviceGray(0.5f), 1f)

            val leftCell = Cell()

            leftCell.add(
                Paragraph("Chief Complaints").setFont(boldFont).setFontSize(12f)
                    .setTextAlignment(TextAlignment.CENTER)
            )

            for (complaint in chiefComplaintsList) {
                if (complaint.detail.isNotEmpty()) {
                    leftCell.add(
                        Paragraph("${complaint.title}:").setFont(boldFont).setFontSize(10f)
                    )
                    leftCell.add(
                        Paragraph(complaint.detail).setFont(font).setFontSize(9f)
                            .setMarginBottom(5f)
                    )
                }
            }
            leftCell.setBorderTop(Border.NO_BORDER)
            leftCell.setBorderRight(verticalBorder)
            leftCell.setBorderBottom(Border.NO_BORDER)
            leftCell.setBorderLeft(Border.NO_BORDER)

            val rightCell = Cell()
            rightCell.add(
                Paragraph("Rx").setFont(boldFont).setFontSize(12f)
                    .setTextAlignment(TextAlignment.CENTER)
            )
            for (med in medicinesList) {
                rightCell.add(
                    Paragraph("${med.name} - ${med.dosage} [${med.duration}] - ${med.notes}")
                        .setFont(font)
                        .setFontSize(10f)
                        .setMarginBottom(5f)
                        .setMarginLeft(8f)
                )
            }
            rightCell.setBorderTop(Border.NO_BORDER)
            rightCell.setBorderRight(Border.NO_BORDER)
            rightCell.setBorderBottom(Border.NO_BORDER)
            rightCell.setBorderLeft(verticalBorder)

            mainTable.addCell(leftCell)
            mainTable.addCell(rightCell)
            document.add(mainTable)
            document.add(Paragraph("\n\n"))

            val bottomTable = Table(UnitValue.createPercentArray(floatArrayOf(1f, 1f)))
                .useAllAvailableWidth()

            val bottomContent = """
    Signature: ___________________
    Dr Md Alimuzzaman
    MBBS, MPH, ACC
    Medical Officer
    General Medicine
""".trimIndent()

            bottomTable.addCell(
                Cell().add(Paragraph(bottomContent).setFont(boldFont).setFontSize(11f))
                    .setBorder(null)
            )

            bottomTable.addCell(
                Cell().add(Paragraph(bottomContent).setFont(boldFont).setFontSize(11f))
                    .setBorder(null)
                    .setTextAlignment(TextAlignment.RIGHT)
            )

            document.add(bottomTable)


            document.close()
            Toast.makeText(this, "PDF Generated Successfully", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
