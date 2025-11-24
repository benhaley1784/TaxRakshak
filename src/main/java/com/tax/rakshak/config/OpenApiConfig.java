package com.tax.rakshak.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI/Swagger Configuration for TaxRakshak API Documentation
 * 
 * Access Swagger UI at: http://localhost:8080/swagger-ui.html
 * Access OpenAPI JSON at: http://localhost:8080/v3/api-docs
 */
@Configuration
public class OpenApiConfig {

    @Value("${spring.application.name:TaxRakshak}")
    private String applicationName;

    @Bean
    public OpenAPI taxRakshakOpenAPI() {
        return new OpenAPI()
                .info(apiInfo())
                .servers(serverList())
                .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
                .components(securityScheme())
                .tags(apiTags());
    }

    /**
     * API Information
     */
    private Info apiInfo() {
        return new Info()
                .title("TaxRakshak API Documentation")
                .description("""
                        # 🎉 Welcome to TaxRakshak API!
                        
                        A comprehensive Indian Income Tax Filing & Automation Platform with AI-powered document parsing,
                        intelligent tax optimization, and end-to-end ITR filing capabilities.
                        
                        ## 🚀 Key Features
                        - **Authentication**: Phone + OTP, JWT with refresh tokens
                        - **Document Parsing**: Form-16, Payslip, AIS/TIS with 99% accuracy
                        - **Tax Calculations**: Old vs New regime comparison in milliseconds
                        - **Capital Gains**: Zerodha/Groww/Upstox with FIFO & grandfathering
                        - **Notice Handler**: 25+ IT notice types with auto-response generation
                        - **Payment Integration**: Razorpay with auto PREMIUM upgrade
                        - **Performance**: ⚡ 50-100x faster with Caffeine cache
                        
                        ## 🔐 Authentication
                        1. Register/Login to get JWT access token
                        2. Click "Authorize" button above
                        3. Enter: `Bearer <your-access-token>`
                        4. All authenticated endpoints will now work!
                        
                        ## 📊 Rate Limits
                        - **Basic endpoints**: 100 requests/minute
                        - **Heavy operations**: 10 requests/minute
                        
                        ## 🆘 Support
                        - Email: support@taxrakshak.com
                        - Website: https://taxrakshak.com
                        - GitHub: https://github.com/taxrakshak/api
                        """)
                .version("1.0.0")
                .contact(new Contact()
                        .name("TaxRakshak Support")
                        .email("support@taxrakshak.com")
                        .url("https://taxrakshak.com"))
                .license(new License()
                        .name("Proprietary")
                        .url("https://taxrakshak.com/license"));
    }

    /**
     * Server configurations
     */
    private List<Server> serverList() {
        return List.of(
                new Server()
                        .url("http://localhost:8080")
                        .description("Local Development Server"),
                new Server()
                        .url("https://api-dev.taxrakshak.com")
                        .description("Development Server"),
                new Server()
                        .url("https://api.taxrakshak.com")
                        .description("Production Server")
        );
    }

    /**
     * Security scheme - Bearer JWT Authentication
     */
    private Components securityScheme() {
        return new Components()
                .addSecuritySchemes("Bearer Authentication",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Enter JWT token obtained from /api/v1/auth/login"));
    }

    /**
     * API Tags for grouping endpoints by module
     */
    private List<Tag> apiTags() {
        return List.of(
                new Tag()
                        .name("1. Authentication")
                        .description("🔐 User registration, login, OTP verification, and token refresh"),
                
                new Tag()
                        .name("2. Documents")
                        .description("📄 Upload, view, and manage documents (Form-16, Payslip, AIS, etc.)"),
                
                new Tag()
                        .name("3. Form16 Parsing")
                        .description("📋 Parse Form-16 PDFs and extract all salary & tax details"),
                
                new Tag()
                        .name("4. Payslip Parsing")
                        .description("💰 Parse monthly payslips from 15+ Indian companies"),
                
                new Tag()
                        .name("5. AIS/TIS")
                        .description("📊 Annual Information Statement parsing (JSON & PDF)"),
                
                new Tag()
                        .name("6. Tax Regime Chooser")
                        .description("⚖️ Compare Old vs New regime with instant savings calculation"),
                
                new Tag()
                        .name("7. Capital Gains")
                        .description("📈 Calculate STCG/LTCG from broker statements with Schedule generation"),
                
                new Tag()
                        .name("8. Crypto/VDA")
                        .description("₿ Cryptocurrency taxation with 30% flat tax & 1% TDS"),
                
                new Tag()
                        .name("9. ESOP/RSU")
                        .description("💼 ESOP/RSU taxation with double taxation & DTAA relief"),
                
                new Tag()
                        .name("10. Deductions")
                        .description("🎯 Calculate Chapter VI-A deductions (80C, 80D, 80CCD, etc.)"),
                
                new Tag()
                        .name("11. Other Income")
                        .description("💵 Interest, rental, freelance, lottery & other sources income"),
                
                new Tag()
                        .name("12. IT Portal Integration")
                        .description("🌐 Connect with official IT e-filing portal (pre-fill, upload, e-verify)"),
                
                new Tag()
                        .name("13. ITR Generation")
                        .description("📝 Generate 100% valid ITR-1/2/3/4 JSON for e-filing"),
                
                new Tag()
                        .name("14. Tax Summary")
                        .description("📊 View complete tax summary with PDF report generation"),
                
                new Tag()
                        .name("15. Notices")
                        .description("⚠️ IT Notice handling with auto-response generation"),
                
                new Tag()
                        .name("16. Bank SMS Parser")
                        .description("💳 Parse bank SMS to track investments & 80C utilization"),
                
                new Tag()
                        .name("17. Payments")
                        .description("💰 Razorpay integration for subscriptions & one-time payments"),
                
                new Tag()
                        .name("18. Admin Dashboard")
                        .description("👨‍💼 Admin panel for user management, statistics & monitoring"),
                
                new Tag()
                        .name("19. Cache Management")
                        .description("⚡ Admin cache control for blazing fast performance"),
                
                new Tag()
                        .name("20. Health & Monitoring")
                        .description("🏥 System health checks and status endpoints")
        );
    }
}

