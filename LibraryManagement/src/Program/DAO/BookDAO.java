/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Program.DAO;
import Program.Model.Book;
import Program.Util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Admin
 */
public class BookDAO {
    
    public List<Book> findAll() throws SQLException {
        List<Book> bookList = new ArrayList<>();
        String sql = "select * from book_details";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
              ResultSet rs = pst.executeQuery()) {
            while (rs.next())
            {
                Book book = new Book(rs.getInt("book_id"),rs.getString("book_name"),rs.getString("author"),rs.getInt("quantity"));
                bookList.add(book);
            }                
        }
        return bookList;                
    }
    public Book findById(int bookId) throws SQLException {
        String sql = "select * from book_details where book_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql))
        {
            pst.setInt(1, bookId);
            try (ResultSet rs = pst.executeQuery())
            {
                if (rs.next()){
                    return new Book(rs.getInt("book_id"),rs.getString("book_name"),rs.getString("author"),rs.getInt("quantity"));
                }
            }
            
        }
        return null;
    }
    public boolean add(Book book) throws SQLException {
        String sql = "insert into book_details(book_id,book_name,author,quantity) values(?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1,book.getId());
            pst.setString(2,book.getName());
            pst.setString(3, book.getAuthor());
            pst.setInt(4, book.getQuantity());
            return pst.executeUpdate()>0;
        }
    }
    public boolean delete(int bookId) throws SQLException {
        String sql = "DELETE FROM book_details WHERE book_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, bookId);
            return pst.executeUpdate() > 0;
        }
    }
    public boolean update(Book book) throws SQLException {
        String sql = "UPDATE book_details SET book_name = ?, author = ?, quantity = ? WHERE book_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, book.getName());
            pst.setString(2, book.getAuthor());
            pst.setInt(3, book.getQuantity());
            pst.setInt(4, book.getId());

            return pst.executeUpdate() > 0;
        }
    }
    public boolean updateQuantity(int bookId, int change) throws SQLException {
        String sql = "UPDATE book_details SET quantity = quantity + ? WHERE book_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, change);
            pst.setInt(2, bookId);
            return pst.executeUpdate() > 0;
        }
    }
}
