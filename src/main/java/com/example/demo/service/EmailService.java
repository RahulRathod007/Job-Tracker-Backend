package com.example.demo.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Async
    public void sendStatusUpdateEmail(String toEmail, String applicantName,
                                      String jobTitle, String companyName,
                                      String status) {
        try {
            EmailContent c = buildContent(applicantName, jobTitle, companyName, status);
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject(c.subject);
            helper.setText(buildHtml(c), true);
            mailSender.send(msg);
        } catch (MessagingException e) {
            System.err.println("[EmailService] Failed to send to " + toEmail + ": " + e.getMessage());
        }
    }

    // ── Build different content per status ────────────────────────
    private EmailContent buildContent(String name, String jobTitle,
                                      String company, String status) {
        return switch (status.toUpperCase()) {

            case "RESUME_VIEWED" -> new EmailContent(
                "👀 Your resume was viewed — " + jobTitle,
                "Your Resume Was Viewed!",
                "#f7b731",
                "Hi <strong>" + name + "</strong>! An employer at <strong>" + company +
                "</strong> has viewed your resume for <strong>" + jobTitle + "</strong>." +
                "<br><br>This is a positive sign — stay prepared and keep an eye on updates.",
                "View My Applications"
            );

            case "SHORTLISTED" -> new EmailContent(
                "🎯 You've been shortlisted — " + jobTitle,
                "You've Been Shortlisted! 🎯",
                "#43e97b",
                "Congratulations <strong>" + name + "</strong>! You've been shortlisted for " +
                "<strong>" + jobTitle + "</strong> at <strong>" + company + "</strong>." +
                "<br><br>The employer is interested in your profile. Expect further communication soon.",
                "View My Applications"
            );

            case "INTERVIEW_SCHEDULED" -> new EmailContent(
                "📅 Interview scheduled — " + jobTitle,
                "Interview Scheduled! 📅",
                "#00d2ff",
                "Hi <strong>" + name + "</strong>, your interview has been scheduled for " +
                "<strong>" + jobTitle + "</strong> at <strong>" + company + "</strong>." +
                "<br><br>Check your dashboard for any additional details. Good luck — you've got this!",
                "View My Applications"
            );

            case "HIRED" -> new EmailContent(
                "🎊 You got the job! — " + jobTitle,
                "You Got the Job! 🎊",
                "#43e97b",
                "Congratulations <strong>" + name + "</strong>! 🎉 You have been selected for " +
                "<strong>" + jobTitle + "</strong> at <strong>" + company + "</strong>." +
                "<br><br>The employer will reach out with next steps. This is a huge achievement — well done!",
                "Go to Dashboard"
            );

            case "REJECTED" -> new EmailContent(
                "Application update — " + jobTitle,
                "Application Update",
                "#a29bfe",
                "Hi <strong>" + name + "</strong>, thank you for applying for " +
                "<strong>" + jobTitle + "</strong> at <strong>" + company + "</strong>." +
                "<br><br>After careful consideration, the employer has decided to move forward with " +
                "other candidates at this time. Don't be discouraged — keep applying!",
                "Browse More Jobs"
            );

            default -> new EmailContent(
                "Application status update — " + jobTitle,
                "Application Status Updated",
                "#a29bfe",
                "Hi <strong>" + name + "</strong>, your application for <strong>" + jobTitle +
                "</strong> at <strong>" + company + "</strong> has been updated to <strong>" + status + "</strong>.",
                "View My Applications"
            );
        };
    }

    // ── HTML template ─────────────────────────────────────────────
    private String buildHtml(EmailContent c) {
        String btnUrl = switch (c.btnLabel) {
            case "Browse More Jobs" -> frontendUrl + "/jobs";
            case "Go to Dashboard"  -> frontendUrl + "/dashboard";
            default                 -> frontendUrl + "/my-applications";
        };

        return """
        <!DOCTYPE html>
        <html>
        <head><meta charset="UTF-8"/></head>
        <body style="margin:0;padding:0;background:#0d0d14;font-family:'Segoe UI',Arial,sans-serif;">
          <table width="100%%" cellpadding="0" cellspacing="0" style="background:#0d0d14;padding:40px 16px;">
            <tr><td align="center">
              <table width="560" style="max-width:560px;width:100%%;">

                <!-- Logo -->
                <tr><td style="padding-bottom:24px;text-align:center;">
                  <span style="font-size:22px;font-weight:800;color:#fff;">
                    <span style="color:%s;">●</span> Job<span style="color:%s;">Portal</span>
                  </span>
                </td></tr>

                <!-- Card -->
                <tr><td style="background:#16161f;border-radius:20px;border:1px solid rgba(255,255,255,0.07);overflow:hidden;">
                  <!-- Top color bar -->
                  <div style="height:4px;background:%s;"></div>
                  <div style="padding:32px 36px 28px;">
                    <p style="margin:0 0 16px;font-size:22px;font-weight:800;color:#fff;">%s</p>
                    <div style="height:1px;background:rgba(255,255,255,0.06);margin:18px 0;"></div>
                    <p style="margin:0 0 28px;font-size:15px;color:#a0a0c0;line-height:1.75;">%s</p>
                    <table cellpadding="0" cellspacing="0" width="100%%">
                      <tr><td align="center">
                        <a href="%s" style="display:inline-block;background:%s;color:#fff;text-decoration:none;
                           padding:13px 34px;border-radius:12px;font-weight:700;font-size:15px;">
                          %s &rarr;
                        </a>
                      </td></tr>
                    </table>
                  </div>
                  <div style="padding:16px 36px;border-top:1px solid rgba(255,255,255,0.05);text-align:center;">
                    <p style="margin:0;font-size:12px;color:#404060;">
                      You received this because you applied for a job on JobPortal.<br/>
                      &copy; 2025 JobPortal
                    </p>
                  </div>
                </td></tr>

              </table>
            </td></tr>
          </table>
        </body>
        </html>
        """.formatted(
            c.accentColor, c.accentColor,  // logo dots
            c.accentColor,                 // top bar
            c.heading,
            c.body,
            btnUrl,
            c.accentColor,                 // button color
            c.btnLabel
        );
    }

    private record EmailContent(
        String subject,
        String heading,
        String accentColor,
        String body,
        String btnLabel
    ) {}
}