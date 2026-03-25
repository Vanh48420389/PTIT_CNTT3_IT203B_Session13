import utils.DataConnect;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Bai1 {

    public void capPhatThuoc(int medicineId, int patientId) {
        Connection conn = null;
        PreparedStatement ps1 = null;
        PreparedStatement ps2 = null;

        try {
            conn = DataConnect.getConnection();

            if (conn == null) {
                System.out.println("Không thể kết nối đến Database!");
                return;
            }

            conn.setAutoCommit(false);

            String sqlUpdateInventory = "UPDATE Medicine_Inventory SET quantity = quantity - 1 WHERE medicine_id = ?";
            ps1 = conn.prepareStatement(sqlUpdateInventory);
            ps1.setInt(1, medicineId);
            int rowsUpdated = ps1.executeUpdate();

            if (rowsUpdated == 0) {
                throw new SQLException("Không tìm thấy mã thuốc " + medicineId + " hoặc kho đã hết.");
            }

            int x = 10 / 0;

            String sqlInsertHistory = "INSERT INTO Prescription_History (patient_id, medicine_id, date) VALUES (?, ?, CURDATE())";
            ps2 = conn.prepareStatement(sqlInsertHistory);
            ps2.setInt(1, patientId);
            ps2.setInt(2, medicineId);
            ps2.executeUpdate();

            conn.commit();
            System.out.println("Cấp phát thuốc thành công cho bệnh nhân " + patientId);

        } catch (Exception e) {
            System.out.println("Có lỗi xảy ra: " + e.getMessage());

            if (conn != null) {
                try {
                    conn.rollback();
                    System.out.println("Đã Rollback: Dữ liệu kho thuốc không bị thay đổi.");
                } catch (SQLException ex) {
                    System.out.println("Lỗi khi rollback: " + ex.getMessage());
                }
            }
        } finally {
            try {
                if (ps1 != null) ps1.close();
                if (ps2 != null) ps2.close();
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException ex) {
                System.out.println("Lỗi khi đóng kết nối: " + ex.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        Bai1 bai1 = new Bai1();
        bai1.capPhatThuoc(1, 100);
    }
}

//Phần yêu cầu nộp bài trong ảnh mới rất rõ ràng. Thực ra, những gì chúng ta vừa trao đổi ở trên đã giải quyết trọn vẹn cả hai yêu cầu này rồi.
//
//Để bạn tiện copy và đưa vào báo cáo bài tập của mình, mình đã cấu trúc lại câu trả lời theo đúng định dạng Phần 1 và Phần 2 nhé:
//
//Phần 1 - Phân tích logic
//Nguyên nhân gây ra lỗi dữ liệu nằm ở cơ chế Auto-Commit mặc định của JDBC và việc vi phạm tính Atomicity (Nguyên tử) của Transaction.
//
//Nguyên lý hoạt động mặc định: Trong JDBC, khi một đối tượng Connection được tạo ra, chế độ Auto-Commit mặc định được đặt là true. Nghĩa là, mỗi một câu lệnh SQL (như executeUpdate()) sẽ được coi là một giao dịch (Transaction) độc lập. Ngay khi lệnh đó chạy xong, thay đổi sẽ lập tức được lưu vĩnh viễn (commit) vào cơ sở dữ liệu.
//
//Phân tích lỗi trong code:
//
//        Đầu tiên, câu lệnh ps1.executeUpdate() thực thi thành công. Hệ thống ngay lập tức commit lệnh này, làm số lượng thuốc trong kho (Medicine_Inventory) bị trừ đi vĩnh viễn.
//
//Ngay dòng tiếp theo, hệ thống gặp lỗi chia cho 0 (int x = 10 / 0;) và ném ra ngoại lệ (RuntimeException).
//
//Luồng chương trình lập tức nhảy vào khối catch, bỏ qua hoàn toàn thao tác thứ hai là lệnh ps2.executeUpdate() (ghi lịch sử bệnh án).
//
//Hậu quả: Do lệnh 1 đã được auto-commit, nó không thể tự động hoàn tác khi lệnh 2 thất bại. Điều này dẫn đến tình trạng sai lệch sổ sách như Khoa Dược báo cáo.