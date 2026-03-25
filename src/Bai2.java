import utils.DataConnect;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Bai2 {

    public void thanhToanVienPhi(int patientId, int invoiceId, double amount) {
        Connection conn = null;
        PreparedStatement ps1 = null;
        PreparedStatement ps2 = null;

        try {
            conn = DataConnect.getConnection();

            if (conn == null) {
                System.out.println("Khong the ket noi Database!");
                return;
            }

            conn.setAutoCommit(false);

            String sqlDeductWallet = "UPDATE Patient_Wallet SET balance = balance - ? WHERE patient_id = ?";
            ps1 = conn.prepareStatement(sqlDeductWallet);
            ps1.setDouble(1, amount);
            ps1.setInt(2, patientId);
            ps1.executeUpdate();

            String sqlUpdateInvoice = "UPDATE Invoices SET status = 'PAID' WHERE invoice_id = ?";
            ps2 = conn.prepareStatement(sqlUpdateInvoice);
            ps2.setInt(1, invoiceId);
            ps2.executeUpdate();

            conn.commit();
            System.out.println("Thanh toan hoan tat!");

        } catch (SQLException e) {
            System.out.println("Loi he thong: Khong the hoan tat thanh toan. Chi tiet: " + e.getMessage());

            if (conn != null) {
                try {
                    conn.rollback();
                    System.out.println("Da Rollback: Giao dich bi huy, tien duoc hoan lai vi.");
                } catch (SQLException ex) {
                    System.out.println("Loi nghiem trong khi rollback: " + ex.getMessage());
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
                System.out.println("Loi khi dong ket noi: " + ex.getMessage());
            }
        }
    }
}

//Vi phạm nguyên tắc Transaction: Trong một Giao dịch (Transaction), tính nhất quán (Consistency) và tính độc lập (Isolation) bắt buộc cơ sở dữ liệu phải luôn ở trạng thái an toàn. Khi sử dụng setAutoCommit(false), các thay đổi ở bước 1 (trừ tiền) sẽ tạo ra các "khóa" (lock) trên các dòng dữ liệu của bảng Patient_Wallet trong cơ sở dữ liệu.
//
//Hậu quả của việc chỉ dùng System.out.println: Việc chỉ in ra dòng lỗi trong khối catch mà không can thiệp gì thêm sẽ khiến Giao dịch bị treo ở trạng thái "đang chờ". Cơ sở dữ liệu không biết là nên lưu (commit) hay hủy bỏ (rollback). Kết quả là các "khóa" dữ liệu không được giải phóng, gây lãng phí tài nguyên bộ nhớ của Database, và làm các tiến trình khác khi muốn truy cập vào cùng dòng dữ liệu đó sẽ bị chặn lại (deadlock/blocking).
//
//Hành động bị bỏ quên: Lập trình viên đã quên mất lệnh conn.rollback(). Lệnh này cực kỳ thiết yếu khi xảy ra SQLException, giúp báo cáo với Database rằng: "Có lỗi rồi, hãy hủy bỏ toàn bộ các thay đổi tạm thời đi và trả lại trạng thái dữ liệu nguyên vẹn như trước khi bắt đầu Giao dịch".