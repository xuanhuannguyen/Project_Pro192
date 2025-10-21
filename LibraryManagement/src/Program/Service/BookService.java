/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Program.Service;
import Program.DAO.BookDAO;
import Program.Model.Book;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
/**
 *
 * @author Admin
 */
public class BookService {
    private BookDAO bookDAO;

    public BookService() {
    this.bookDAO = new BookDAO();
    }
    public List<Book> getAllBooks() throws SQLException {
        return bookDAO.findAll();
    }
    
    public Book getBookById(int bookId) throws SQLException {
        return bookDAO.findById(bookId);
    }
    public void addBook(Book book) throws SQLException,IllegalArgumentException {
        if (book.getName() == null || book.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Enter name book!");
        }
        if (book.getQuantity()<0 || book.getId()<0)
            throw new IllegalArgumentException("Book quantity and ID can't be negative number");
        if (bookDAO.findById(book.getId()) != null)
        {
            throw new IllegalArgumentException("This id is exsit");
        }
        boolean success = bookDAO.add(book);
        if (!success) {
            throw new SQLException("Add book fail by error system");
        }
    }
    public boolean updateBook(Book book) throws SQLException,IllegalArgumentException {
        if (book.getName() == null || book.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Enter name book!");
        }
        if (book.getQuantity()<0 || book.getId()<0)
        throw new IllegalArgumentException("Book quantity and ID can't be negative number");
        return bookDAO.update(book);
        
        
    }
    public boolean decreaseBookQuantity(int boodId) throws SQLException {
        return bookDAO.updateQuantity(boodId, -1);
    }
    public boolean increaseBookQuantity(int boodId) throws SQLException {
        return bookDAO.updateQuantity(boodId, 1);
    }
    
    public boolean deteleBook(int bookId) throws SQLException {
        return bookDAO.delete(bookId);
    }
    public List<Book> search(Predicate<Book> p) throws SQLException {
        List<Book> rs = new ArrayList<>();
        List<Book> list = bookDAO.findAll();
        for (Book book : list) 
            if (p.test(book)) rs.add(book);
        
        return rs;
        
    }
    public List<Book> sort(int n) throws SQLException {
        List<Book> list = bookDAO.findAll();
        switch(n) {
            case 1 :
            {
                list.sort(Comparator.comparing(Book::getId));
                break;
            }
            case 2 :
            {
                list.sort(Comparator.comparing(Book::getName));
                break;
            }
            case 3 :
            {
                list.sort(Comparator.comparing(Book::getAuthor));
                break;
            }
            case 4 :
            {
                list.sort(Comparator.comparing(Book::getQuantity));
                break;
            }
        }
        return list;
    }
}
