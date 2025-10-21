/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Program.DAO;
import Program.Model.IssueRecord;
import Program.Util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 *
 * @author Admin
 */
public class IssueDAO {
    
    public List<IssueRecord> findAll() throws SQLException {
        List<IssueRecord> issueRecordList = new ArrayList<>();
        String sql = "select * from issue_book_details";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
              ResultSet rs = pst.executeQuery()) {
            while (rs.next())
            {
                IssueRecord record = new IssueRecord();
                record.setId(rs.getInt("id"));
                record.setBookId(rs.getInt("book_id"));
                record.setBookName(rs.getString("book_name"));
                record.setStudentID(rs.getString("student_id"));
                record.setStudentName(rs.getString("student_name"));
                record.setIssueDate(rs.getDate("issue_date"));
                record.setDueDate(rs.getDate("due_date"));
                record.setStatus(rs.getString("status"));
                
                
                issueRecordList.add(record);
            }                
        }
        return issueRecordList;        
        
    }
    public List<IssueRecord> findAllByStatus(String status) throws SQLException {
        List<IssueRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM issue_book_details WHERE status = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            
            pst.setString(1, status);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    IssueRecord record = new IssueRecord();
                    record.setId(rs.getInt("id"));
                    record.setBookId(rs.getInt("book_id"));
                    record.setBookName(rs.getString("book_name"));
                    record.setStudentID(rs.getString("student_id"));
                    record.setStudentName(rs.getString("student_name"));
                    record.setIssueDate(rs.getDate("issue_date"));
                    record.setDueDate(rs.getDate("due_date"));
                    record.setStatus(rs.getString("status"));
                    records.add(record);
                }
            }
        }
        return records;
    }
     public boolean create(IssueRecord record) throws SQLException {
        String sql = "INSERT INTO issue_book_details(book_id, book_name, student_id, student_name, issue_date, due_date, status) VALUES(?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, record.getBookId());
            pst.setString(2, record.getBookName());
            pst.setString(3, record.getStudentID());
            pst.setString(4, record.getStudentName());
            pst.setDate(5, new java.sql.Date(record.getIssueDate().getTime()));
            pst.setDate(6, new java.sql.Date(record.getDueDate().getTime()));
            pst.setString(7, record.getStatus());
            return pst.executeUpdate() > 0;
        }
    }
    public boolean updateStatus(int issueId, String newStatus) throws SQLException {
        String sql = "UPDATE issue_book_details SET status = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, newStatus);
            pst.setInt(2, issueId);

            return pst.executeUpdate() > 0;
        }
    }
    public boolean isAlreadyIssued(int bookId, String studentId) throws SQLException {
        String sql = "SELECT 1 FROM issue_book_details WHERE book_id = ? AND student_id = ? AND status = 'pending'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, bookId);
            pst.setString(2, studentId);

            try (ResultSet rs = pst.executeQuery()) {
                return rs.next(); 
            }
        }
    }
    public IssueRecord findPendingIssue(int bookId, String studentId) throws SQLException {
        String sql = "SELECT * FROM issue_book_details WHERE book_id = ? AND student_id = ? AND status = 'pending'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, bookId);
            pst.setString(2, studentId);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    IssueRecord record = new IssueRecord();
                    record.setId(rs.getInt("id"));
                    record.setBookId(rs.getInt("book_id"));
                    record.setBookName(rs.getString("book_name"));
                    record.setStudentID(rs.getString("student_id"));
                    record.setStudentName(rs.getString("student_name"));
                    record.setIssueDate(rs.getDate("issue_date"));
                    record.setDueDate(rs.getDate("due_date"));
                    record.setStatus(rs.getString("status"));
                    return record;
                }
            }
        }
        return null;
     }
    public List<IssueRecord> findDefaulters() throws SQLException {
        List<IssueRecord> records = new ArrayList<>();   
        String sql = "SELECT * FROM issue_book_details WHERE due_date < CURDATE() AND status = 'pending'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            
            while (rs.next()) {
                IssueRecord record = new IssueRecord();
                record.setId(rs.getInt("id"));
                record.setBookId(rs.getInt("book_id"));
                record.setBookName(rs.getString("book_name"));
                record.setStudentID(rs.getString("student_id"));
                record.setStudentName(rs.getString("student_name"));
                record.setIssueDate(rs.getDate("issue_date"));
                record.setDueDate(rs.getDate("due_date"));
                record.setStatus(rs.getString("status"));
                records.add(record);
            }
        }
        return records;
    }
    public List<IssueRecord> findByDateRange(Date fromDate, Date toDate) throws SQLException {
        return findWithCriteria("SELECT * FROM issue_book_details WHERE issue_date BETWEEN ? AND ?", new Object[]{fromDate, toDate});
    }
   private List<IssueRecord> findWithCriteria(String sql, Object[] params) throws SQLException {
        List<IssueRecord> records = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            if (params != null) {
                for (int i = 0; i < params.length; i++) {
                    pst.setObject(i + 1, params[i]);
                }
            }

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    IssueRecord record = new IssueRecord();
                record.setId(rs.getInt("id"));
                record.setBookId(rs.getInt("book_id"));
                record.setBookName(rs.getString("book_name"));
                record.setStudentID(rs.getString("student_id"));
                record.setStudentName(rs.getString("student_name"));
                record.setIssueDate(rs.getDate("issue_date"));
                record.setDueDate(rs.getDate("due_date"));
                record.setStatus(rs.getString("status"));
                    records.add(record);
                }
            }
        }
        return records;
}
    
    
}
