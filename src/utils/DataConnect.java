package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataConnect {

    private final static String DRIVER = "com.mysql.cj.jdbc.Driver";
    private final static String URL = "jdbc:mysql://localhost:3306/demo_db";
    private final static String USER = "root";
    private final static String PASSWORD = "123456";

    /**
     * Phương thức thiết lập và trả về đối tượng Connection
     */
    public static Connection getConnection() {
        Connection conn = null;
        try {
            Class.forName(DRIVER);

            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Kết nối CSDL thành công!");

        } catch (ClassNotFoundException e) {
            System.out.println("Lỗi: Không tìm thấy MySQL Driver. Hãy thêm file .jar vào thư viện.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("Lỗi: Cấu hình kết nối URL, USER hoặc PASSWORD không chính xác.");
            e.printStackTrace();
        }
        return conn;
    }

    public static void main(String[] args) {
        getConnection();
    }
}