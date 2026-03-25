import utils.DataConnect;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Bai3 {

    public void xuatVienVaThanhToan(int maBenhNhan, double tienVienPhi) {
        Connection conn = null;
        PreparedStatement psSelect = null;
        PreparedStatement psTruTien = null;
        PreparedStatement psGiuong = null;
        PreparedStatement psBenhNhan = null;
        ResultSet rs = null;

        try {
            conn = DataConnect.getConnection();
            if (conn == null) return;

            conn.setAutoCommit(false);

            String sqlSelect = "SELECT balance, bed_id FROM Patients WHERE patient_id = ?";
            psSelect = conn.prepareStatement(sqlSelect);
            psSelect.setInt(1, maBenhNhan);
            rs = psSelect.executeQuery();

            if (!rs.next()) {
                throw new Exception("Bệnh nhân không tồn tại trên hệ thống.");
            }

            double soDuTamUng = rs.getDouble("balance");
            String maGiuong = rs.getString("bed_id");

            if (soDuTamUng < tienVienPhi) {
                throw new Exception("Số dư tạm ứng (" + soDuTamUng + ") không đủ để thanh toán viện phí (" + tienVienPhi + ").");
            }

            String sqlTruTien = "UPDATE Patients SET balance = balance - ? WHERE patient_id = ?";
            psTruTien = conn.prepareStatement(sqlTruTien);
            psTruTien.setDouble(1, tienVienPhi);
            psTruTien.setInt(2, maBenhNhan);
            int rowTruTien = psTruTien.executeUpdate();

            if (rowTruTien == 0) {
                throw new Exception("Lỗi: Không thể trừ tiền bệnh nhân (Row Affected = 0).");
            }

            String sqlGiuong = "UPDATE Beds SET status = 'Trống' WHERE bed_id = ?";
            psGiuong = conn.prepareStatement(sqlGiuong);
            psGiuong.setString(1, maGiuong);
            int rowGiuong = psGiuong.executeUpdate();

            if (rowGiuong == 0) {
                throw new Exception("Lỗi: Không thể giải phóng giường bệnh (Row Affected = 0).");
            }

            String sqlBenhNhan = "UPDATE Patients SET patient_status = 'Đã xuất viện' WHERE patient_id = ?";
            psBenhNhan = conn.prepareStatement(sqlBenhNhan);
            psBenhNhan.setInt(1, maBenhNhan);
            int rowBenhNhan = psBenhNhan.executeUpdate();

            if (rowBenhNhan == 0) {
                throw new Exception("Lỗi: Không thể cập nhật trạng thái bệnh nhân (Row Affected = 0).");
            }

            conn.commit();
            System.out.println("Thanh toán và xuất viện thành công cho bệnh nhân " + maBenhNhan);

        } catch (Exception e) {
            System.out.println("Giao dịch thất bại: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                    System.out.println("Đã Rollback: Mọi thay đổi bị hủy bỏ.");
                } catch (SQLException ex) {
                    System.out.println("Lỗi Rollback: " + ex.getMessage());
                }
            }
        } finally {
            try {
                if (rs != null) rs.close();
                if (psSelect != null) psSelect.close();
                if (psTruTien != null) psTruTien.close();
                if (psGiuong != null) psGiuong.close();
                if (psBenhNhan != null) psBenhNhan.close();
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException ex) {
                System.out.println("Lỗi đóng kết nối: " + ex.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        Bai3 bai3 = new Bai3();
        bai3.xuatVienVaThanhToan(1, 2000000);
    }
}