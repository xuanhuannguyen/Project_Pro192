/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Program.Service;
import java.sql.SQLException;
import java.util.Date;
import Program.DAO.IssueDAO;
import Program.Model.Student;
import Program.Model.Book;
import Program.Model.IssueRecord;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
/**
 *
 * @author Admin
 */
public class IssueService {
    private IssueDAO issueDAO;
    private BookService bookService;
    private StudentService studentService;
   
    public IssueService() {
        this.issueDAO = new IssueDAO();
        this.bookService = new BookService();
        this.studentService = new StudentService();
    }
    public List<IssueRecord> getAllRecord() throws SQLException {
        return issueDAO.findAll();
    }
    public void issueBook(int bookId, String studentId, Date issueDate, Date dueDate) throws SQLException,IllegalAccessException {
        if (issueDate == null || dueDate == null || issueDate.after(dueDate)) {
            throw new IllegalAccessException("the Date not valid");
        }
        Book book = bookService.getBookById(bookId);
        if (book == null) {
            throw new IllegalAccessException("This book ID not exsit!");
        }
        Student student = studentService.getStudentById(studentId);
        if (student == null) {
            throw new IllegalAccessException("this student ID not exsit");
        }
         if (book.getQuantity() <= 0) {
            throw new IllegalAccessException("This book not available!");
        }
        if (issueDAO.isAlreadyIssued(bookId, studentId)) {
            throw new IllegalAccessException("This student already issue this book!");
        }
        bookService.decreaseBookQuantity(bookId);
        IssueRecord newRecord = new IssueRecord();
        newRecord.setBookId(bookId);
        newRecord.setBookName(book.getName());
        newRecord.setStudentID(studentId);
        newRecord.setStudentName(student.getName());
        newRecord.setIssueDate(issueDate);
        newRecord.setDueDate(dueDate);
        newRecord.setStatus("pending");
        issueDAO.create(newRecord);
    }
    public List<IssueRecord> getPendingIssues() throws SQLException {
        return issueDAO.findAllByStatus("pending");
    }
    public List<IssueRecord> getDefaulterList() throws SQLException {
        return issueDAO.findDefaulters();
    }
    public List<IssueRecord> getIssuesByDateRange(Date from, Date to) throws SQLException, IllegalArgumentException {
        if (from == null || to == null || from.after(to)) {
            throw new IllegalArgumentException("Time is not valid!");
        }
        return issueDAO.findByDateRange(from, to);
    }
    public boolean returnIssue(int issueId,int bookId) throws SQLException {
        boolean success = false;
        success = issueDAO.updateStatus(issueId,"returned");
        success = bookService.increaseBookQuantity(bookId);
        return success;
        
    }
    public List<IssueRecord> searchPendingBook(Predicate<IssueRecord> p) throws SQLException {
        List<IssueRecord> rs = new ArrayList<>();
        List<IssueRecord> list = issueDAO.findAllByStatus("pending");
        for (IssueRecord record : list) {
            if (p.test(record)) rs.add(record);
        }
        return rs;
    }
    public List<IssueRecord> sort(int n) throws SQLException {
         List<IssueRecord> list = issueDAO.findAllByStatus("pending");
         switch(n) {
             case 1 : {
                 list.sort(Comparator.comparing(IssueRecord::getStudentName));
                 break;
             }
             case 2: {
                 list.sort(Comparator.comparing(IssueRecord::getBookName));
                 break;
             }
             case 3: {
                 list.sort(Comparator.comparing(IssueRecord::getIssueDate));
                 break;
             }                
         }
         return list;
    }
    
}
