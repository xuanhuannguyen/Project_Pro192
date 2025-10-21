/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Program.Util;

import java.text.Normalizer;

/**
 *
 * @author Admin
 */
public class ConvertWord {
    public static String removeVietNameseAccent(String str)
        {
        String temp = Normalizer.normalize(str, Normalizer.Form.NFD); // Tách dấu Ánh = A ' nh
        temp = temp.replaceAll("\\p{InCombiningDiacriticalMarks}+", ""); // loại bỏ các ký tư đó
        
        temp = temp.replaceAll("đ", "d");
        temp = temp.replaceAll("Đ", "D");
        return temp.toLowerCase();
        }
}
