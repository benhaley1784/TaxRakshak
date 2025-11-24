package com.tax.rakshak.email;

import com.tax.rakshak.common.response.BaseResponse;
import com.tax.rakshak.user.User;
import com.tax.rakshak.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller for user email management
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/user/email")
@RequiredArgsConstructor
public class UserEmailController {

    private final UserRepository userRepository;
    private final UserEmailService userEmailService;

    /**
     * Get user's unique email address for forwarding
     */
    @GetMapping("/forward-address")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<Map<String, Object>>> getForwardAddress(
            Authentication authentication) {

        log.info("Get forward address request. User: {}", authentication.getName());

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String forwardEmail = userEmailService.generateUserEmail(user);
        String instructions = userEmailService.getInstructions(user);

        Map<String, Object> response = new HashMap<>();
        response.put("forwardEmail", forwardEmail);
        response.put("instructions", instructions);
        response.put("supportedFormats", new String[]{"PDF", "JSON"});
        response.put("supportedDocuments", new String[]{
                "Form-16",
                "Payslips", 
                "AIS/TIS",
                "Form 26AS",
                "Capital Gains Statements"
        });

        return ResponseEntity.ok(BaseResponse.success(response, 
                "Forward your tax documents to " + forwardEmail));
    }

    /**
     * Get instructions for email forwarding
     */
    @GetMapping("/instructions")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<String>> getInstructions(
            Authentication authentication) {

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String instructions = userEmailService.getInstructions(user);

        return ResponseEntity.ok(BaseResponse.success(instructions));
    }
}

