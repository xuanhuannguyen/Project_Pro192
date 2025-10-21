/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Program.Service;
import Program.DAO.UserDAO;
import Program.Model.User;
import java.security.SecureRandom;
import java.sql.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.Date;
/**
 *
 * @author Admin
 */

public class UserService {
    private UserDAO userDAO;
    private EmailService emailService;
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^0\\d{9}$");
    public UserService() {
          this.userDAO = new UserDAO();
          emailService = new EmailService();
    }
    
    
    public boolean register(User user ) throws SQLException {
       if (user.getUserName() == null || user.getUserName().trim().isEmpty() || user.getPassWord() == null || user.getPassWord().isEmpty()) 
       {
           throw new IllegalArgumentException("Username and password can't be empty!");
       }
       if (user.getEmail() != null && !user.getEmail().isEmpty() && !EMAIL_PATTERN.matcher(user.getEmail()).matches()) {
            throw new IllegalArgumentException("Email not valid!");
       }
       if (user.getEmail() != null && !user.getEmail().isEmpty()) {
            // Chỉ gọi API sau khi đã chắc chắn email đúng định dạng
            boolean isDeliverable = emailService.isEmailDeliverable(user.getEmail());
            
            if (!isDeliverable) {
                // Nếu API báo email không tồn tại, ném lỗi để View bắt và hiển thị
                throw new IllegalArgumentException("This email not exist or can not receipt message!");
            }
        }
       if (user.getContact() != null && !user.getContact().isEmpty() && !PHONE_PATTERN.matcher(user.getContact()).matches()) {
            throw new IllegalArgumentException("Contact not valid");
        }
       
       boolean isCreated = userDAO.create(user);
       if (!isCreated) 
       {
           throw new IllegalArgumentException("Username is exist!");
       }
       return true;
    }
     
    public boolean login(String username,String password) throws SQLException {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        if (password == null || password.isEmpty()) return false;
        
        User user = userDAO.findByUsernameAndPassword(username, password);
        return user !=null;
    }
    
   public void initiateOtpPasswordReset(String username) throws SQLException, IllegalArgumentException {
       if (username.isEmpty())throw new IllegalArgumentException("Enter username");
       User user = userDAO.findByUsername(username);
       if (user == null )
       {
           throw new IllegalArgumentException("Username not exist!");
       }
       String plainOtp = new SecureRandom().ints(0, 10).limit(6).mapToObj(String::valueOf).collect(Collectors.joining());
       String hashedOtp = plainOtp;
       long expiryTime = System.currentTimeMillis() + 5 * 60 * 1000;
       userDAO.saveOtpByUsername(username, hashedOtp, new Timestamp(expiryTime));
       emailService.sendOtpEmail(user.getEmail(), user.getUserName(), plainOtp);
       
   }
    
   public boolean completeOtpPasswordReset(String username, String plainOtp, String newPassword) throws SQLException, IllegalStateException {
        User user = userDAO.findByUsername(username);
        if (username.isEmpty() || plainOtp.isEmpty() || newPassword.isEmpty())
            throw new IllegalStateException("Enter full infor!");
        if (user == null || user.getOtp() == null || user.getTimeExpired()== null) {
            throw new IllegalStateException("Reset not valid");
        }
        if (user.getTimeExpired().before(new Date())) {
            throw new IllegalStateException("OTP Expired");
        }
        
        // boolean isOtpCorrect = BCrypt.verifyer().verify(...);
        boolean isOtpCorrect = user.getOtp().equals(plainOtp); // Tạm thời
        
        if (isOtpCorrect) {
            // String hashedNewPassword = BCrypt.hash(newPassword);
            return userDAO.updatePasswordAndClearOtp(user.getUserName(), newPassword);
        }
        return false;
    }
    
    
    
}
