/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Program.DAO;
import Program.Model.Student;
import Program.Util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Admin
 */
public class StudentDAO {
    public List<Student> findAllStudent()throws SQLException{
        List<Student> studentList = new ArrayList<>();
        String sql = "select * from student_details";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery() )  {
            while (rs.next()) {
                Student student = new Student(rs.getString("student_id"),rs.getString("student_name"),rs.getString("email"),rs.getString("class"));
                studentList.add(student);                
            }           
        }
        return studentList;
    }
    public Student findById(String studentID) throws SQLException {
        String sql = "select * from student_details where student_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql))
        {
            pst.setString(1, studentID);
            try (ResultSet rs = pst.executeQuery())
            {
                if (rs.next()){
                    return new Student(rs.getString("student_id"),rs.getString("student_name"),rs.getString("email"),rs.getString("class"));
                }
            }
            
        }
        return null;
    }
    
    public boolean add(Student student) throws SQLException {
        String sql = "insert into student_details(student_id,student_name,email,class) values(?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1,student.getId());
            pst.setString(2,student.getName());
            pst.setString(3, student.getEmail());
            pst.setString(4, student.getStudentClass());
            return pst.executeUpdate()>0;
        }
    }
    public boolean delete(String studentID) throws SQLException {
        String sql = "delete from student_details where student_id=?";
         try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, studentID);
            return pst.executeUpdate() > 0;
        }
    }
    public boolean update(Student student) throws SQLException {
        String sql ="update student_details set student_name = ?, email = ?, class = ? where student_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, student.getName());
            pst.setString(2, student.getEmail());
            pst.setString(3, student.getStudentClass());
            pst.setString(4, student.getId());
            return pst.executeUpdate() > 0;
        }
    }
    
}
