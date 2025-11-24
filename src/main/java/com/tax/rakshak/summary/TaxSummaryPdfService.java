package com.tax.rakshak.summary;

import com.tax.rakshak.summary.dto.TaxSummaryResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Service to generate PDF summary using Thymeleaf + Flying Saucer
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TaxSummaryPdfService {

    private final TemplateEngine templateEngine;

    /**
     * Generate PDF from tax summary
     */
    public byte[] generatePdf(TaxSummaryResponse summary) {
        log.info("Generating PDF summary for PAN: {}", summary.getPersonalDetails().getPan());

        try {
            // Create Thymeleaf context
            Context context = new Context();
            context.setVariable("summary", summary);
            context.setVariable("generatedDate", LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
            
            // Process HTML template
            String htmlContent = templateEngine.process("tax-summary", context);

            // Convert HTML to PDF using Flying Saucer
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ITextRenderer renderer = new ITextRenderer();
            renderer.setDocumentFromString(htmlContent);
            renderer.layout();
            renderer.createPDF(outputStream);
            renderer.finishPDF();

            log.info("PDF generated successfully. Size: {} bytes", outputStream.size());
            return outputStream.toByteArray();

        } catch (Exception e) {
            log.error("Error generating PDF", e);
            throw new RuntimeException("Failed to generate PDF: " + e.getMessage());
        }
    }
}

