package com.tax.rakshak.service;

import com.tax.rakshak.ais.AisData;
import com.tax.rakshak.ais.AisDataRepository;
import com.tax.rakshak.document.Document;
import com.tax.rakshak.form16.Form16Data;
import com.tax.rakshak.form16.Form16DataRepository;
import com.tax.rakshak.payslip.MonthlySalarySlip;
import com.tax.rakshak.payslip.MonthlySalarySlipRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

/**
 * Service for generating highlighted PDFs with extracted field overlays
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PdfHighlightService {

    private final FileStorageService fileStorageService;
    private final Form16DataRepository form16DataRepository;
    private final MonthlySalarySlipRepository salarySlipRepository;
    private final AisDataRepository aisDataRepository;

    @Value("${app.file.upload-dir}")
    private String uploadDir;

    /**
     * Generate highlighted PDF with extracted fields
     */
    public File generateHighlightedPdf(Document document) throws Exception {
        log.info("Generating highlighted PDF for document ID: {}", document.getId());

        // Retrieve original PDF
        byte[] originalPdf = fileStorageService.retrieveFile(
                document.getStoredFilename(),
                document.getEncrypted()
        );

        // Create temp file for original
        File tempOriginal = createTempFile(originalPdf, "original_", ".pdf");
        
        // Load PDF
        PDDocument pdDocument = Loader.loadPDF(tempOriginal);

        try {
            // Add highlights based on document type
            switch (document.getDocumentType()) {
                case FORM16:
                    highlightForm16(pdDocument, document);
                    break;
                case PAYSLIP:
                    highlightPayslip(pdDocument, document);
                    break;
                case AIS:
                case TIS:
                    highlightAis(pdDocument, document);
                    break;
                default:
                    log.warn("No highlighting available for document type: {}", document.getDocumentType());
            }

            // Save highlighted PDF
            File highlightedFile = new File(uploadDir, "highlighted_" + document.getStoredFilename());
            pdDocument.save(highlightedFile);

            log.info("Highlighted PDF generated: {}", highlightedFile.getName());
            return highlightedFile;

        } finally {
            pdDocument.close();
            tempOriginal.delete();
        }
    }

    /**
     * Highlight Form16 fields
     */
    private void highlightForm16(PDDocument document, Document doc) throws IOException {
        Optional<Form16Data> form16DataOpt = form16DataRepository.findByDocument(doc);
        
        if (form16DataOpt.isEmpty()) {
            log.warn("No Form16 data found for document ID: {}", doc.getId());
            return;
        }

        Form16Data form16Data = form16DataOpt.get();
        
        // Get first page
        if (document.getNumberOfPages() == 0) return;
        PDPage page = document.getPage(0);

        try (PDPageContentStream contentStream = new PDPageContentStream(
                document, page, PDPageContentStream.AppendMode.APPEND, true, true)) {

            // Set transparency
            PDExtendedGraphicsState graphicsState = new PDExtendedGraphicsState();
            graphicsState.setNonStrokingAlphaConstant(0.3f);
            contentStream.setGraphicsStateParameters(graphicsState);

            // Highlight key fields with colored rectangles
            
            // PAN - Yellow highlight
            if (form16Data.getEmployeePan() != null) {
                contentStream.setNonStrokingColor(Color.YELLOW);
                contentStream.addRect(100, 700, 150, 20);
                contentStream.fill();
                addLabel(contentStream, "PAN", 100, 722);
            }

            // Gross Salary - Green highlight
            if (form16Data.getGrossSalary() != null) {
                contentStream.setNonStrokingColor(Color.GREEN);
                contentStream.addRect(100, 400, 150, 20);
                contentStream.fill();
                addLabel(contentStream, "Gross Salary: ₹" + form16Data.getGrossSalary(), 100, 422);
            }

            // TDS - Red highlight
            if (form16Data.getTdsDeductedYearly() != null) {
                contentStream.setNonStrokingColor(Color.RED);
                contentStream.addRect(100, 350, 150, 20);
                contentStream.fill();
                addLabel(contentStream, "TDS: ₹" + form16Data.getTdsDeductedYearly(), 100, 372);
            }

            // Net Tax Payable - Orange highlight
            if (form16Data.getNetTaxPayable() != null) {
                contentStream.setNonStrokingColor(Color.ORANGE);
                contentStream.addRect(100, 300, 150, 20);
                contentStream.fill();
                addLabel(contentStream, "Net Tax: ₹" + form16Data.getNetTaxPayable(), 100, 322);
            }

            // Add legend
            addLegend(contentStream, page, "Form-16 Extracted Fields");
        }
    }

    /**
     * Highlight Payslip fields
     */
    private void highlightPayslip(PDDocument document, Document doc) throws IOException {
        List<MonthlySalarySlip> salarySlips = salarySlipRepository.findByDocument(doc);
        
        if (salarySlips.isEmpty()) {
            log.warn("No Payslip data found for document ID: {}", doc.getId());
            return;
        }

        MonthlySalarySlip salarySlip = salarySlips.get(0);
        
        if (document.getNumberOfPages() == 0) return;
        PDPage page = document.getPage(0);

        try (PDPageContentStream contentStream = new PDPageContentStream(
                document, page, PDPageContentStream.AppendMode.APPEND, true, true)) {

            PDExtendedGraphicsState graphicsState = new PDExtendedGraphicsState();
            graphicsState.setNonStrokingAlphaConstant(0.3f);
            contentStream.setGraphicsStateParameters(graphicsState);

            // Basic Salary - Blue highlight
            if (salarySlip.getBasicSalary() != null) {
                contentStream.setNonStrokingColor(Color.BLUE);
                contentStream.addRect(100, 600, 150, 20);
                contentStream.fill();
                addLabel(contentStream, "Basic: ₹" + salarySlip.getBasicSalary(), 100, 622);
            }

            // HRA - Cyan highlight
            if (salarySlip.getHra() != null) {
                contentStream.setNonStrokingColor(Color.CYAN);
                contentStream.addRect(100, 550, 150, 20);
                contentStream.fill();
                addLabel(contentStream, "HRA: ₹" + salarySlip.getHra(), 100, 572);
            }

            // Net Pay - Green highlight
            if (salarySlip.getNetPay() != null) {
                contentStream.setNonStrokingColor(Color.GREEN);
                contentStream.addRect(100, 450, 150, 20);
                contentStream.fill();
                addLabel(contentStream, "Net Pay: ₹" + salarySlip.getNetPay(), 100, 472);
            }

            addLegend(contentStream, page, "Payslip Extracted Fields");
        }
    }

    /**
     * Highlight AIS fields
     */
    private void highlightAis(PDDocument document, Document doc) throws IOException {
        Optional<AisData> aisDataOpt = aisDataRepository.findAll().stream()
                .filter(a -> doc.equals(a.getDocument()))
                .findFirst();
        
        if (aisDataOpt.isEmpty()) {
            log.warn("No AIS data found for document ID: {}", doc.getId());
            return;
        }

        AisData aisData = aisDataOpt.get();
        
        if (document.getNumberOfPages() == 0) return;
        PDPage page = document.getPage(0);

        try (PDPageContentStream contentStream = new PDPageContentStream(
                document, page, PDPageContentStream.AppendMode.APPEND, true, true)) {

            PDExtendedGraphicsState graphicsState = new PDExtendedGraphicsState();
            graphicsState.setNonStrokingAlphaConstant(0.3f);
            contentStream.setGraphicsStateParameters(graphicsState);

            // TDS - Red highlight
            if (aisData.getTotalTds() != null) {
                contentStream.setNonStrokingColor(Color.RED);
                contentStream.addRect(100, 650, 150, 20);
                contentStream.fill();
                addLabel(contentStream, "Total TDS: ₹" + aisData.getTotalTds(), 100, 672);
            }

            // TCS - Blue highlight
            if (aisData.getTotalTcs() != null) {
                contentStream.setNonStrokingColor(Color.BLUE);
                contentStream.addRect(100, 600, 150, 20);
                contentStream.fill();
                addLabel(contentStream, "Total TCS: ₹" + aisData.getTotalTcs(), 100, 622);
            }

            // Interest Income - Green highlight
            if (aisData.getTotalInterestIncome() != null) {
                contentStream.setNonStrokingColor(Color.GREEN);
                contentStream.addRect(100, 550, 150, 20);
                contentStream.fill();
                addLabel(contentStream, "Interest: ₹" + aisData.getTotalInterestIncome(), 100, 572);
            }

            addLegend(contentStream, page, "AIS/TIS Extracted Fields");
        }
    }

    /**
     * Add text label on PDF
     */
    private void addLabel(PDPageContentStream contentStream, String text, float x, float y) throws IOException {
        contentStream.beginText();
        contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 10);
        contentStream.setNonStrokingColor(Color.BLACK);
        contentStream.newLineAtOffset(x, y);
        contentStream.showText(text);
        contentStream.endText();
    }

    /**
     * Add legend to PDF
     */
    private void addLegend(PDPageContentStream contentStream, PDPage page, String title) throws IOException {
        PDRectangle mediaBox = page.getMediaBox();
        float pageHeight = mediaBox.getHeight();

        // Legend box at top-right
        contentStream.setNonStrokingColor(new Color(255, 255, 255, 200));
        contentStream.addRect(mediaBox.getWidth() - 200, pageHeight - 100, 180, 80);
        contentStream.fill();

        // Legend border
        contentStream.setStrokingColor(Color.BLACK);
        contentStream.addRect(mediaBox.getWidth() - 200, pageHeight - 100, 180, 80);
        contentStream.stroke();

        // Legend title
        contentStream.beginText();
        contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 10);
        contentStream.setNonStrokingColor(Color.BLACK);
        contentStream.newLineAtOffset(mediaBox.getWidth() - 190, pageHeight - 30);
        contentStream.showText(title);
        contentStream.endText();

        // Legend items
        contentStream.beginText();
        contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 8);
        contentStream.newLineAtOffset(mediaBox.getWidth() - 190, pageHeight - 50);
        contentStream.showText("Highlighted = Extracted Fields");
        contentStream.endText();

        contentStream.beginText();
        contentStream.newLineAtOffset(mediaBox.getWidth() - 190, pageHeight - 65);
        contentStream.showText("Colors = Field Categories");
        contentStream.endText();

        contentStream.beginText();
        contentStream.newLineAtOffset(mediaBox.getWidth() - 190, pageHeight - 80);
        contentStream.showText("Generated by TaxRakshak");
        contentStream.endText();
    }

    /**
     * Create temporary file
     */
    private File createTempFile(byte[] fileBytes, String prefix, String suffix) throws IOException {
        File tempFile = File.createTempFile(prefix, suffix);
        Files.write(tempFile.toPath(), fileBytes);
        return tempFile;
    }

    /**
     * Check if highlighted PDF exists
     */
    public boolean highlightedPdfExists(Document document) {
        Path highlightedPath = Paths.get(uploadDir, "highlighted_" + document.getStoredFilename());
        return Files.exists(highlightedPath);
    }

    /**
     * Get highlighted PDF path
     */
    public String getHighlightedPdfPath(Document document) {
        return "highlighted_" + document.getStoredFilename();
    }
}

