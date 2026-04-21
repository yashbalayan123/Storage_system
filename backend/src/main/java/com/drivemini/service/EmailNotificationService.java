package com.drivemini.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class EmailNotificationService {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    // ── Upload Notification ───────────────────────────────────

    @Async
    public void sendUploadNotification(String toEmail, String username, String fileName, long fileSizeBytes) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String fileSize = formatFileSize(fileSizeBytes);
        String subject = "✅ File Uploaded — " + fileName;
        String body = buildUploadEmailHtml(username, fileName, fileSize, timestamp);
        sendHtmlEmail(toEmail, subject, body);
    }

    // ── Delete Notification ───────────────────────────────────

    @Async
    public void sendDeleteNotification(String toEmail, String username, String fileName) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String subject = "🗑️ File Deleted — " + fileName;
        String body = buildDeleteEmailHtml(username, fileName, timestamp);
        sendHtmlEmail(toEmail, subject, body);
    }

    // ── Internal Send ─────────────────────────────────────────

    private void sendHtmlEmail(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail, "Drive Mini");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true); // true = HTML
            mailSender.send(message);
            log.info("📧 Email sent to {} — Subject: {}", to, subject);
        } catch (MessagingException e) {
            log.error("❌ Failed to send email to {}: {}", to, e.getMessage());
        } catch (Exception e) {
            log.error("❌ Unexpected error sending email to {}: {}", to, e.getMessage());
        }
    }

    // ── HTML Templates ────────────────────────────────────────

    private String buildUploadEmailHtml(String username, String fileName, String fileSize, String timestamp) {
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8"/>
                  <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
                  <title>File Uploaded</title>
                </head>
                <body style="margin:0;padding:0;background-color:#0f0f1a;font-family:'Segoe UI',Arial,sans-serif;">
                  <table width="100%%" cellpadding="0" cellspacing="0" style="background-color:#0f0f1a;padding:40px 0;">
                    <tr>
                      <td align="center">
                        <table width="600" cellpadding="0" cellspacing="0" style="background-color:#1a1a2e;border-radius:16px;overflow:hidden;border:1px solid #2a2a4a;">

                          <!-- Header -->
                          <tr>
                            <td style="background:linear-gradient(135deg,#6366f1 0%%,#8b5cf6 100%%);padding:32px 40px;text-align:center;">
                              <div style="font-size:32px;margin-bottom:8px;">☁️</div>
                              <h1 style="margin:0;color:#ffffff;font-size:24px;font-weight:700;letter-spacing:-0.5px;">Drive Mini</h1>
                              <p style="margin:4px 0 0;color:#c7d2fe;font-size:13px;">Your personal cloud storage</p>
                            </td>
                          </tr>

                          <!-- Status Banner -->
                          <tr>
                            <td style="background-color:#16213e;padding:24px 40px;text-align:center;border-bottom:1px solid #2a2a4a;">
                              <div style="display:inline-block;background:linear-gradient(135deg,#059669,#10b981);border-radius:50%%;width:56px;height:56px;line-height:56px;font-size:28px;margin-bottom:12px;">✅</div>
                              <h2 style="margin:0;color:#ffffff;font-size:20px;font-weight:600;">File Uploaded Successfully</h2>
                              <p style="margin:6px 0 0;color:#94a3b8;font-size:14px;">Hey <strong style="color:#a5b4fc;">%s</strong>, your file is now safely stored in Drive Mini.</p>
                            </td>
                          </tr>

                          <!-- File Details -->
                          <tr>
                            <td style="padding:32px 40px;">
                              <table width="100%%" cellpadding="0" cellspacing="0" style="background-color:#0f0f1a;border-radius:12px;border:1px solid #2a2a4a;overflow:hidden;">
                                <tr>
                                  <td style="padding:20px 24px;border-bottom:1px solid #2a2a4a;">
                                    <p style="margin:0;color:#64748b;font-size:11px;text-transform:uppercase;letter-spacing:1px;font-weight:600;">File Name</p>
                                    <p style="margin:4px 0 0;color:#e2e8f0;font-size:15px;font-weight:500;word-break:break-all;">📄 %s</p>
                                  </td>
                                </tr>
                                <tr>
                                  <td style="padding:20px 24px;border-bottom:1px solid #2a2a4a;">
                                    <p style="margin:0;color:#64748b;font-size:11px;text-transform:uppercase;letter-spacing:1px;font-weight:600;">File Size</p>
                                    <p style="margin:4px 0 0;color:#e2e8f0;font-size:15px;font-weight:500;">📦 %s</p>
                                  </td>
                                </tr>
                                <tr>
                                  <td style="padding:20px 24px;">
                                    <p style="margin:0;color:#64748b;font-size:11px;text-transform:uppercase;letter-spacing:1px;font-weight:600;">Uploaded At</p>
                                    <p style="margin:4px 0 0;color:#e2e8f0;font-size:15px;font-weight:500;">🕐 %s</p>
                                  </td>
                                </tr>
                              </table>
                            </td>
                          </tr>

                          <!-- Footer -->
                          <tr>
                            <td style="background-color:#0f0f1a;padding:24px 40px;text-align:center;border-top:1px solid #2a2a4a;">
                              <p style="margin:0;color:#475569;font-size:12px;line-height:1.6;">
                                If you did not perform this action, please change your password immediately.<br/>
                                This is an automated message from <strong>Drive Mini</strong> — do not reply.
                              </p>
                            </td>
                          </tr>

                        </table>
                      </td>
                    </tr>
                  </table>
                </body>
                </html>
                """.formatted(username, fileName, fileSize, timestamp);
    }

    private String buildDeleteEmailHtml(String username, String fileName, String timestamp) {
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8"/>
                  <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
                  <title>File Deleted</title>
                </head>
                <body style="margin:0;padding:0;background-color:#0f0f1a;font-family:'Segoe UI',Arial,sans-serif;">
                  <table width="100%%" cellpadding="0" cellspacing="0" style="background-color:#0f0f1a;padding:40px 0;">
                    <tr>
                      <td align="center">
                        <table width="600" cellpadding="0" cellspacing="0" style="background-color:#1a1a2e;border-radius:16px;overflow:hidden;border:1px solid #2a2a4a;">

                          <!-- Header -->
                          <tr>
                            <td style="background:linear-gradient(135deg,#6366f1 0%%,#8b5cf6 100%%);padding:32px 40px;text-align:center;">
                              <div style="font-size:32px;margin-bottom:8px;">☁️</div>
                              <h1 style="margin:0;color:#ffffff;font-size:24px;font-weight:700;letter-spacing:-0.5px;">Drive Mini</h1>
                              <p style="margin:4px 0 0;color:#c7d2fe;font-size:13px;">Your personal cloud storage</p>
                            </td>
                          </tr>

                          <!-- Status Banner -->
                          <tr>
                            <td style="background-color:#16213e;padding:24px 40px;text-align:center;border-bottom:1px solid #2a2a4a;">
                              <div style="display:inline-block;background:linear-gradient(135deg,#dc2626,#ef4444);border-radius:50%%;width:56px;height:56px;line-height:56px;font-size:28px;margin-bottom:12px;">🗑️</div>
                              <h2 style="margin:0;color:#ffffff;font-size:20px;font-weight:600;">File Permanently Deleted</h2>
                              <p style="margin:6px 0 0;color:#94a3b8;font-size:14px;">Hey <strong style="color:#a5b4fc;">%s</strong>, a file was removed from your Drive Mini storage.</p>
                            </td>
                          </tr>

                          <!-- File Details -->
                          <tr>
                            <td style="padding:32px 40px;">
                              <table width="100%%" cellpadding="0" cellspacing="0" style="background-color:#0f0f1a;border-radius:12px;border:1px solid #2a2a4a;overflow:hidden;">
                                <tr>
                                  <td style="padding:20px 24px;border-bottom:1px solid #2a2a4a;">
                                    <p style="margin:0;color:#64748b;font-size:11px;text-transform:uppercase;letter-spacing:1px;font-weight:600;">Deleted File</p>
                                    <p style="margin:4px 0 0;color:#e2e8f0;font-size:15px;font-weight:500;word-break:break-all;">📄 %s</p>
                                  </td>
                                </tr>
                                <tr>
                                  <td style="padding:20px 24px;">
                                    <p style="margin:0;color:#64748b;font-size:11px;text-transform:uppercase;letter-spacing:1px;font-weight:600;">Deleted At</p>
                                    <p style="margin:4px 0 0;color:#e2e8f0;font-size:15px;font-weight:500;">🕐 %s</p>
                                  </td>
                                </tr>
                              </table>

                              <!-- Warning Box -->
                              <table width="100%%" cellpadding="0" cellspacing="0" style="margin-top:16px;background-color:#1c0a0a;border-radius:12px;border:1px solid #7f1d1d;">
                                <tr>
                                  <td style="padding:16px 20px;">
                                    <p style="margin:0;color:#fca5a5;font-size:13px;line-height:1.6;">
                                      ⚠️ <strong>This action is permanent.</strong> Deleted files cannot be recovered. If this was a mistake, please contact support immediately.
                                    </p>
                                  </td>
                                </tr>
                              </table>
                            </td>
                          </tr>

                          <!-- Footer -->
                          <tr>
                            <td style="background-color:#0f0f1a;padding:24px 40px;text-align:center;border-top:1px solid #2a2a4a;">
                              <p style="margin:0;color:#475569;font-size:12px;line-height:1.6;">
                                If you did not perform this action, please change your password immediately.<br/>
                                This is an automated message from <strong>Drive Mini</strong> — do not reply.
                              </p>
                            </td>
                          </tr>

                        </table>
                      </td>
                    </tr>
                  </table>
                </body>
                </html>
                """.formatted(username, fileName, timestamp);
    }

    // ── Utility ───────────────────────────────────────────────

    private String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        DecimalFormat df = new DecimalFormat("#.##");
        if (bytes < 1024 * 1024) return df.format(bytes / 1024.0) + " KB";
        if (bytes < 1024L * 1024 * 1024) return df.format(bytes / (1024.0 * 1024)) + " MB";
        return df.format(bytes / (1024.0 * 1024 * 1024)) + " GB";
    }
}
