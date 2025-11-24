package com.tax.rakshak.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Service for virus scanning using ClamAV
 * Ready for Docker integration
 */
@Slf4j
@Service
public class ClamAVService {

    @Value("${clamav.enabled:false}")
    private boolean clamavEnabled;

    @Value("${clamav.host:localhost}")
    private String clamavHost;

    @Value("${clamav.port:3310}")
    private int clamavPort;

    @Value("${clamav.timeout:60000}")
    private int timeout;

    /**
     * Scan file for viruses
     * Returns true if file is clean, false if infected
     */
    public ScanResult scanFile(byte[] fileBytes) {
        if (!clamavEnabled) {
            log.info("ClamAV scanning disabled. File marked as clean (mock mode).");
            return ScanResult.builder()
                    .clean(true)
                    .status("CLEAN_MOCK")
                    .message("Virus scanning disabled. File marked as clean.")
                    .build();
        }

        try {
            return performScan(fileBytes);
        } catch (Exception e) {
            log.error("ClamAV scan failed: {}", e.getMessage());
            return ScanResult.builder()
                    .clean(false)
                    .status("SCAN_ERROR")
                    .message("Virus scan failed: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Perform actual ClamAV scan
     */
    private ScanResult performScan(byte[] fileBytes) throws IOException {
        try (Socket socket = new Socket(clamavHost, clamavPort)) {
            socket.setSoTimeout(timeout);

            // Send INSTREAM command
            OutputStream out = socket.getOutputStream();
            out.write("zINSTREAM\0".getBytes(StandardCharsets.UTF_8));
            out.flush();

            // Send file in chunks
            int chunkSize = 2048;
            int offset = 0;
            while (offset < fileBytes.length) {
                int length = Math.min(chunkSize, fileBytes.length - offset);
                byte[] lengthBytes = ByteBuffer.allocate(4).putInt(length).array();
                out.write(lengthBytes);
                out.write(fileBytes, offset, length);
                offset += length;
            }

            // Send zero-length chunk to indicate end
            out.write(new byte[]{0, 0, 0, 0});
            out.flush();

            // Read response
            InputStream in = socket.getInputStream();
            byte[] response = new byte[1024];
            int bytesRead = in.read(response);
            String result = new String(response, 0, bytesRead, StandardCharsets.UTF_8).trim();

            log.info("ClamAV scan result: {}", result);

            if (result.contains("OK")) {
                return ScanResult.builder()
                        .clean(true)
                        .status("CLEAN")
                        .message("No virus detected")
                        .build();
            } else if (result.contains("FOUND")) {
                String virusName = extractVirusName(result);
                return ScanResult.builder()
                        .clean(false)
                        .status("INFECTED")
                        .message("Virus detected: " + virusName)
                        .virusName(virusName)
                        .build();
            } else {
                return ScanResult.builder()
                        .clean(false)
                        .status("UNKNOWN")
                        .message("Unknown scan result: " + result)
                        .build();
            }

        } catch (IOException e) {
            log.error("Failed to connect to ClamAV at {}:{}", clamavHost, clamavPort);
            throw e;
        }
    }

    /**
     * Extract virus name from ClamAV response
     */
    private String extractVirusName(String response) {
        String[] parts = response.split(":");
        if (parts.length >= 2) {
            return parts[1].replace("FOUND", "").trim();
        }
        return "Unknown";
    }

    /**
     * Test ClamAV connection
     */
    public boolean testConnection() {
        if (!clamavEnabled) {
            return true;
        }

        try (Socket socket = new Socket(clamavHost, clamavPort)) {
            socket.setSoTimeout(5000);
            OutputStream out = socket.getOutputStream();
            out.write("zPING\0".getBytes(StandardCharsets.UTF_8));
            out.flush();

            InputStream in = socket.getInputStream();
            byte[] response = new byte[32];
            int bytesRead = in.read(response);
            String result = new String(response, 0, bytesRead, StandardCharsets.UTF_8).trim();

            boolean connected = result.contains("PONG");
            log.info("ClamAV connection test: {}", connected ? "SUCCESS" : "FAILED");
            return connected;

        } catch (Exception e) {
            log.error("ClamAV connection test failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Scan result data class
     */
    @lombok.Data
    @lombok.Builder
    public static class ScanResult {
        private boolean clean;
        private String status;
        private String message;
        private String virusName;
    }
}

