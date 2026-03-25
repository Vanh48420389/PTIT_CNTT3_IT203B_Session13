import utils.DataConnect;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

class DichVu {
    public int maDichVu;
    public String tenDichVu;

    public DichVu(int maDichVu, String tenDichVu) {
        this.maDichVu = maDichVu;
        this.tenDichVu = tenDichVu;
    }
}

class BenhNhanDTO {
    public int maBenhNhan;
    public String tenBenhNhan;
    public List<DichVu> dsDichVu;

    public BenhNhanDTO(int maBenhNhan, String tenBenhNhan) {
        this.maBenhNhan = maBenhNhan;
        this.tenBenhNhan = tenBenhNhan;
        this.dsDichVu = new ArrayList<>();
    }
}

public class Bai4 {

    public List<BenhNhanDTO> layDanhSachDashboard() {
        List<BenhNhanDTO> resultList = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DataConnect.getConnection();
            if (conn == null) return resultList;

            String sql = "SELECT b.maBenhNhan, b.tenBenhNhan, d.maDichVu, d.tenDichVu " +
                    "FROM BenhNhan b " +
                    "LEFT JOIN DichVuSuDung d ON b.maBenhNhan = d.maBenhNhan " +
                    "ORDER BY b.maBenhNhan DESC";

            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();

            Map<Integer, BenhNhanDTO> mapGopDuLieu = new LinkedHashMap<>();

            while (rs.next()) {
                int maBn = rs.getInt("maBenhNhan");
                String tenBn = rs.getString("tenBenhNhan");

                BenhNhanDTO currentBenhNhan = mapGopDuLieu.get(maBn);

                if (currentBenhNhan == null) {
                    currentBenhNhan = new BenhNhanDTO(maBn, tenBn);
                    mapGopDuLieu.put(maBn, currentBenhNhan);
                }

                if (rs.getObject("maDichVu") != null) {
                    int maDv = rs.getInt("maDichVu");
                    String tenDv = rs.getString("tenDichVu");
                    currentBenhNhan.dsDichVu.add(new DichVu(maDv, tenDv));
                }
            }

            resultList.addAll(mapGopDuLieu.values());

        } catch (SQLException e) {
            System.out.println("Lỗi truy vấn dữ liệu: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (conn != null) conn.close();
            } catch (SQLException ex) {
                System.out.println("Lỗi đóng kết nối: " + ex.getMessage());
            }
        }

        return resultList;
    }
}