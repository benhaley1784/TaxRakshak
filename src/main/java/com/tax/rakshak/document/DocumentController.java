package com.tax.rakshak.document;

import com.tax.rakshak.ais.AisData;
import com.tax.rakshak.ais.AisDataRepository;
import com.tax.rakshak.common.response.BaseResponse;
import com.tax.rakshak.document.dto.DocumentDetailResponse;
import com.tax.rakshak.document.dto.DocumentListResponse;
import com.tax.rakshak.document.dto.DocumentResponse;
import com.tax.rakshak.document.dto.DocumentUploadRequest;
import com.tax.rakshak.document.dto.DocumentUploadResponse;
import com.tax.rakshak.exception.ResourceNotFoundException;
import com.tax.rakshak.form16.Form16Data;
import com.tax.rakshak.form16.Form16DataRepository;
import com.tax.rakshak.payslip.MonthlySalarySlip;
import com.tax.rakshak.payslip.MonthlySalarySlipRepository;
import com.tax.rakshak.ratelimit.RateLimitType;
import com.tax.rakshak.ratelimit.RateLimited;
import com.tax.rakshak.service.DocumentUploadService;
import com.tax.rakshak.service.PdfHighlightService;
import com.tax.rakshak.service.SignedUrlService;
import com.tax.rakshak.user.User;
import com.tax.rakshak.user.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller for document management
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
public class DocumentController {

  private final DocumentRepository documentRepository;
  private final UserRepository userRepository;
  private final Form16DataRepository form16DataRepository;
  private final MonthlySalarySlipRepository salarySlipRepository;
  private final AisDataRepository aisDataRepository;
  private final SignedUrlService signedUrlService;
  private final PdfHighlightService pdfHighlightService;
  private final DocumentUploadService documentUploadService;


  /**
   * Get document by ID with full details including parsed data preview
   */
  @GetMapping("/{id}")
  @PreAuthorize("hasRole('USER')")
  public ResponseEntity<BaseResponse<DocumentDetailResponse>> getDocument(
    @PathVariable Long id,
    Authentication authentication) {

    log.info("Get document request. ID: {}, User: {}", id, authentication.getName());

    User user = userRepository.findByUsername(authentication.getName())
      .orElseThrow(() -> new ResourceNotFoundException("User", "username", authentication.getName()));

    Document document = documentRepository.findByIdAndUser(id, user)
      .orElseThrow(() -> new ResourceNotFoundException("Document", "id", id));

    // Build response with parsed data
    DocumentDetailResponse response = buildDocumentDetailResponse(document);

    return ResponseEntity.ok(BaseResponse.success(response));
  }

  /**
   * Get all documents for user (paginated)
   */
  @GetMapping
  @PreAuthorize("hasRole('USER')")
  public ResponseEntity<BaseResponse<Map<String, Object>>> getDocuments(
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "20") int size,
    @RequestParam(defaultValue = "createdDate") String sortBy,
    @RequestParam(defaultValue = "DESC") String sortDirection,
    @RequestParam(required = false) String documentType,
    @RequestParam(required = false) String status,
    @RequestParam(required = false) String financialYear,
    Authentication authentication) {

    log.info("Get documents request. User: {}, Page: {}, Size: {}",
      authentication.getName(), page, size);

    User user = userRepository.findByUsername(authentication.getName())
      .orElseThrow(() -> new ResourceNotFoundException("User", "username", authentication.getName()));

    // Create pageable
    Sort sort = sortDirection.equalsIgnoreCase("ASC") ?
      Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
    Pageable pageable = PageRequest.of(page, size, sort);

    // Get documents
    Page<Document> documentsPage = documentRepository.findByUser(user, pageable);

    // Apply filters if provided
    List<Document> filteredDocuments = documentsPage.getContent();

    if (documentType != null) {
      DocumentType docType = DocumentType.valueOf(documentType);
      filteredDocuments = filteredDocuments.stream()
        .filter(d -> d.getDocumentType() == docType)
        .collect(Collectors.toList());
    }

    if (status != null) {
      DocumentStatus docStatus = DocumentStatus.valueOf(status);
      filteredDocuments = filteredDocuments.stream()
        .filter(d -> d.getStatus() == docStatus)
        .collect(Collectors.toList());
    }

    if (financialYear != null) {
      filteredDocuments = filteredDocuments.stream()
        .filter(d -> financialYear.equals(d.getFinancialYear()))
        .collect(Collectors.toList());
    }

    // Convert to response DTOs
    List<DocumentListResponse> documentResponses = filteredDocuments.stream()
      .map(this::buildDocumentListResponse)
      .collect(Collectors.toList());

    // Build paginated response
    Map<String, Object> response = new HashMap<>();
    response.put("documents", documentResponses);
    response.put("currentPage", documentsPage.getNumber());
    response.put("totalItems", documentsPage.getTotalElements());
    response.put("totalPages", documentsPage.getTotalPages());
    response.put("pageSize", documentsPage.getSize());

    return ResponseEntity.ok(BaseResponse.success(response));
  }

  /**
   * Download original document
   */
  @GetMapping("/{id}/download")
  @PreAuthorize("hasRole('USER')")
  public ResponseEntity<BaseResponse<Map<String, String>>> getDownloadLink(
    @PathVariable Long id,
    Authentication authentication) {

    log.info("Get download link request. ID: {}, User: {}", id, authentication.getName());

    User user = userRepository.findByUsername(authentication.getName())
      .orElseThrow(() -> new ResourceNotFoundException("User", "username", authentication.getName()));

    Document document = documentRepository.findByIdAndUser(id, user)
      .orElseThrow(() -> new ResourceNotFoundException("Document", "id", id));

    // Generate signed URL
    String signedUrl = signedUrlService.generateSignedUrl(document.getId(), document.getStoredFilename());

    Map<String, String> response = new HashMap<>();
    response.put("downloadUrl", signedUrl);
    response.put("filename", document.getOriginalFilename());
    response.put("expiresIn", "5 minutes");

    return ResponseEntity.ok(BaseResponse.success(response, "Download link generated"));
  }

  /**
   * Download highlighted PDF with extracted fields
   */
  @GetMapping("/{id}/download/highlighted")
  @PreAuthorize("hasRole('USER')")
  public ResponseEntity<BaseResponse<Map<String, String>>> getHighlightedPdfLink(
    @PathVariable Long id,
    Authentication authentication) {

    log.info("Get highlighted PDF link request. ID: {}, User: {}", id, authentication.getName());

    User user = userRepository.findByUsername(authentication.getName())
      .orElseThrow(() -> new ResourceNotFoundException("User", "username", authentication.getName()));

    Document document = documentRepository.findByIdAndUser(id, user)
      .orElseThrow(() -> new ResourceNotFoundException("Document", "id", id));

    try {
      // Generate highlighted PDF if not exists
      if (!pdfHighlightService.highlightedPdfExists(document)) {
        log.info("Generating highlighted PDF for document ID: {}", id);
        File highlightedFile = pdfHighlightService.generateHighlightedPdf(document);
      }

      // Generate signed URL for highlighted PDF
      String highlightedFilename = pdfHighlightService.getHighlightedPdfPath(document);
      String signedUrl = signedUrlService.generateSignedUrl(document.getId(), highlightedFilename);

      Map<String, String> response = new HashMap<>();
      response.put("downloadUrl", signedUrl);
      response.put("filename", "highlighted_" + document.getOriginalFilename());
      response.put("description", "PDF with highlighted extracted fields");
      response.put("expiresIn", "5 minutes");

      return ResponseEntity.ok(BaseResponse.success(response, "Highlighted PDF link generated"));

    } catch (Exception e) {
      log.error("Failed to generate highlighted PDF for document ID: {}", id, e);
      throw new RuntimeException("Failed to generate highlighted PDF", e);
    }
  }

  /**
   * Get parsed data preview (JSON)
   */
  @GetMapping("/{id}/parsed-data")
  @PreAuthorize("hasRole('USER')")
  public ResponseEntity<BaseResponse<Object>> getParsedData(
    @PathVariable Long id,
    Authentication authentication) {

    log.info("Get parsed data request. ID: {}, User: {}", id, authentication.getName());

    User user = userRepository.findByUsername(authentication.getName())
      .orElseThrow(() -> new ResourceNotFoundException("User", "username", authentication.getName()));

    Document document = documentRepository.findByIdAndUser(id, user)
      .orElseThrow(() -> new ResourceNotFoundException("Document", "id", id));

    Object parsedData = getParsedDataForDocument(document);

    if (parsedData == null) {
      return ResponseEntity.ok(BaseResponse.success(null, "No parsed data available yet"));
    }

    return ResponseEntity.ok(BaseResponse.success(parsedData, "Parsed data retrieved successfully"));
  }

  /**
   * Delete document
   */
  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('USER')")
  public ResponseEntity<BaseResponse<String>> deleteDocument(
    @PathVariable Long id,
    Authentication authentication) {

    log.info("Delete document request. ID: {}, User: {}", id, authentication.getName());

    User user = userRepository.findByUsername(authentication.getName())
      .orElseThrow(() -> new ResourceNotFoundException("User", "username", authentication.getName()));

    Document document = documentRepository.findByIdAndUser(id, user)
      .orElseThrow(() -> new ResourceNotFoundException("Document", "id", id));

    // Soft delete
    document.setStatus(DocumentStatus.DELETED);
    documentRepository.save(document);

    return ResponseEntity.ok(BaseResponse.success("Document deleted successfully"));
  }

  /**
   * Get document statistics for user
   */
  @GetMapping("/stats")
  @PreAuthorize("hasRole('USER')")
  public ResponseEntity<BaseResponse<Map<String, Object>>> getDocumentStats(
    Authentication authentication) {

    log.info("Get document stats request. User: {}", authentication.getName());

    User user = userRepository.findByUsername(authentication.getName())
      .orElseThrow(() -> new ResourceNotFoundException("User", "username", authentication.getName()));

    Map<String, Object> stats = new HashMap<>();
    stats.put("totalDocuments", documentRepository.countByUser(user));
    stats.put("pendingDocuments", documentRepository.countByUserAndStatus(user, DocumentStatus.PENDING));
    stats.put("processingDocuments", documentRepository.countByUserAndStatus(user, DocumentStatus.PROCESSING));
    stats.put("processedDocuments", documentRepository.countByUserAndStatus(user, DocumentStatus.PROCESSED));
    stats.put("failedDocuments", documentRepository.countByUserAndStatus(user, DocumentStatus.FAILED));
    stats.put("totalStorageUsed", documentRepository.getTotalStorageUsedByUser(user));

    return ResponseEntity.ok(BaseResponse.success(stats));
  }

  /**
   * Upload document with multipart file Requires USER role
   */
  @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @PreAuthorize("hasRole('USER')")
  @RateLimited(type = RateLimitType.DOCUMENT_UPLOAD, checkSubscription = true)
  public ResponseEntity<BaseResponse<DocumentUploadResponse>> uploadDocument(
    @RequestPart("file") MultipartFile file,
    @RequestPart("metadata") @Valid DocumentUploadRequest request,
    Authentication authentication) {

    log.info("Document upload request from user: {}", authentication.getName());

    try {
      DocumentUploadResponse response = documentUploadService.uploadDocument(
        file,
        request,
        authentication.getName()
      );

      return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(BaseResponse.success(response, "Document uploaded successfully"));

    } catch (Exception e) {
      log.error("Document upload failed: {}", e.getMessage());
      throw new RuntimeException("Document upload failed", e);
    }
  }



  /**
   * Generate new signed download URL for document Requires USER role
   */
  @PostMapping("/{documentId}/download-url")
  @PreAuthorize("hasRole('USER')")
  public ResponseEntity<BaseResponse<String>> generateDownloadUrl(
    @PathVariable Long documentId,
    Authentication authentication) {

    log.info("Generate download URL request. ID: {}, User: {}",
      documentId, authentication.getName());

    String signedUrl = documentUploadService.generateDownloadUrl(
      documentId,
      authentication.getName()
    );

    return ResponseEntity.ok(
      BaseResponse.success(signedUrl, "Download URL generated (expires in 5 minutes)")
    );
  }

  /**
   * Get document types (for UI dropdown)
   */
  @GetMapping("/types")
  @PreAuthorize("hasRole('USER')")
  public ResponseEntity<BaseResponse<DocumentType[]>> getDocumentTypes() {
    return ResponseEntity.ok(BaseResponse.success(DocumentType.values()));
  }

  // Helper methods

  /**
   * Build detailed document response
   */
  private DocumentDetailResponse buildDocumentDetailResponse(Document document) {
    // Get parsed data preview
    Object parsedDataPreview = getParsedDataPreview(document);
    String parsingStatus = getParsingStatus(document);
    Double confidenceScore = getConfidenceScore(document);

    // Generate URLs
    String originalDownloadUrl = signedUrlService.generateSignedUrl(document.getId(), document.getStoredFilename());
    String highlightedPdfUrl = null;

    if (pdfHighlightService.highlightedPdfExists(document)) {
      String highlightedFilename = pdfHighlightService.getHighlightedPdfPath(document);
      highlightedPdfUrl = signedUrlService.generateSignedUrl(document.getId(), highlightedFilename);
    }

    return DocumentDetailResponse.builder()
      .id(document.getId())
      .originalFilename(document.getOriginalFilename())
      .documentType(document.getDocumentType().name())
      .status(document.getStatus().name())
      .fileSize(document.getFileSize())
      .financialYear(document.getFinancialYear())
      .description(document.getDescription())
      .uploadedAt(document.getCreatedDate())
      .processedAt(document.getProcessedAt())
      .processingError(document.getProcessingError())
      .originalDownloadUrl(originalDownloadUrl)
      .highlightedPdfUrl(highlightedPdfUrl)
      .signedDownloadUrl(originalDownloadUrl)
      .parsedDataPreview(parsedDataPreview)
      .parsingStatus(parsingStatus)
      .confidenceScore(confidenceScore)
      .createdDate(document.getCreatedDate())
      .lastModifiedDate(document.getLastModifiedDate())
      .build();
  }

  /**
   * Build list document response
   */
  private DocumentListResponse buildDocumentListResponse(Document document) {
    return DocumentListResponse.builder()
      .id(document.getId())
      .originalFilename(document.getOriginalFilename())
      .documentType(document.getDocumentType().name())
      .status(document.getStatus().name())
      .fileSize(document.getFileSize())
      .financialYear(document.getFinancialYear())
      .uploadedAt(document.getCreatedDate())
      .processedAt(document.getProcessedAt())
      .thumbnailUrl(null) // TODO: Implement thumbnail generation
      .quickPreviewUrl(signedUrlService.generateSignedUrl(document.getId(), document.getStoredFilename()))
      .build();
  }

  /**
   * Get parsed data preview for document
   */
  private Object getParsedDataPreview(Document document) {
    switch (document.getDocumentType()) {
      case FORM16:
        return form16DataRepository.findByDocument(document)
          .map(this::buildForm16Preview)
          .orElse(null);
      case PAYSLIP:
        List<MonthlySalarySlip> slips = salarySlipRepository.findByDocument(document);
        return slips.isEmpty() ? null : buildPayslipPreview(slips.get(0));
      case AIS:
      case TIS:
        return aisDataRepository.findAll().stream()
          .filter(a -> document.equals(a.getDocument()))
          .findFirst()
          .map(this::buildAisPreview)
          .orElse(null);
      default:
        return null;
    }
  }

  /**
   * Get full parsed data for document
   */
  private Object getParsedDataForDocument(Document document) {
    switch (document.getDocumentType()) {
      case FORM16:
        return form16DataRepository.findByDocument(document).orElse(null);
      case PAYSLIP:
        List<MonthlySalarySlip> slips = salarySlipRepository.findByDocument(document);
        return slips.isEmpty() ? null : slips;
      case AIS:
      case TIS:
        return aisDataRepository.findAll().stream()
          .filter(a -> document.equals(a.getDocument()))
          .findFirst()
          .orElse(null);
      default:
        return null;
    }
  }

  /**
   * Get parsing status
   */
  private String getParsingStatus(Document document) {
    switch (document.getDocumentType()) {
      case FORM16:
        return form16DataRepository.findByDocument(document)
          .map(Form16Data::getParsingStatus)
          .orElse(null);
      case PAYSLIP:
        List<MonthlySalarySlip> slips = salarySlipRepository.findByDocument(document);
        return slips.isEmpty() ? null : slips.get(0).getParsingStatus();
      case AIS:
      case TIS:
        return aisDataRepository.findAll().stream()
          .filter(a -> document.equals(a.getDocument()))
          .findFirst()
          .map(AisData::getParsingStatus)
          .orElse(null);
      default:
        return null;
    }
  }

  /**
   * Get confidence score
   */
  private Double getConfidenceScore(Document document) {
    switch (document.getDocumentType()) {
      case FORM16:
        return form16DataRepository.findByDocument(document)
          .map(f -> f.getConfidenceScore() != null ? f.getConfidenceScore().doubleValue() : null)
          .orElse(null);
      case PAYSLIP:
        List<MonthlySalarySlip> slips = salarySlipRepository.findByDocument(document);
        return slips.isEmpty() ? null :
          (slips.get(0).getOverallConfidence() != null ?
            slips.get(0).getOverallConfidence().doubleValue() : null);
      case AIS:
      case TIS:
        return aisDataRepository.findAll().stream()
          .filter(a -> document.equals(a.getDocument()))
          .findFirst()
          .map(a -> a.getConfidenceScore() != null ? a.getConfidenceScore().doubleValue() : null)
          .orElse(null);
      default:
        return null;
    }
  }

  /**
   * Build Form16 preview
   */
  private Map<String, Object> buildForm16Preview(Form16Data form16Data) {
    Map<String, Object> preview = new HashMap<>();
    preview.put("employeePan", form16Data.getEmployeePan());
    preview.put("employeeName", form16Data.getEmployeeName());
    preview.put("assessmentYear", form16Data.getAssessmentYear());
    preview.put("grossSalary", form16Data.getGrossSalary());
    preview.put("totalDeductions", form16Data.getTotalDeductionsChapterVia());
    preview.put("taxableSalary", form16Data.getTaxableSalary());
    preview.put("tdsDeducted", form16Data.getTdsDeductedYearly());
    preview.put("netTaxPayable", form16Data.getNetTaxPayable());
    return preview;
  }

  /**
   * Build Payslip preview
   */
  private Map<String, Object> buildPayslipPreview(MonthlySalarySlip salarySlip) {
    Map<String, Object> preview = new HashMap<>();
    preview.put("employeeName", salarySlip.getEmployeeName());
    preview.put("month", salarySlip.getMonth());
    preview.put("year", salarySlip.getYear());
    preview.put("basicSalary", salarySlip.getBasicSalary());
    preview.put("hra", salarySlip.getHra());
    preview.put("grossEarnings", salarySlip.getGrossEarnings());
    preview.put("totalDeductions", salarySlip.getTotalDeductions());
    preview.put("netPay", salarySlip.getNetPay());
    return preview;
  }

  /**
   * Build AIS preview
   */
  private Map<String, Object> buildAisPreview(AisData aisData) {
    Map<String, Object> preview = new HashMap<>();
    preview.put("pan", aisData.getPan());
    preview.put("taxpayerName", aisData.getTaxpayerName());
    preview.put("financialYear", aisData.getFinancialYear());
    preview.put("totalTds", aisData.getTotalTds());
    preview.put("totalTcs", aisData.getTotalTcs());
    preview.put("totalInterestIncome", aisData.getTotalInterestIncome());
    preview.put("totalDividendIncome", aisData.getTotalDividendIncome());
    preview.put("totalCapitalGains", aisData.getTotalCapitalGains());
    preview.put("totalVdaIncome", aisData.getTotalVdaIncome());
    return preview;
  }
}

