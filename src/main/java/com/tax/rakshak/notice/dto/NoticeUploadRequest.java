package com.tax.rakshak.notice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for notice upload request
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NoticeUploadRequest {
    private Long documentId;
}

