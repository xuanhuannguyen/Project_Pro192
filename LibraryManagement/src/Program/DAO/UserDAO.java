/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Program.DAO;

import Program.Model.User;
import Program.Util.DBConnection;
import java.sql.*;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
/**
 *
 * @author Admin
 */
public class UserDAO {
    
    
    public User findByUsernameAndPassword(String username,String password) throws SQLException {
        String sql = "select * from user where name = ? and password = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
             pst.setString(1, username);
             pst.setString(2, password);
             try (ResultSet rs = pst.executeQuery()) {
                 if (rs.next())
                 {
                     User user = new User();
                     user.setUserName(rs.getString("name"));
                     user.setPassWord(rs.getString("password"));
                     user.setContact(rs.getString("contact"));
                     user.setEmail(rs.getString("email"));
                     user.setOtp(rs.getString("otp"));
                     return user;                  
                 }                     
             }            
        }    
        return null;
    }
    public boolean create(User user) throws SQLException {
        if (findByUsername(user.getUserName()) != null) {
            return false;
        }
        String sql = "insert into user(name,password,email,contact) values (?,?,?,?)"; 
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1,user.getUserName());
            pst.setString(2, user.getPassWord());
            pst.setString(3, user.getEmail());
            pst.setString(4, user.getContact());
            
            return pst.executeUpdate() > 0;
            
               
        }
    }
    
    // Dùng cho lấy câu hỏi
    public User findByUsername(String username) throws SQLException {
        String sql = "select * from user where name = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
             pst.setString(1, username);
             try (ResultSet rs = pst.executeQuery()) {
                 if (rs.next())
                 {
                     User user = new User();
                     user.setUserName(rs.getString("name"));
                     user.setPassWord(rs.getString("password"));
                     user.setContact(rs.getString("contact"));
                     user.setEmail(rs.getString("email"));
                     user.setOtp(rs.getString("otp"));
                     user.setTimeExpried(rs.getTimestamp("timeexpired"));
                     return user;                  
                 }                     
             }            
        }    
        return null;
    }
    public boolean saveOtpByUsername(String username, String hashedOtp, Timestamp expiry) throws SQLException {
        String sql = "UPDATE user SET otp = ?, timeexpired = ? WHERE name = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, hashedOtp);
            pst.setTimestamp(2, expiry);
            pst.setString(3, username);
            return pst.executeUpdate() > 0;
        }
    }
public boolean updatePasswordAndClearOtp(String userName, String newPassword) throws SQLException {
        String sql = "UPDATE user SET password = ?, otp = NULL, timeexpired = NULL WHERE name = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, newPassword);
            pst.setString(2, userName);
            return pst.executeUpdate() > 0;
        }
    }
    
    
    
    
}
