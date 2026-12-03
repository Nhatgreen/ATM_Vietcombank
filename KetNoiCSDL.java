import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;

public class KetNoiCSDL {
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/ATM_VCB?useUnicode=true&characterEncoding=UTF-8";
    private static final String USER = "root";
    private static final String PASS = "30102005";

    public static Connection layKetNoi() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static TaiKhoan[] taiDanhSachTaiKhoan() throws Exception {
        ArrayList<TaiKhoan> danhSach = new ArrayList<>();
        String sql = "SELECT so_the, ten_chu_the, ma_pin, so_du, bi_khoa FROM tai_khoan ORDER BY so_the";
        try (Connection con = layKetNoi();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                TaiKhoan tk = new TaiKhoan(
                        rs.getString("so_the"),
                        rs.getString("ten_chu_the"),
                        rs.getString("ma_pin"),
                        rs.getDouble("so_du")
                );
                tk.setBiKhoa(rs.getInt("bi_khoa") == 1);
                danhSach.add(tk);
            }
        }
        return danhSach.toArray(new TaiKhoan[0]);
    }

    public static TaiKhoan taiTaiKhoanTheoSoThe(String soThe) throws Exception {
        String sql = "SELECT so_the, ten_chu_the, ma_pin, so_du, bi_khoa FROM tai_khoan WHERE so_the = ?";
        try (Connection con = layKetNoi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, soThe);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    TaiKhoan tk = new TaiKhoan(
                            rs.getString("so_the"),
                            rs.getString("ten_chu_the"),
                            rs.getString("ma_pin"),
                            rs.getDouble("so_du")
                    );
                    tk.setBiKhoa(rs.getInt("bi_khoa") == 1);
                    return tk;
                }
            }
        }
        return null;
    }

    public static void capNhatTrangThaiKhoa(String soThe, boolean biKhoa) throws Exception {
        String sql = "UPDATE tai_khoan SET bi_khoa = ? WHERE so_the = ?";
        try (Connection con = layKetNoi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, biKhoa ? 1 : 0);
            ps.setString(2, soThe);
            ps.executeUpdate();
        }
    }

    public static boolean doiPin(String soThe, String pinCu, String pinMoi) throws Exception {
        String sql = "UPDATE tai_khoan SET ma_pin = ? WHERE so_the = ? AND ma_pin = ?";
        try (Connection con = layKetNoi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pinMoi);
            ps.setString(2, soThe);
            ps.setString(3, pinCu);
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean thucHienRutTien(String soThe, double soTien, double phiVaVat) throws Exception {
        if (soTien <= 0 || phiVaVat < 0) {
            return false;
        }
        double tongTru = soTien + phiVaVat;
        try (Connection con = layKetNoi()) {
            con.setAutoCommit(false);
            try {
                String sqlTru = "UPDATE tai_khoan SET so_du = so_du - ? WHERE so_the = ? AND bi_khoa = 0 AND so_du >= ?";
                try (PreparedStatement psTru = con.prepareStatement(sqlTru)) {
                    psTru.setDouble(1, tongTru);
                    psTru.setString(2, soThe);
                    psTru.setDouble(3, tongTru);
                    if (psTru.executeUpdate() == 0) {
                        con.rollback();
                        return false;
                    }
                }

                double soDuSau = 0;
                String sqlSoDu = "SELECT so_du FROM tai_khoan WHERE so_the = ?";
                try (PreparedStatement psSd = con.prepareStatement(sqlSoDu)) {
                    psSd.setString(1, soThe);
                    try (ResultSet rs = psSd.executeQuery()) {
                        if (rs.next()) {
                            soDuSau = rs.getDouble("so_du");
                        }
                    }
                }

                String sqlGd = "INSERT INTO giao_dich (so_the, loai_gd, so_tien, phi_gd, so_du_sau, the_nhan) VALUES (?, ?, ?, ?, ?, NULL)";
                try (PreparedStatement psGd = con.prepareStatement(sqlGd)) {
                    psGd.setString(1, soThe);
                    psGd.setString(2, "RUT TIEN MAT");
                    psGd.setDouble(3, soTien);
                    psGd.setDouble(4, phiVaVat);
                    psGd.setDouble(5, soDuSau);
                    psGd.executeUpdate();
                }

                con.commit();
                return true;
            } catch (Exception ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    public static boolean thucHienChuyenKhoan(String soTheNguon, String soTheNhan, double soTien) throws Exception {
        if (soTheNguon == null || soTheNhan == null || soTheNguon.equals(soTheNhan) || soTien <= 0) {
            return false;
        }
        try (Connection con = layKetNoi()) {
            con.setAutoCommit(false);
            try {
                String sqlTru = "UPDATE tai_khoan SET so_du = so_du - ? WHERE so_the = ? AND bi_khoa = 0 AND so_du >= ?";
                try (PreparedStatement psTru = con.prepareStatement(sqlTru)) {
                    psTru.setDouble(1, soTien);
                    psTru.setString(2, soTheNguon);
                    psTru.setDouble(3, soTien);
                    if (psTru.executeUpdate() == 0) {
                        con.rollback();
                        return false;
                    }
                }

                String sqlCong = "UPDATE tai_khoan SET so_du = so_du + ? WHERE so_the = ?";
                try (PreparedStatement psCong = con.prepareStatement(sqlCong)) {
                    psCong.setDouble(1, soTien);
                    psCong.setString(2, soTheNhan);
                    if (psCong.executeUpdate() == 0) {
                        con.rollback();
                        return false;
                    }
                }

                double soDuSau = 0;
                String sqlSoDu = "SELECT so_du FROM tai_khoan WHERE so_the = ?";
                try (PreparedStatement psSd = con.prepareStatement(sqlSoDu)) {
                    psSd.setString(1, soTheNguon);
                    try (ResultSet rs = psSd.executeQuery()) {
                        if (rs.next()) {
                            soDuSau = rs.getDouble("so_du");
                        }
                    }
                }

                String sqlGd = "INSERT INTO giao_dich (so_the, loai_gd, so_tien, phi_gd, so_du_sau, the_nhan) VALUES (?, ?, ?, 0, ?, ?)";
                try (PreparedStatement psGd = con.prepareStatement(sqlGd)) {
                    psGd.setString(1, soTheNguon);
                    psGd.setString(2, "CHUYEN KHOAN");
                    psGd.setDouble(3, soTien);
                    psGd.setDouble(4, soDuSau);
                    psGd.setString(5, soTheNhan);
                    psGd.executeUpdate();
                }

                con.commit();
                return true;
            } catch (Exception ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    public static String layLichSuGanNhat(String soThe, int gioiHan) throws Exception {
        StringBuilder sb = new StringBuilder();
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        String sql = "SELECT loai_gd, so_tien, phi_gd, so_du_sau, the_nhan, thoi_gian FROM giao_dich WHERE so_the = ? ORDER BY ma_gd DESC LIMIT ?";
        try (Connection con = layKetNoi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, soThe);
            ps.setInt(2, gioiHan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("thoi_gian");
                    String tg = ts != null ? fmt.format(ts) : "";
                    String loai = rs.getString("loai_gd");
                    double tien = rs.getDouble("so_tien");
                    String nhan = rs.getString("the_nhan");
                    sb.append("- ").append(tg).append(" | ").append(loai)
                      .append(": ").append(String.format(Locale.US, "%,.0f VND", tien));
                    if (nhan != null && !nhan.isEmpty()) {
                        sb.append(" -> ").append(nhan);
                    }
                    sb.append("\n");
                }
            }
        }
        return sb.toString();
    }
}
