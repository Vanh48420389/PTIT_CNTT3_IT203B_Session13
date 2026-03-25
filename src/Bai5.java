import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

class DatabaseHelper {
    private final static String DRIVER = "com.mysql.cj.jdbc.Driver";
    private final static String URL = "jdbc:mysql://localhost:3306/demo_db";
    private final static String USER = "root";
    private final static String PASSWORD = "root";

    public static Connection getConnection() throws SQLException, ClassNotFoundException {
        Class.forName(DRIVER);
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

class BenhNhanController {

    public void xemGiuongTrong() {
        String sql = "SELECT maGiuong FROM GiuongBenh WHERE trangThai = 'Trống'";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("--- DANH SÁCH GIƯỜNG TRỐNG ---");
            boolean hasBed = false;
            while (rs.next()) {
                System.out.print(rs.getString("maGiuong") + " | ");
                hasBed = true;
            }
            if (!hasBed) System.out.print("Hiện tại không còn giường trống.");
            System.out.println("\n------------------------------");

        } catch (Exception e) {
            System.out.println("Lỗi hệ thống khi tải danh sách giường: " + e.getMessage());
        }
    }

    public void tiepNhanBenhNhan(String ten, int tuoi, String maGiuong, double tien) {
        Connection conn = null;
        PreparedStatement psCheck = null;
        PreparedStatement psBenhNhan = null;
        PreparedStatement psGiuong = null;
        PreparedStatement psTaiChinh = null;
        ResultSet rsCheck = null;
        ResultSet rsKey = null;

        try {
            conn = DatabaseHelper.getConnection();
            conn.setAutoCommit(false);

            String sqlCheck = "SELECT trangThai FROM GiuongBenh WHERE maGiuong = ?";
            psCheck = conn.prepareStatement(sqlCheck);
            psCheck.setString(1, maGiuong);
            rsCheck = psCheck.executeQuery();

            if (!rsCheck.next()) {
                throw new Exception("Mã giường không tồn tại trên hệ thống!");
            }
            if (!rsCheck.getString("trangThai").equalsIgnoreCase("Trống")) {
                throw new Exception("Giường này đã có người nằm, vui lòng chọn giường khác!");
            }

            String sqlBenhNhan = "INSERT INTO BenhNhan (tenBenhNhan, tuoi, maGiuong) VALUES (?, ?, ?)";
            psBenhNhan = conn.prepareStatement(sqlBenhNhan, Statement.RETURN_GENERATED_KEYS);
            psBenhNhan.setString(1, ten);
            psBenhNhan.setInt(2, tuoi);
            psBenhNhan.setString(3, maGiuong);
            psBenhNhan.executeUpdate();

            int maBenhNhanMoi = -1;
            rsKey = psBenhNhan.getGeneratedKeys();
            if (rsKey.next()) {
                maBenhNhanMoi = rsKey.getInt(1);
            } else {
                throw new Exception("Không thể khởi tạo mã hồ sơ bệnh nhân.");
            }

            String sqlGiuong = "UPDATE GiuongBenh SET trangThai = 'Đã có người' WHERE maGiuong = ?";
            psGiuong = conn.prepareStatement(sqlGiuong);
            psGiuong.setString(1, maGiuong);
            psGiuong.executeUpdate();

            String sqlTaiChinh = "INSERT INTO TaiChinh (maBenhNhan, soTien, loaiGiaoDich) VALUES (?, ?, 'Tạm ứng nhập viện')";
            psTaiChinh = conn.prepareStatement(sqlTaiChinh);
            psTaiChinh.setInt(1, maBenhNhanMoi);
            psTaiChinh.setDouble(2, tien);
            psTaiChinh.executeUpdate();

            conn.commit();
            System.out.println("=> THÀNH CÔNG: Đã tiếp nhận bệnh nhân " + ten + ", xếp giường " + maGiuong);

        } catch (Exception e) {
            System.out.println("=> THẤT BẠI: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                    System.out.println("Hệ thống đã Rollback an toàn.");
                } catch (Exception ex) {
                    System.out.println("Lỗi Rollback: " + ex.getMessage());
                }
            }
        } finally {
            try {
                if (rsKey != null) rsKey.close();
                if (rsCheck != null) rsCheck.close();
                if (psCheck != null) psCheck.close();
                if (psBenhNhan != null) psBenhNhan.close();
                if (psGiuong != null) psGiuong.close();
                if (psTaiChinh != null) psTaiChinh.close();
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (Exception e) {
                System.out.println("Lỗi đóng tài nguyên: " + e.getMessage());
            }
        }
    }
}

class LeTanView {
    private final BenhNhanController controller = new BenhNhanController();
    private final Scanner scanner = new Scanner(System.in);

    public void hienThiMenu() {
        while (true) {
            System.out.println("\n=== HỆ THỐNG LỄ TÂN RIKKEI HOSPITAL ===");
            System.out.println("1. Xem tình trạng giường bệnh trống");
            System.out.println("2. Tiếp nhận bệnh nhân nội trú (1 chạm)");
            System.out.println("3. Thoát chương trình");
            System.out.print("Vui lòng chọn chức năng (1-3): ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    controller.xemGiuongTrong();
                    break;
                case "2":
                    xuLyTiepNhan();
                    break;
                case "3":
                    System.out.println("Đã đóng hệ thống.");
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ, vui lòng nhập lại!");
            }
        }
    }

    private void xuLyTiepNhan() {
        try {
            System.out.print("Nhập tên bệnh nhân: ");
            String ten = scanner.nextLine().trim();
            if (ten.isEmpty()) throw new Exception("Tên bệnh nhân không được để trống.");

            System.out.print("Nhập tuổi: ");
            int tuoi = Integer.parseInt(scanner.nextLine().trim());
            if (tuoi <= 0 || tuoi > 150) throw new Exception("Tuổi không hợp lệ.");

            System.out.print("Nhập mã giường muốn xếp: ");
            String maGiuong = scanner.nextLine().trim();
            if (maGiuong.isEmpty()) throw new Exception("Mã giường không được để trống.");

            System.out.print("Nhập số tiền tạm ứng (VNĐ): ");
            double tien = Double.parseDouble(scanner.nextLine().trim());
            if (tien < 0) throw new Exception("Số tiền không được âm.");

            controller.tiepNhanBenhNhan(ten, tuoi, maGiuong, tien);

        } catch (NumberFormatException e) {
            System.out.println("=> LỖI NHẬP LIỆU: Tuổi và Số tiền phải là chữ số!");
        } catch (Exception e) {
            System.out.println("=> LỖI NHẬP LIỆU: " + e.getMessage());
        }
    }
}

public class Bai5 {
    public static void main(String[] args) {
        LeTanView view = new LeTanView();
        view.hienThiMenu();
    }
}