/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Program.Service;
import java.sql.SQLException;
import java.util.List;
import Program.DAO.StudentDAO;
import Program.Model.Student;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.function.Predicate;
import java.util.regex.Pattern;
/**
 *
 * @author Admin
 */
public class StudentService {
    private StudentDAO studentDAO;
    private EmailService emailService;
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$");
    public StudentService() {
    studentDAO = new StudentDAO();
    emailService = new EmailService();
    }
    public List<Student> getAllStudent() throws SQLException {
        return studentDAO.findAllStudent();    
    }
    public Student getStudentById(String studentID) throws SQLException {
        return studentDAO.findById(studentID);
    }    
    public void addStudent(Student student) throws SQLException,IllegalArgumentException {
        if (student.getId() == null || student.getId().trim().isEmpty() ||
            student.getName() == null || student.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Enter student ID and name!");
        }
         if (student.getEmail() != null && !student.getEmail().isEmpty() && !EMAIL_PATTERN.matcher(student.getEmail()).matches()) {
            throw new IllegalArgumentException("Email not valid!");
        }
         if (student.getEmail() != null && !student.getEmail().isEmpty()) {
            // Chỉ gọi API sau khi đã chắc chắn email đúng định dạng
            boolean isDeliverable = emailService.isEmailDeliverable(student.getEmail());
            
            if (!isDeliverable) {
                // Nếu API báo email không tồn tại, ném lỗi để View bắt và hiển thị
                throw new IllegalArgumentException("This email not exist or can not receipt message!");
            }
        }
        if (studentDAO.findById(student.getId()) != null)
        {
            throw new IllegalArgumentException("ID is exsit!");
        }
        boolean success = studentDAO.add(student);
        if (!success) 
        {
            throw new IllegalArgumentException("Add student fail");
        }
    }
    public boolean updateStudent(Student student) throws SQLException,IllegalArgumentException {
        if (student.getName() == null || student.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Enter student name!");
        }
        if (student.getEmail() != null && !student.getEmail().isEmpty() && !EMAIL_PATTERN.matcher(student.getEmail()).matches()) {
            throw new IllegalArgumentException("Email not valid!");
        }
        return studentDAO.update(student);
    }
    
    public boolean deleteStudent(String studentId) throws SQLException {
        return studentDAO.delete(studentId);
    }
    public List<Student> search(Predicate<Student> p) throws SQLException {
        List<Student> rs = new ArrayList<>();
        List<Student> list = studentDAO.findAllStudent();
        for (Student student : list ) {
            if (p.test(student)) rs.add(student);
        }
        return rs;
    }
    public List<Student> sort(int n) throws SQLException {
        List<Student> list = studentDAO.findAllStudent();
        switch (n) {
            case 1 :
            {
                list.sort(Comparator.comparing(Student::getId));
                break;
            }
            case 2 :
            {
                list.sort(Comparator.comparing(Student::getName));
                break;
            }
            case 3 :
            {
                list.sort(Comparator.comparing(Student::getStudentClass));
                break;
            }
        }
        return list;
    }
}
