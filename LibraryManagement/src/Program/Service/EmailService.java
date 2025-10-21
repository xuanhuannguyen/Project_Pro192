/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Program.Service;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.json.JSONObject;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;        
/**s
 *
 * @author Admin
 */
public class EmailService {
    private static final String API_KEY = "6ae83743d8f147b79ec77d89206d1853";
    private static final String API_URL = "https://emailvalidation.abstractapi.com/v1/?api_key=" + API_KEY;
    private final String senderEmail = "xunhuns21@gmail.com";     // Địa chỉ email Gmail của bạn
    private final String senderPassword = "loio cvyg jzwa lzog";
    private final HttpClient client = HttpClient.newHttpClient();
    
    
    public boolean isEmailDeliverable(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }

        try {
            String urlToCall = API_URL + "&email=" + email;

            // 2. Tạo và gửi yêu cầu HTTP GET
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(urlToCall)).build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            // 3. Phân tích kết quả JSON trả về
            JSONObject jsonResponse = new JSONObject(response.body());

            // 4. Lấy giá trị của trường "deliverability"
            String deliverability = jsonResponse.optString("deliverability", "UNKNOWN");
            System.out.println("Kết quả kiểm tra email '" + email + "': " + deliverability);

            // API trả về "DELIVERABLE" nếu email chắc chắn có thể nhận thư.
            return "DELIVERABLE".equalsIgnoreCase(deliverability);

        } catch (Exception e) {
            System.err.println("Lỗi khi gọi API kiểm tra email: " + e.getMessage());
            // Nếu có lỗi API (ví dụ: mất mạng, hết lượt gọi miễn phí),
            // ta tạm thời bỏ qua bước kiểm tra và mặc định là hợp lệ để không chặn người dùng.
            // Hoặc bạn có thể trả về `false` để yêu cầu người dùng thử lại sau.
            return true; 
        }
    }
    
    public void sendOtpEmail(String recipientEmail, String username, String otp) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        // 2. Tạo Session với Authenticator
        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(senderEmail, senderPassword);
            }
        });

        try {
            // 3. Soạn và Gửi Email
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(senderEmail));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject("This is OTP for reset password");

            String emailContent = String.format(
                "Hello %s,\n\nThis is your OTP: %s\n\nAnd this will expire after 5 minutes.",
                username, otp
            );
            message.setText(emailContent);
            Transport.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Send OTP fail", e);
        }
    }
}
