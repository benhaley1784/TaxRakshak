package com.tax.rakshak.email;

import com.tax.rakshak.document.Document;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.mail.*;
import jakarta.mail.search.FlagTerm;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * IMAP Email Receiver with IDLE support
 * Continuously monitors inbox for new emails with attachments
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "app.email.receive.method", havingValue = "imap", matchIfMissing = false)
@RequiredArgsConstructor
public class ImapEmailReceiver {

    private final EmailForwardService emailForwardService;

    @Value("${app.email.receive.imap.host}")
    private String imapHost;

    @Value("${app.email.receive.imap.port:993}")
    private int imapPort;

    @Value("${app.email.receive.imap.username}")
    private String imapUsername;

    @Value("${app.email.receive.imap.password}")
    private String imapPassword;

    @Value("${app.email.receive.imap.folder:INBOX}")
    private String folderName;

    private ExecutorService executor;
    private volatile boolean running = false;
    private Store store;
    private Folder folder;

    /**
     * Start IMAP listener on application startup
     */
    @PostConstruct
    public void startListener() {
        log.info("Starting IMAP email receiver...");
        
        executor = Executors.newSingleThreadExecutor();
        running = true;
        
        executor.submit(this::listenForEmails);
        
        log.info("IMAP email receiver started. Monitoring: {}@{}", imapUsername, imapHost);
    }

    /**
     * Stop IMAP listener on application shutdown
     */
    @PreDestroy
    public void stopListener() {
        log.info("Stopping IMAP email receiver...");
        
        running = false;
        
        try {
            if (folder != null && folder.isOpen()) {
                folder.close(false);
            }
            if (store != null && store.isConnected()) {
                store.close();
            }
        } catch (Exception e) {
            log.error("Error closing IMAP connection", e);
        }
        
        if (executor != null) {
            executor.shutdownNow();
        }
        
        log.info("IMAP email receiver stopped");
    }

    /**
     * Listen for emails using IMAP IDLE
     */
    private void listenForEmails() {
        while (running) {
            try {
                // Connect to mail server
                Properties props = new Properties();
                props.setProperty("mail.store.protocol", "imaps");
                props.setProperty("mail.imaps.host", imapHost);
                props.setProperty("mail.imaps.port", String.valueOf(imapPort));
                props.setProperty("mail.imaps.ssl.enable", "true");
                props.setProperty("mail.imaps.ssl.trust", "*");

                Session session = Session.getInstance(props);
                store = session.getStore("imaps");
                store.connect(imapHost, imapUsername, imapPassword);

                folder = store.getFolder(folderName);
                folder.open(Folder.READ_WRITE);

                log.info("Connected to IMAP server. Folder: {}, Messages: {}", 
                        folderName, folder.getMessageCount());

                // Process existing unread messages
                processUnreadMessages();

                // Listen for new messages with polling (IDLE may not be supported)
                while (running && folder.isOpen()) {
                    try {
                        // Check for new messages every 30 seconds
                        Thread.sleep(30000);
                        
                        // Process new messages
                        processUnreadMessages();
                        
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        log.warn("Interrupted, stopping...");
                        break;
                    } catch (FolderClosedException e) {
                        log.warn("Folder closed, reconnecting...");
                        break;
                    }
                }

            } catch (Exception e) {
                log.error("Error in IMAP listener", e);
                
                // Wait before reconnecting
                try {
                    Thread.sleep(30000); // 30 seconds
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    /**
     * Process unread messages
     */
    private void processUnreadMessages() throws Exception {
        Message[] messages = folder.search(new FlagTerm(new Flags(Flags.Flag.SEEN), false));
        
        log.info("Found {} unread messages", messages.length);
        
        for (Message message : messages) {
            try {
                processMessage(message);
                
                // Mark as read
                message.setFlag(Flags.Flag.SEEN, true);
                
            } catch (Exception e) {
                log.error("Error processing message", e);
            }
        }
    }

    /**
     * Process single email message
     */
    private void processMessage(Message message) throws Exception {
        String from = message.getFrom()[0].toString();
        String to = message.getAllRecipients()[0].toString();
        String subject = message.getSubject();
        
        log.info("Processing email: From={}, To={}, Subject={}", from, to, subject);

        // Extract attachments
        List<EmailForwardService.EmailAttachment> attachments = extractAttachments(message);
        
        if (attachments.isEmpty()) {
            log.info("No attachments found in email from {}", from);
            return;
        }

        log.info("Found {} attachments", attachments.size());

        // Process email through EmailForwardService
        List<Document> documents = emailForwardService.processForwardedEmail(
                to, from, subject, attachments
        );

        log.info("Created {} documents from email", documents.size());
    }

    /**
     * Extract attachments from email message
     */
    private List<EmailForwardService.EmailAttachment> extractAttachments(Message message) throws Exception {
        List<EmailForwardService.EmailAttachment> attachments = new ArrayList<>();

        if (message.isMimeType("multipart/*")) {
            Multipart multipart = (Multipart) message.getContent();
            
            for (int i = 0; i < multipart.getCount(); i++) {
                BodyPart bodyPart = multipart.getBodyPart(i);
                
                if (Part.ATTACHMENT.equalsIgnoreCase(bodyPart.getDisposition()) ||
                    bodyPart.getFileName() != null) {
                    
                    String filename = bodyPart.getFileName();
                    String contentType = bodyPart.getContentType();
                    
                    // Read attachment content
                    InputStream is = bodyPart.getInputStream();
                    ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                    int nRead;
                    byte[] data = new byte[16384];
                    while ((nRead = is.read(data, 0, data.length)) != -1) {
                        buffer.write(data, 0, nRead);
                    }
                    byte[] content = buffer.toByteArray();
                    
                    attachments.add(new EmailForwardService.EmailAttachment(
                            filename, contentType, content
                    ));
                    
                    log.info("Extracted attachment: {} ({})", filename, contentType);
                }
            }
        }

        return attachments;
    }
}

