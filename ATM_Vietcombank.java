import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import javax.swing.*;

public class ATM_Vietcombank extends JFrame implements ActionListener, Runnable {

    private final Color MAU_XANH_VCB = new Color(0, 122, 51);
    private final Color MAU_XANH_DAM = new Color(0, 88, 36);
    private final Color MAU_XANH_NUT = new Color(46, 145, 78);
    private final Color MAU_NEN_MAN_HINH = new Color(236, 247, 239);
    private final Color MAU_O_NHAP_TIEN = new Color(178, 223, 219);
    private final Color MAU_VANG_CLEAR = new Color(251, 192, 45);
    private final Color MAU_DO_CANCEL = new Color(211, 47, 47);
    private final Color MAU_XANH_ENTER = new Color(46, 125, 50);

    private TaiKhoan[] danhSachTaiKhoan;
    private TaiKhoan taiKhoanHienTai;
    private int soLanSaiPin = 0;
    private boolean tiengViet = true;
    private String manHinhHienTai = "CHAO";

    private volatile boolean dangChayDongHo = true;
    private volatile boolean dangXuLy = false;
    private Thread luongDongHo;

    private String loaiGiaoDichCuoi = "VẤN TIN SỐ DƯ";
    private double soTienGiaoDichCuoi = 0;
    private double phiGiaoDichCuoi = 0;
    private double vatGiaoDichCuoi = 0;
    private String thongTinThemCuoi = "";

    private CardLayout cardLayout;
    private JPanel panelManHinh;

    private JLabel lblLogoHeader, lblTenNganHang, lblTrangThaiThe, lblDongHo;

    private JButton[] btnBenTrai = new JButton[4];
    private JButton[] btnBenPhai = new JButton[4];

    private JLabel lblTieuDeChao, lblSubChao, lblNoiDungChao;
    private JButton btnChaoQr, btnChaoDuaThe;

    private JLabel lblTieuDeNgonNgu;
    private JButton btnTiengViet, btnTiengAnh, btnHuyNgonNgu;

    private JLabel lblHuongDanPin, lblCanhBaoCheTay, lblNhapPin;
    private JPasswordField txtPin;
    private JButton btnXacNhanPin, btnHuyPin;

    private JLabel lblTieuDeMenu, lblLuuYMenu;
    private JButton[] btnMenuTrai = new JButton[4];
    private JButton[] btnMenuPhai = new JButton[4];

    private JLabel lblTieuDeRutTien, lblLuuYRutTien;
    private JButton[] btnRutTrai = new JButton[4];
    private JButton[] btnRutPhai = new JButton[4];

    private JLabel lblBoiSoSoKhac, lblMoiNhapSoKhac, lblLuuYSoKhac;
    private JTextField txtSoTienKhac;
    private JButton btnDongYSoKhac, btnQuayLaiSoKhac;

    private JLabel lblTieuDeChuyenKhoan, lblStkNhan, lblTienChuyen, lblGoiYChuyenKhoan;
    private JTextField txtStkNhan, txtTienChuyen;
    private JButton btnChonTaiKhoanMau, btnXacNhanChuyen, btnHuyChuyen;

    private JLabel lblTieuDeDoiPin, lblNoteDoiPin, lblPinCu, lblPinMoi, lblXacNhanPinMoi;
    private JPasswordField txtPinCu, txtPinMoi, txtXacNhanPinMoi;
    private JButton btnXacNhanDoiPin, btnHuyDoiPin;

    private JLabel lblTieuDeSoDu, lblGiaTriSoDu, lblPhiGiaoDich, lblThongDiepMoiTruong;
    private JButton btnGiaoDichKhacSoDu, btnKhongInHoaDon, btnInHoaDon;

    private JLabel lblTieuDeBienLai;
    private JTextArea txtBienLai;
    private JButton btnTiepTucBienLai, btnKetThucBienLai;

    private JLabel lblThongBaoXuLy, lblPhuXuLy;

    private JButton[] btnPhimSo = new JButton[12];
    private JButton btnClear, btnCancel, btnEnter;
    private JComboBox<String> cboTheMau;
    private JButton btnTheVaoRa;
    private JLabel lblKheThe, lblKheTien;

    private JTextField oDangNhap = null;

    public ATM_Vietcombank() {
        super("ATM Vietcombank - Mô phỏng giao diện Java (Đa tuyến)");
        khoiTaoDuLieuMau();
        GUI();
        khoiDongLuongDongHo();
    }

    private void khoiTaoDuLieuMau() {
        try {
            danhSachTaiKhoan = KetNoiCSDL.taiDanhSachTaiKhoan();
        } catch (Exception ex) {
            danhSachTaiKhoan = new TaiKhoan[0];
            JOptionPane.showMessageDialog(this,
                    "Không kết nối được MySQL (ATM_VCB)!\nVui lòng bật MySQL và chạy script ATM_VCB.sql.\nChi tiết: " + ex.getMessage(),
                    "Vietcombank ATM - JDBC", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void GUI() {
        setLayout(new BorderLayout(8, 8));
        getContentPane().setBackground(new Color(45, 52, 54));

        add(taoPanelHeader(), BorderLayout.NORTH);

        add(taoKhuVucManHinh(), BorderLayout.CENTER);

        add(taoBanPhimVaKheMay(), BorderLayout.SOUTH);

        capNhatNgonNgu();
        hienThiManHinh("CHAO");

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                dangChayDongHo = false;
            }
        });

        setSize(880, 690);
        setMinimumSize(new Dimension(820, 640));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void khoiDongLuongDongHo() {
        luongDongHo = new Thread(this);
        luongDongHo.setDaemon(true);
        luongDongHo.start();
    }

    @Override
    public void run() {
        SimpleDateFormat dinhDang = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        while (dangChayDongHo) {
            final String gioHienTai = dinhDang.format(new Date());
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    lblDongHo.setText(gioHienTai);
                }
            });
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    private JPanel taoPanelHeader() {
        JPanel pnHeader = new JPanel(new BorderLayout(10, 5));
        pnHeader.setBackground(MAU_XANH_VCB);
        pnHeader.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        lblLogoHeader = new JLabel("Vietcombank");
        lblLogoHeader.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblLogoHeader.setForeground(Color.WHITE);

        lblTenNganHang = new JLabel("NGÂN HÀNG TMCP NGOẠI THƯƠNG VIỆT NAM - ATM", SwingConstants.CENTER);
        lblTenNganHang.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTenNganHang.setForeground(new Color(220, 255, 225));

        JPanel pnPhaiHeader = new JPanel(new GridLayout(2, 1, 0, 2));
        pnPhaiHeader.setOpaque(false);

        lblTrangThaiThe = new JLabel("Chưa đưa thẻ", SwingConstants.RIGHT);
        lblTrangThaiThe.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblTrangThaiThe.setForeground(Color.YELLOW);

        lblDongHo = new JLabel("--/--/---- --:--:--", SwingConstants.RIGHT);
        lblDongHo.setFont(new Font("Monospaced", Font.BOLD, 12));
        lblDongHo.setForeground(Color.WHITE);

        pnPhaiHeader.add(lblTrangThaiThe);
        pnPhaiHeader.add(lblDongHo);

        pnHeader.add(lblLogoHeader, BorderLayout.WEST);
        pnHeader.add(lblTenNganHang, BorderLayout.CENTER);
        pnHeader.add(pnPhaiHeader, BorderLayout.EAST);
        return pnHeader;
    }

    private JPanel taoKhuVucManHinh() {
        JPanel pnKhuVuc = new JPanel(new BorderLayout(8, 0));
        pnKhuVuc.setBackground(new Color(45, 52, 54));
        pnKhuVuc.setBorder(BorderFactory.createEmptyBorder(4, 12, 0, 12));

        JPanel pnTrai = new JPanel(new GridLayout(4, 1, 0, 12));
        pnTrai.setBackground(new Color(45, 52, 54));
        pnTrai.setBorder(BorderFactory.createEmptyBorder(86, 0, 16, 0));
        for (int i = 0; i < 4; i++) {
            btnBenTrai[i] = taoNutBen(">");
            pnTrai.add(btnBenTrai[i]);
        }

        JPanel pnPhai = new JPanel(new GridLayout(4, 1, 0, 12));
        pnPhai.setBackground(new Color(45, 52, 54));
        pnPhai.setBorder(BorderFactory.createEmptyBorder(86, 0, 16, 0));
        for (int i = 0; i < 4; i++) {
            btnBenPhai[i] = taoNutBen("<");
            pnPhai.add(btnBenPhai[i]);
        }

        cardLayout = new CardLayout();
        panelManHinh = new JPanel(cardLayout);
        panelManHinh.setBorder(BorderFactory.createLineBorder(new Color(20, 20, 20), 6));

        panelManHinh.add(taoManHinhChao(), "CHAO");
        panelManHinh.add(taoManHinhNgonNgu(), "NGON_NGU");
        panelManHinh.add(taoManHinhPin(), "PIN");
        panelManHinh.add(taoManHinhMenu(), "MENU");
        panelManHinh.add(taoManHinhRutTien(), "RUT_TIEN");
        panelManHinh.add(taoManHinhSoKhac(), "SO_KHAC");
        panelManHinh.add(taoManHinhChuyenKhoan(), "CHUYEN_KHOAN");
        panelManHinh.add(taoManHinhDoiPin(), "DOI_PIN");
        panelManHinh.add(taoManHinhSoDuHoaDon(), "SO_DU_HOA_DON");
        panelManHinh.add(taoManHinhBienLai(), "BIEN_LAI");
        panelManHinh.add(taoManHinhXuLy(), "XU_LY");

        pnKhuVuc.add(pnTrai, BorderLayout.WEST);
        pnKhuVuc.add(panelManHinh, BorderLayout.CENTER);
        pnKhuVuc.add(pnPhai, BorderLayout.EAST);
        return pnKhuVuc;
    }

    private JButton taoNutBen(String kyHieu) {
        JButton btn = new JButton(kyHieu);
        btn.setPreferredSize(new Dimension(54, 42));
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        btn.setBackground(new Color(200, 204, 208));
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.addActionListener(this);
        return btn;
    }

    private JButton taoNutManHinh(String noiDung) {
        JButton btn = new JButton(noiDung);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setBackground(MAU_XANH_NUT);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(MAU_XANH_DAM, 2));
        btn.addActionListener(this);
        return btn;
    }

    private JPanel taoCardNen() {
        JPanel pn = new JPanel(new BorderLayout(8, 8));
        pn.setBackground(MAU_NEN_MAN_HINH);
        pn.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        return pn;
    }

    private JPanel taoManHinhChao() {
        JPanel pn = taoCardNen();

        JPanel pnTop = new JPanel(new GridLayout(2, 1, 0, 2));
        pnTop.setOpaque(false);
        pnTop.setPreferredSize(new Dimension(0, 62));

        lblTieuDeChao = new JLabel("THÔNG BÁO QUAN TRỌNG", SwingConstants.CENTER);
        lblTieuDeChao.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTieuDeChao.setForeground(MAU_XANH_DAM);

        lblSubChao = new JLabel("Vietcombank kính chào Quý khách", SwingConstants.CENTER);
        lblSubChao.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblSubChao.setForeground(MAU_XANH_VCB);

        pnTop.add(lblTieuDeChao);
        pnTop.add(lblSubChao);
        pn.add(pnTop, BorderLayout.NORTH);

        lblNoiDungChao = new JLabel("", SwingConstants.CENTER);
        lblNoiDungChao.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblNoiDungChao.setForeground(new Color(33, 33, 33));
        capNhatManHinhChao();
        pn.add(lblNoiDungChao, BorderLayout.CENTER);

        JPanel pnLuoi = new JPanel(new GridLayout(2, 2, 110, 12));
        pnLuoi.setOpaque(false);
        pnLuoi.setPreferredSize(new Dimension(0, 118));

        btnChaoQr = taoNutManHinh("Rút tiền bằng mã QR");
        btnChaoDuaThe = taoNutManHinh("Đưa thẻ mẫu vào >>");

        pnLuoi.add(new JLabel(""));
        pnLuoi.add(btnChaoQr);
        pnLuoi.add(new JLabel(""));
        pnLuoi.add(btnChaoDuaThe);

        pn.add(pnLuoi, BorderLayout.SOUTH);
        return pn;
    }

    private JPanel taoManHinhNgonNgu() {
        JPanel pn = taoCardNen();

        JPanel pnTop = new JPanel(new GridLayout(2, 1));
        pnTop.setOpaque(false);
        pnTop.setPreferredSize(new Dimension(0, 62));

        lblTieuDeNgonNgu = new JLabel("Xin vui lòng lựa chọn ngôn ngữ / Select your language", SwingConstants.CENTER);
        lblTieuDeNgonNgu.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTieuDeNgonNgu.setForeground(MAU_XANH_DAM);
        pnTop.add(lblTieuDeNgonNgu);
        pnTop.add(new JLabel("Please select language", SwingConstants.CENTER));
        pn.add(pnTop, BorderLayout.NORTH);

        JPanel pnLuoi = new JPanel(new GridLayout(4, 2, 120, 12));
        pnLuoi.setOpaque(false);

        btnTiengViet = taoNutManHinh("Tiếng Việt");
        btnTiengAnh = taoNutManHinh("English");
        btnHuyNgonNgu = taoNutManHinh("Hủy bỏ / Cancel");

        pnLuoi.add(new JLabel(""));
        pnLuoi.add(btnTiengViet);
        pnLuoi.add(new JLabel(""));
        pnLuoi.add(btnTiengAnh);
        pnLuoi.add(new JLabel(""));
        pnLuoi.add(new JLabel(""));
        pnLuoi.add(new JLabel(""));
        pnLuoi.add(btnHuyNgonNgu);

        pn.add(pnLuoi, BorderLayout.CENTER);
        return pn;
    }

    private JPanel taoManHinhPin() {
        JPanel pn = taoCardNen();

        JPanel pnTop = new JPanel(new GridLayout(2, 1, 0, 4));
        pnTop.setOpaque(false);
        pnTop.setPreferredSize(new Dimension(0, 62));

        lblHuongDanPin = new JLabel("(Ấn Enter để đồng ý, Clear để nhập lại)", SwingConstants.CENTER);
        lblHuongDanPin.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblHuongDanPin.setForeground(MAU_XANH_DAM);

        lblCanhBaoCheTay = new JLabel("Khách hàng phải che tay khi nhập số PIN", SwingConstants.CENTER);
        lblCanhBaoCheTay.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblCanhBaoCheTay.setForeground(Color.RED);

        pnTop.add(lblHuongDanPin);
        pnTop.add(lblCanhBaoCheTay);
        pn.add(pnTop, BorderLayout.NORTH);

        JPanel pnGiua = new JPanel(new GridBagLayout());
        pnGiua.setOpaque(false);
        JPanel pnHopPin = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        pnHopPin.setOpaque(false);

        lblNhapPin = new JLabel("Nhập mã PIN (6 số):");
        lblNhapPin.setFont(new Font("SansSerif", Font.BOLD, 15));

        txtPin = new JPasswordField(10);
        txtPin.setEchoChar('*');
        txtPin.setFont(new Font("SansSerif", Font.BOLD, 20));
        txtPin.setHorizontalAlignment(JTextField.CENTER);
        txtPin.setBackground(MAU_O_NHAP_TIEN);
        txtPin.addActionListener(this);
        ganSuKienChonO(txtPin);

        pnHopPin.add(lblNhapPin);
        pnHopPin.add(txtPin);
        pnGiua.add(pnHopPin);
        pn.add(pnGiua, BorderLayout.CENTER);

        JPanel pnDuoi = new JPanel(new GridLayout(1, 2, 120, 12));
        pnDuoi.setOpaque(false);
        pnDuoi.setPreferredSize(new Dimension(0, 52));
        btnHuyPin = taoNutManHinh("Hủy bỏ");
        btnXacNhanPin = taoNutManHinh("Đồng ý (Enter)");
        pnDuoi.add(btnHuyPin);
        pnDuoi.add(btnXacNhanPin);
        pn.add(pnDuoi, BorderLayout.SOUTH);

        return pn;
    }

    private JPanel taoManHinhMenu() {
        JPanel pn = taoCardNen();

        JPanel pnTop = new JPanel(new GridLayout(2, 1));
        pnTop.setOpaque(false);
        pnTop.setPreferredSize(new Dimension(0, 62));

        lblTieuDeMenu = new JLabel("Xin vui lòng lựa chọn giao dịch", SwingConstants.CENTER);
        lblTieuDeMenu.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblTieuDeMenu.setForeground(MAU_XANH_DAM);

        lblLuuYMenu = new JLabel("(Ngân hàng sẽ thu phí chủ thẻ VCB giao dịch tại ATM của ngân hàng)", SwingConstants.CENTER);
        lblLuuYMenu.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblLuuYMenu.setForeground(Color.RED);

        pnTop.add(lblTieuDeMenu);
        pnTop.add(lblLuuYMenu);
        pn.add(pnTop, BorderLayout.NORTH);

        JPanel pnLuoi = new JPanel(new GridLayout(4, 2, 95, 12));
        pnLuoi.setOpaque(false);

        String[] nhanTrai = {"Rút tiền", "Xem số dư", "Đổi PIN", "T.T. Bảo hiểm & DVTC"};
        String[] nhanPhai = {"Đăng ký dịch vụ", "Chuyển khoản", "Thanh toán", "Thoát / Trả thẻ"};

        for (int i = 0; i < 4; i++) {
            btnMenuTrai[i] = taoNutManHinh(nhanTrai[i]);
            btnMenuPhai[i] = taoNutManHinh(nhanPhai[i]);
            pnLuoi.add(btnMenuTrai[i]);
            pnLuoi.add(btnMenuPhai[i]);
        }

        pn.add(pnLuoi, BorderLayout.CENTER);
        return pn;
    }

    private JPanel taoManHinhRutTien() {
        JPanel pn = taoCardNen();

        JPanel pnTop = new JPanel(new GridLayout(2, 1));
        pnTop.setOpaque(false);
        pnTop.setPreferredSize(new Dimension(0, 62));

        lblTieuDeRutTien = new JLabel("Xin vui lòng lựa chọn số tiền", SwingConstants.CENTER);
        lblTieuDeRutTien.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblTieuDeRutTien.setForeground(MAU_XANH_DAM);

        lblLuuYRutTien = new JLabel("(Phí rút tiền 1,000 VND + VAT 100 VND đối với thẻ ghi nợ VCB)", SwingConstants.CENTER);
        lblLuuYRutTien.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblLuuYRutTien.setForeground(Color.RED);

        pnTop.add(lblTieuDeRutTien);
        pnTop.add(lblLuuYRutTien);
        pn.add(pnTop, BorderLayout.NORTH);

        JPanel pnLuoi = new JPanel(new GridLayout(4, 2, 110, 12));
        pnLuoi.setOpaque(false);

        String[] mucTrai = {"500 000", "2 000 000", "5 000 000", "Hủy bỏ"};
        String[] mucPhai = {"1 000 000", "3 000 000", "10 000 000", "Số khác"};

        for (int i = 0; i < 4; i++) {
            btnRutTrai[i] = taoNutManHinh(mucTrai[i]);
            btnRutPhai[i] = taoNutManHinh(mucPhai[i]);
            pnLuoi.add(btnRutTrai[i]);
            pnLuoi.add(btnRutPhai[i]);
        }

        pn.add(pnLuoi, BorderLayout.CENTER);
        return pn;
    }

    private JPanel taoManHinhSoKhac() {
        JPanel pn = taoCardNen();

        JPanel pnTop = new JPanel(new GridLayout(2, 1));
        pnTop.setOpaque(false);
        pnTop.setPreferredSize(new Dimension(0, 62));

        lblBoiSoSoKhac = new JLabel("ATM chỉ trả được số tiền là bội số của 20000", SwingConstants.CENTER);
        lblBoiSoSoKhac.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblBoiSoSoKhac.setForeground(MAU_XANH_DAM);

        lblMoiNhapSoKhac = new JLabel("Xin hãy nhập số tiền", SwingConstants.CENTER);
        lblMoiNhapSoKhac.setFont(new Font("SansSerif", Font.BOLD, 15));

        pnTop.add(lblBoiSoSoKhac);
        pnTop.add(lblMoiNhapSoKhac);
        pn.add(pnTop, BorderLayout.NORTH);

        JPanel pnGiua = new JPanel(new GridLayout(2, 1, 8, 8));
        pnGiua.setOpaque(false);

        JPanel pnO = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 25));
        pnO.setOpaque(false);
        txtSoTienKhac = new JTextField(14);
        txtSoTienKhac.setFont(new Font("SansSerif", Font.BOLD, 20));
        txtSoTienKhac.setHorizontalAlignment(JTextField.RIGHT);
        txtSoTienKhac.setBackground(MAU_O_NHAP_TIEN);
        txtSoTienKhac.addActionListener(this);
        ganSuKienChonO(txtSoTienKhac);

        JLabel lblVnd = new JLabel("VND");
        lblVnd.setFont(new Font("SansSerif", Font.BOLD, 18));
        pnO.add(txtSoTienKhac);
        pnO.add(lblVnd);

        lblLuuYSoKhac = new JLabel("(Số tiền nhập vào phải là VND - Ấn Cancel để thoát)", SwingConstants.CENTER);
        lblLuuYSoKhac.setFont(new Font("SansSerif", Font.PLAIN, 13));

        pnGiua.add(pnO);
        pnGiua.add(lblLuuYSoKhac);
        pn.add(pnGiua, BorderLayout.CENTER);

        JPanel pnDuoi = new JPanel(new GridLayout(1, 2, 120, 12));
        pnDuoi.setOpaque(false);
        pnDuoi.setPreferredSize(new Dimension(0, 52));
        btnQuayLaiSoKhac = taoNutManHinh("Quay lại");
        btnDongYSoKhac = taoNutManHinh("Đồng ý (Enter)");
        pnDuoi.add(btnQuayLaiSoKhac);
        pnDuoi.add(btnDongYSoKhac);
        pn.add(pnDuoi, BorderLayout.SOUTH);

        return pn;
    }

    private JPanel taoManHinhChuyenKhoan() {
        JPanel pn = taoCardNen();

        JPanel pnTop = new JPanel(new GridLayout(2, 1));
        pnTop.setOpaque(false);
        pnTop.setPreferredSize(new Dimension(0, 62));

        lblTieuDeChuyenKhoan = new JLabel("CHUYỂN KHOẢN NỘI BỘ VIETCOMBANK", SwingConstants.CENTER);
        lblTieuDeChuyenKhoan.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTieuDeChuyenKhoan.setForeground(MAU_XANH_DAM);

        lblGoiYChuyenKhoan = new JLabel("Nhập số thẻ nhận và số tiền (Gợi ý TK mẫu: 9704360088889999)", SwingConstants.CENTER);
        lblGoiYChuyenKhoan.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblGoiYChuyenKhoan.setForeground(new Color(0, 90, 160));

        pnTop.add(lblTieuDeChuyenKhoan);
        pnTop.add(lblGoiYChuyenKhoan);
        pn.add(pnTop, BorderLayout.NORTH);

        JPanel pnForm = new JPanel(new GridLayout(3, 2, 10, 12));
        pnForm.setOpaque(false);
        pnForm.setBorder(BorderFactory.createEmptyBorder(14, 25, 14, 25));

        lblStkNhan = new JLabel("Số thẻ / Tài khoản nhận:");
        lblStkNhan.setFont(new Font("SansSerif", Font.BOLD, 14));
        txtStkNhan = new JTextField();
        txtStkNhan.setFont(new Font("SansSerif", Font.PLAIN, 15));
        txtStkNhan.setBackground(MAU_O_NHAP_TIEN);
        ganSuKienChonO(txtStkNhan);

        lblTienChuyen = new JLabel("Số tiền chuyển (VND):");
        lblTienChuyen.setFont(new Font("SansSerif", Font.BOLD, 14));
        txtTienChuyen = new JTextField();
        txtTienChuyen.setFont(new Font("SansSerif", Font.PLAIN, 15));
        txtTienChuyen.setBackground(MAU_O_NHAP_TIEN);
        txtTienChuyen.addActionListener(this);
        ganSuKienChonO(txtTienChuyen);

        btnChonTaiKhoanMau = new JButton("Điền TK mẫu (TRAN THI B)");
        btnChonTaiKhoanMau.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnChonTaiKhoanMau.addActionListener(this);

        pnForm.add(lblStkNhan);
        pnForm.add(txtStkNhan);
        pnForm.add(lblTienChuyen);
        pnForm.add(txtTienChuyen);
        pnForm.add(new JLabel(""));
        pnForm.add(btnChonTaiKhoanMau);
        pn.add(pnForm, BorderLayout.CENTER);

        JPanel pnDuoi = new JPanel(new GridLayout(1, 2, 120, 12));
        pnDuoi.setOpaque(false);
        pnDuoi.setPreferredSize(new Dimension(0, 52));
        btnHuyChuyen = taoNutManHinh("Hủy bỏ");
        btnXacNhanChuyen = taoNutManHinh("Xác nhận chuyển");
        pnDuoi.add(btnHuyChuyen);
        pnDuoi.add(btnXacNhanChuyen);
        pn.add(pnDuoi, BorderLayout.SOUTH);

        return pn;
    }

    private JPanel taoManHinhDoiPin() {
        JPanel pn = taoCardNen();

        JPanel pnTop = new JPanel(new GridLayout(2, 1));
        pnTop.setOpaque(false);
        pnTop.setPreferredSize(new Dimension(0, 62));

        lblTieuDeDoiPin = new JLabel("ĐỔI MÃ PIN THẺ ATM", SwingConstants.CENTER);
        lblTieuDeDoiPin.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTieuDeDoiPin.setForeground(MAU_XANH_DAM);

        lblNoteDoiPin = new JLabel("Mã PIN mới phải gồm 6 chữ số", SwingConstants.CENTER);
        lblNoteDoiPin.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblNoteDoiPin.setForeground(Color.RED);

        pnTop.add(lblTieuDeDoiPin);
        pnTop.add(lblNoteDoiPin);
        pn.add(pnTop, BorderLayout.NORTH);

        JPanel pnForm = new JPanel(new GridLayout(3, 2, 10, 12));
        pnForm.setOpaque(false);
        pnForm.setBorder(BorderFactory.createEmptyBorder(14, 30, 14, 30));

        lblPinCu = new JLabel("Nhập mã PIN cũ:");
        lblPinCu.setFont(new Font("SansSerif", Font.BOLD, 14));
        txtPinCu = new JPasswordField();
        txtPinCu.setBackground(MAU_O_NHAP_TIEN);
        txtPinCu.setFont(new Font("SansSerif", Font.BOLD, 16));
        ganSuKienChonO(txtPinCu);

        lblPinMoi = new JLabel("Nhập mã PIN mới:");
        lblPinMoi.setFont(new Font("SansSerif", Font.BOLD, 14));
        txtPinMoi = new JPasswordField();
        txtPinMoi.setBackground(MAU_O_NHAP_TIEN);
        txtPinMoi.setFont(new Font("SansSerif", Font.BOLD, 16));
        ganSuKienChonO(txtPinMoi);

        lblXacNhanPinMoi = new JLabel("Nhập lại PIN mới:");
        lblXacNhanPinMoi.setFont(new Font("SansSerif", Font.BOLD, 14));
        txtXacNhanPinMoi = new JPasswordField();
        txtXacNhanPinMoi.setBackground(MAU_O_NHAP_TIEN);
        txtXacNhanPinMoi.setFont(new Font("SansSerif", Font.BOLD, 16));
        txtXacNhanPinMoi.addActionListener(this);
        ganSuKienChonO(txtXacNhanPinMoi);

        pnForm.add(lblPinCu);
        pnForm.add(txtPinCu);
        pnForm.add(lblPinMoi);
        pnForm.add(txtPinMoi);
        pnForm.add(lblXacNhanPinMoi);
        pnForm.add(txtXacNhanPinMoi);
        pn.add(pnForm, BorderLayout.CENTER);

        JPanel pnDuoi = new JPanel(new GridLayout(1, 2, 120, 12));
        pnDuoi.setOpaque(false);
        pnDuoi.setPreferredSize(new Dimension(0, 52));
        btnHuyDoiPin = taoNutManHinh("Hủy bỏ");
        btnXacNhanDoiPin = taoNutManHinh("Xác nhận đổi PIN");
        pnDuoi.add(btnHuyDoiPin);
        pnDuoi.add(btnXacNhanDoiPin);
        pn.add(pnDuoi, BorderLayout.SOUTH);

        return pn;
    }

    private JPanel taoManHinhSoDuHoaDon() {
        JPanel pn = taoCardNen();

        JPanel pnTop = new JPanel(new GridLayout(2, 1));
        pnTop.setOpaque(false);
        pnTop.setPreferredSize(new Dimension(0, 62));

        lblTieuDeSoDu = new JLabel("Số dư tài khoản của bạn", SwingConstants.CENTER);
        lblTieuDeSoDu.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTieuDeSoDu.setForeground(new Color(40, 40, 40));

        lblGiaTriSoDu = new JLabel("0.00 VND", SwingConstants.CENTER);
        lblGiaTriSoDu.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblGiaTriSoDu.setForeground(new Color(20, 90, 200));

        pnTop.add(lblTieuDeSoDu);
        pnTop.add(lblGiaTriSoDu);
        pn.add(pnTop, BorderLayout.NORTH);

        JPanel pnGiua = new JPanel(new GridLayout(2, 1, 6, 6));
        pnGiua.setOpaque(false);

        lblPhiGiaoDich = new JLabel("Fee : 0.00 VND  |  VAT: 0.00 VND", SwingConstants.CENTER);
        lblPhiGiaoDich.setFont(new Font("SansSerif", Font.BOLD, 15));

        lblThongDiepMoiTruong = new JLabel(
                "<html><div style='text-align:center; width:400px;'>"
                + "BẢO VỆ MÔI TRƯỜNG, Quý khách vui lòng chỉ in hóa đơn trong trường hợp thật sự cần thiết."
                + "</div></html>",
                SwingConstants.CENTER
        );
        lblThongDiepMoiTruong.setFont(new Font("SansSerif", Font.PLAIN, 13));

        pnGiua.add(lblPhiGiaoDich);
        pnGiua.add(lblThongDiepMoiTruong);
        pn.add(pnGiua, BorderLayout.CENTER);

        JPanel pnDuoi = new JPanel(new GridLayout(2, 2, 120, 12));
        pnDuoi.setOpaque(false);
        pnDuoi.setPreferredSize(new Dimension(0, 118));

        btnKhongInHoaDon = taoNutManHinh("Không in hóa đơn");
        btnGiaoDichKhacSoDu = taoNutManHinh("Giao dịch khác");
        btnInHoaDon = taoNutManHinh("In hóa đơn");

        pnDuoi.add(new JLabel(""));
        pnDuoi.add(btnKhongInHoaDon);
        pnDuoi.add(btnGiaoDichKhacSoDu);
        pnDuoi.add(btnInHoaDon);

        pn.add(pnDuoi, BorderLayout.SOUTH);
        return pn;
    }

    private JPanel taoManHinhBienLai() {
        JPanel pn = taoCardNen();

        lblTieuDeBienLai = new JLabel("HÓA ĐƠN GIAO DỊCH ATM VIETCOMBANK", SwingConstants.CENTER);
        lblTieuDeBienLai.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTieuDeBienLai.setForeground(MAU_XANH_DAM);
        pn.add(lblTieuDeBienLai, BorderLayout.NORTH);

        txtBienLai = new JTextArea();
        txtBienLai.setEditable(false);
        txtBienLai.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtBienLai.setBackground(Color.WHITE);
        txtBienLai.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        pn.add(new JScrollPane(txtBienLai), BorderLayout.CENTER);

        JPanel pnDuoi = new JPanel(new GridLayout(1, 2, 120, 12));
        pnDuoi.setOpaque(false);
        pnDuoi.setPreferredSize(new Dimension(0, 52));
        btnTiepTucBienLai = taoNutManHinh("Giao dịch khác");
        btnKetThucBienLai = taoNutManHinh("Nhận thẻ & Kết thúc");
        pnDuoi.add(btnTiepTucBienLai);
        pnDuoi.add(btnKetThucBienLai);
        pn.add(pnDuoi, BorderLayout.SOUTH);

        return pn;
    }

    private JPanel taoManHinhXuLy() {
        JPanel pn = taoCardNen();

        JPanel pnGiua = new JPanel(new GridBagLayout());
        pnGiua.setOpaque(false);

        JPanel pnHop = new JPanel(new GridLayout(3, 1, 0, 12));
        pnHop.setOpaque(false);

        lblThongBaoXuLy = new JLabel("Đang thực hiện giao dịch...", SwingConstants.CENTER);
        lblThongBaoXuLy.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblThongBaoXuLy.setForeground(MAU_XANH_DAM);

        lblPhuXuLy = new JLabel("Xin vui lòng chờ trong giây lát", SwingConstants.CENTER);
        lblPhuXuLy.setFont(new Font("SansSerif", Font.PLAIN, 15));
        lblPhuXuLy.setForeground(Color.DARK_GRAY);

        JProgressBar thanhTienTrinh = new JProgressBar();
        thanhTienTrinh.setIndeterminate(true);
        thanhTienTrinh.setForeground(MAU_XANH_VCB);
        thanhTienTrinh.setPreferredSize(new Dimension(280, 22));

        pnHop.add(lblThongBaoXuLy);
        pnHop.add(lblPhuXuLy);
        pnHop.add(thanhTienTrinh);
        pnGiua.add(pnHop);

        pn.add(pnGiua, BorderLayout.CENTER);
        return pn;
    }

    private JPanel taoBanPhimVaKheMay() {
        JPanel pnSouth = new JPanel(new BorderLayout(16, 8));
        pnSouth.setBackground(new Color(55, 62, 66));
        pnSouth.setBorder(BorderFactory.createEmptyBorder(8, 16, 12, 16));

        JPanel pnBanPhim = new JPanel(new BorderLayout(10, 0));
        pnBanPhim.setOpaque(false);
        pnBanPhim.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                "Bàn phím ATM",
                0, 0, new Font("SansSerif", Font.BOLD, 12), Color.WHITE
        ));

        JPanel pnSo = new JPanel(new GridLayout(4, 3, 6, 6));
        pnSo.setOpaque(false);
        String[] phimSo = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "000", "<-"};
        for (int i = 0; i < phimSo.length; i++) {
            btnPhimSo[i] = new JButton(phimSo[i]);
            btnPhimSo[i].setFont(new Font("SansSerif", Font.BOLD, 14));
            btnPhimSo[i].setPreferredSize(new Dimension(64, 34));
            btnPhimSo[i].setBackground(new Color(225, 228, 232));
            btnPhimSo[i].setFocusPainted(false);
            btnPhimSo[i].addActionListener(this);
            pnSo.add(btnPhimSo[i]);
        }

        JPanel pnChucNang = new JPanel(new GridLayout(3, 1, 6, 6));
        pnChucNang.setOpaque(false);
        btnClear = new JButton("Clear");
        btnClear.setBackground(MAU_VANG_CLEAR);
        btnClear.setForeground(Color.BLACK);
        btnClear.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnClear.setPreferredSize(new Dimension(92, 36));
        btnClear.addActionListener(this);

        btnCancel = new JButton("Cancel");
        btnCancel.setBackground(MAU_DO_CANCEL);
        btnCancel.setForeground(Color.WHITE);
        btnCancel.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnCancel.addActionListener(this);

        btnEnter = new JButton("Enter");
        btnEnter.setBackground(MAU_XANH_ENTER);
        btnEnter.setForeground(Color.WHITE);
        btnEnter.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnEnter.addActionListener(this);

        pnChucNang.add(btnClear);
        pnChucNang.add(btnCancel);
        pnChucNang.add(btnEnter);

        pnBanPhim.add(pnSo, BorderLayout.CENTER);
        pnBanPhim.add(pnChucNang, BorderLayout.EAST);

        JPanel pnKheMay = new JPanel(new GridLayout(3, 1, 6, 8));
        pnKheMay.setOpaque(false);
        pnKheMay.setPreferredSize(new Dimension(350, 0));
        pnKheMay.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                "Khe thẻ & Khe tiền mặt",
                0, 0, new Font("SansSerif", Font.BOLD, 12), Color.WHITE
        ));

        JPanel pnChonThe = new JPanel(new BorderLayout(6, 0));
        pnChonThe.setOpaque(false);
        String[] dsNhanThe = new String[danhSachTaiKhoan.length];
        for (int i = 0; i < danhSachTaiKhoan.length; i++) {
            dsNhanThe[i] = danhSachTaiKhoan[i].getSoThe() + " - " + danhSachTaiKhoan[i].getTenChuThe();
        }
        cboTheMau = new JComboBox<>(dsNhanThe);
        btnTheVaoRa = new JButton("Đưa thẻ vào");
        btnTheVaoRa.setBackground(MAU_XANH_NUT);
        btnTheVaoRa.setForeground(Color.WHITE);
        btnTheVaoRa.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnTheVaoRa.addActionListener(this);
        pnChonThe.add(cboTheMau, BorderLayout.CENTER);
        pnChonThe.add(btnTheVaoRa, BorderLayout.EAST);

        lblKheThe = new JLabel("Khe thẻ: Trống", SwingConstants.CENTER);
        lblKheThe.setOpaque(true);
        lblKheThe.setBackground(new Color(30, 35, 38));
        lblKheThe.setForeground(Color.LIGHT_GRAY);
        lblKheThe.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblKheThe.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        lblKheTien = new JLabel("Khe tiền: Đang chờ", SwingConstants.CENTER);
        lblKheTien.setOpaque(true);
        lblKheTien.setBackground(new Color(30, 35, 38));
        lblKheTien.setForeground(Color.LIGHT_GRAY);
        lblKheTien.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblKheTien.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        pnKheMay.add(pnChonThe);
        pnKheMay.add(lblKheThe);
        pnKheMay.add(lblKheTien);

        pnSouth.add(pnBanPhim, BorderLayout.CENTER);
        pnSouth.add(pnKheMay, BorderLayout.EAST);
        return pnSouth;
    }

    private void ganSuKienChonO(final JTextField field) {
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                oDangNhap = field;
            }
        });
    }

    private void hienThiManHinh(String tenManHinh) {
        if ("CHAO".equals(tenManHinh)) {
            capNhatManHinhChao();
        }
        manHinhHienTai = tenManHinh;
        cardLayout.show(panelManHinh, tenManHinh);

        if ("PIN".equals(tenManHinh)) {
            oDangNhap = txtPin;
            txtPin.requestFocusInWindow();
        } else if ("SO_KHAC".equals(tenManHinh)) {
            oDangNhap = txtSoTienKhac;
            txtSoTienKhac.requestFocusInWindow();
        } else if ("CHUYEN_KHOAN".equals(tenManHinh)) {
            oDangNhap = txtStkNhan;
            txtStkNhan.requestFocusInWindow();
        } else if ("DOI_PIN".equals(tenManHinh)) {
            oDangNhap = txtPinCu;
            txtPinCu.requestFocusInWindow();
        } else {
            oDangNhap = null;
        }
    }

    private void chayTacVuCoCho(String thongBao, final Runnable tacVuSauKhiCho) {
        dangXuLy = true;
        lblThongBaoXuLy.setText(thongBao);
        lblPhuXuLy.setText(tiengViet ? "Xin vui lòng chờ trong giây lát" : "Please wait a moment");
        hienThiManHinh("XU_LY");

        Thread luongCho = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Thread.sleep(750);
                } catch (InterruptedException ex) {

                }
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        dangXuLy = false;
                        tacVuSauKhiCho.run();
                    }
                });
            }
        });
        luongCho.setDaemon(true);
        luongCho.start();
    }

    private String dinhDangTienNgan(double soTien) {
        if (Math.abs(soTien - Math.round(soTien)) < 0.005) {
            return String.format(Locale.US, "%,.0f VND", soTien);
        }
        return String.format(Locale.US, "%,.2f VND", soTien);
    }

    private void capNhatManHinhChao() {
        try {
            danhSachTaiKhoan = KetNoiCSDL.taiDanhSachTaiKhoan();
        } catch (Exception ex) {
        }

        StringBuilder dsHtml = new StringBuilder();
        for (int i = 0; i < danhSachTaiKhoan.length; i++) {
            TaiKhoan tk = danhSachTaiKhoan[i];
            String khoa = tk.isBiKhoa() ? (tiengViet ? " (Đã khóa)" : " (Locked)") : "";
            String pinMacDinh = tk.getSoThe().equals("9704360012345678") ? " | PIN: 123456"
                    : (tk.getSoThe().equals("9704360088889999") ? " | PIN: 654321" : "");
            if (i > 0) {
                dsHtml.append("<br>");
            }
            if (tiengViet) {
                dsHtml.append("- Thẻ ").append(i + 1).append(": ").append(tk.getSoThe())
                      .append(pinMacDinh).append(" | Số dư: ").append(dinhDangTienNgan(tk.getSoDu())).append(khoa);
            } else {
                dsHtml.append("- Card ").append(i + 1).append(": ").append(tk.getSoThe())
                      .append(pinMacDinh).append(" | Balance: ").append(dinhDangTienNgan(tk.getSoDu())).append(khoa);
            }
        }
        if (danhSachTaiKhoan.length == 0) {
            dsHtml.append(tiengViet ? "(Chưa có dữ liệu từ CSDL MySQL)" : "(No data loaded from MySQL)");
        }

        if (tiengViet) {
            lblNoiDungChao.setText(
                    "<html><div style='text-align:center; width:450px;'>"
                    + "Vui lòng đưa thẻ ATM Vietcombank vào khe đọc thẻ phía dưới "
                    + "hoặc bấm nút <b>Đưa thẻ mẫu vào</b> để bắt đầu giao dịch.<br><br>"
                    + "<b>Tài khoản thử nghiệm (MySQL JDBC):</b><br>"
                    + dsHtml.toString()
                    + "</div></html>"
            );
        } else {
            lblNoiDungChao.setText(
                    "<html><div style='text-align:center; width:450px;'>"
                    + "Please insert your Vietcombank ATM card into the slot below "
                    + "or click <b>Insert Demo Card</b> to start a transaction.<br><br>"
                    + "<b>Demo Accounts (MySQL JDBC):</b><br>"
                    + dsHtml.toString()
                    + "</div></html>"
            );
        }
    }

    private void capNhatNgonNgu() {
        capNhatManHinhChao();
        if (tiengViet) {
            lblTenNganHang.setText("NGÂN HÀNG TMCP NGOẠI THƯƠNG VIỆT NAM - ATM");
            lblTieuDeChao.setText("THÔNG BÁO QUAN TRỌNG");
            lblSubChao.setText("Vietcombank kính chào Quý khách");
            btnChaoQr.setText("Rút tiền bằng mã QR");
            btnChaoDuaThe.setText("Đưa thẻ mẫu vào >>");

            lblHuongDanPin.setText("(Ấn Enter để đồng ý, Clear để nhập lại)");
            lblCanhBaoCheTay.setText("Khách hàng phải che tay khi nhập số PIN");
            lblNhapPin.setText("Nhập mã PIN (6 số):");
            btnXacNhanPin.setText("Đồng ý (Enter)");
            btnHuyPin.setText("Hủy bỏ");

            lblTieuDeMenu.setText("Xin vui lòng lựa chọn giao dịch");
            lblLuuYMenu.setText("(Ngân hàng sẽ thu phí chủ thẻ VCB giao dịch tại ATM của ngân hàng)");
            btnMenuTrai[0].setText("Rút tiền");
            btnMenuTrai[1].setText("Xem số dư");
            btnMenuTrai[2].setText("Đổi PIN");
            btnMenuTrai[3].setText("T.T. Bảo hiểm & DVTC");
            btnMenuPhai[0].setText("Đăng ký dịch vụ");
            btnMenuPhai[1].setText("Chuyển khoản");
            btnMenuPhai[2].setText("Thanh toán");
            btnMenuPhai[3].setText("Thoát / Trả thẻ");

            lblTieuDeRutTien.setText("Xin vui lòng lựa chọn số tiền");
            lblLuuYRutTien.setText("(Phí rút tiền 1,000 VND + VAT 100 VND đối với thẻ ghi nợ VCB)");
            btnRutTrai[3].setText("Hủy bỏ");
            btnRutPhai[3].setText("Số khác");

            lblBoiSoSoKhac.setText("ATM chỉ trả được số tiền là bội số của 20000");
            lblMoiNhapSoKhac.setText("Xin hãy nhập số tiền");
            lblLuuYSoKhac.setText("(Số tiền nhập vào phải là VND - Ấn Cancel để thoát)");
            btnDongYSoKhac.setText("Đồng ý (Enter)");
            btnQuayLaiSoKhac.setText("Quay lại");

            lblTieuDeChuyenKhoan.setText("CHUYỂN KHOẢN NỘI BỘ VIETCOMBANK");
            lblGoiYChuyenKhoan.setText("Nhập số thẻ nhận và số tiền (Gợi ý TK mẫu: 9704360088889999)");
            lblStkNhan.setText("Số thẻ / Tài khoản nhận:");
            lblTienChuyen.setText("Số tiền chuyển (VND):");
            btnChonTaiKhoanMau.setText("Điền TK mẫu (TRAN THI B)");
            btnXacNhanChuyen.setText("Xác nhận chuyển");
            btnHuyChuyen.setText("Hủy bỏ");

            lblTieuDeDoiPin.setText("ĐỔI MÃ PIN THẺ ATM");
            lblNoteDoiPin.setText("Mã PIN mới phải gồm 6 chữ số");
            lblPinCu.setText("Nhập mã PIN cũ:");
            lblPinMoi.setText("Nhập mã PIN mới:");
            lblXacNhanPinMoi.setText("Nhập lại PIN mới:");
            btnXacNhanDoiPin.setText("Xác nhận đổi PIN");
            btnHuyDoiPin.setText("Hủy bỏ");

            lblTieuDeSoDu.setText("Số dư tài khoản của bạn");
            lblThongDiepMoiTruong.setText("<html><div style='text-align:center; width:400px;'>"
                    + "BẢO VỆ MÔI TRƯỜNG, Quý khách vui lòng chỉ in hóa đơn trong trường hợp thật sự cần thiết."
                    + "</div></html>");
            btnKhongInHoaDon.setText("Không in hóa đơn");
            btnInHoaDon.setText("In hóa đơn");
            btnGiaoDichKhacSoDu.setText("Giao dịch khác");

            lblTieuDeBienLai.setText("HÓA ĐƠN GIAO DỊCH ATM VIETCOMBANK");
            btnTiepTucBienLai.setText("Giao dịch khác");
            btnKetThucBienLai.setText("Nhận thẻ & Kết thúc");
        } else {
            lblTenNganHang.setText("JOINT STOCK COMMERCIAL BANK FOR FOREIGN TRADE OF VIETNAM");
            lblTieuDeChao.setText("IMPORTANT NOTICE");
            lblSubChao.setText("Welcome to Vietcombank ATM");
            btnChaoQr.setText("QR Cash Withdrawal");
            btnChaoDuaThe.setText("Insert Demo Card >>");

            lblHuongDanPin.setText("(Press Enter to confirm, Clear to re-enter)");
            lblCanhBaoCheTay.setText("Please shield the keypad while entering your PIN");
            lblNhapPin.setText("Enter PIN (6 digits):");
            btnXacNhanPin.setText("Confirm (Enter)");
            btnHuyPin.setText("Cancel");

            lblTieuDeMenu.setText("Please select your transaction");
            lblLuuYMenu.setText("(Transaction fees may apply for ATM services)");
            btnMenuTrai[0].setText("Cash Withdrawal");
            btnMenuTrai[1].setText("Balance Inquiry");
            btnMenuTrai[2].setText("Change PIN");
            btnMenuTrai[3].setText("Insurance & Finance");
            btnMenuPhai[0].setText("Service Register");
            btnMenuPhai[1].setText("Fund Transfer");
            btnMenuPhai[2].setText("Bill Payment");
            btnMenuPhai[3].setText("Exit / Return Card");

            lblTieuDeRutTien.setText("Please select amount");
            lblLuuYRutTien.setText("(Withdrawal fee 1,000 VND + VAT 100 VND for VCB debit card)");
            btnRutTrai[3].setText("Cancel");
            btnRutPhai[3].setText("Other Amount");

            lblBoiSoSoKhac.setText("ATM dispenses multiples of 20000 VND only");
            lblMoiNhapSoKhac.setText("Please enter amount");
            lblLuuYSoKhac.setText("(Amount must be in VND - Press Cancel to exit)");
            btnDongYSoKhac.setText("Confirm (Enter)");
            btnQuayLaiSoKhac.setText("Back");

            lblTieuDeChuyenKhoan.setText("VIETCOMBANK INTERNAL TRANSFER");
            lblGoiYChuyenKhoan.setText("Enter card number and amount (Demo: 9704360088889999)");
            lblStkNhan.setText("Beneficiary Card / Account:");
            lblTienChuyen.setText("Amount (VND):");
            btnChonTaiKhoanMau.setText("Fill Demo Account (TRAN THI B)");
            btnXacNhanChuyen.setText("Transfer");
            btnHuyChuyen.setText("Cancel");

            lblTieuDeDoiPin.setText("CHANGE ATM PIN");
            lblNoteDoiPin.setText("New PIN must be exactly 6 digits");
            lblPinCu.setText("Current PIN:");
            lblPinMoi.setText("New PIN:");
            lblXacNhanPinMoi.setText("Confirm New PIN:");
            btnXacNhanDoiPin.setText("Change PIN");
            btnHuyDoiPin.setText("Cancel");

            lblTieuDeSoDu.setText("Your available balance");
            lblThongDiepMoiTruong.setText("<html><div style='text-align:center; width:400px;'>"
                    + "PROTECT THE ENVIRONMENT, Please print receipt only when strictly necessary."
                    + "</div></html>");
            btnKhongInHoaDon.setText("No Receipt");
            btnInHoaDon.setText("Print Receipt");
            btnGiaoDichKhacSoDu.setText("Other Transaction");

            lblTieuDeBienLai.setText("VIETCOMBANK ATM TRANSACTION RECEIPT");
            btnTiepTucBienLai.setText("Other Transaction");
            btnKetThucBienLai.setText("Take Card & Exit");
        }
    }

    private String dinhDangTien(double soTien) {
        return String.format(Locale.US, "%,.2f VND", soTien);
    }

    private void duaTheVao() {
        int viTri = cboTheMau.getSelectedIndex();
        if (viTri < 0 || viTri >= danhSachTaiKhoan.length) {
            return;
        }
        TaiKhoan theChon = danhSachTaiKhoan[viTri];
        try {
            TaiKhoan moiNhat = KetNoiCSDL.taiTaiKhoanTheoSoThe(theChon.getSoThe());
            if (moiNhat != null) {
                theChon = moiNhat;
                danhSachTaiKhoan[viTri] = moiNhat;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    (tiengViet ? "Lỗi đọc dữ liệu thẻ từ MySQL: " : "MySQL error: ") + ex.getMessage(),
                    "Vietcombank ATM", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (theChon.isBiKhoa()) {
            JOptionPane.showMessageDialog(this,
                    tiengViet ? "Thẻ này đã bị khóa do nhập sai PIN 3 lần!" : "This card is locked!",
                    "Vietcombank ATM", JOptionPane.WARNING_MESSAGE);
            return;
        }

        taiKhoanHienTai = theChon;
        soLanSaiPin = 0;
        txtPin.setText("");
        btnTheVaoRa.setText("Trả thẻ");
        cboTheMau.setEnabled(false);

        lblTrangThaiThe.setText("Thẻ: " + taiKhoanHienTai.laySoTheAn());
        lblKheThe.setBackground(new Color(27, 94, 32));
        lblKheThe.setForeground(Color.GREEN);
        lblKheThe.setText("Khe thẻ: Đã nhận " + taiKhoanHienTai.laySoTheAn());
        lblKheTien.setBackground(new Color(30, 35, 38));
        lblKheTien.setForeground(Color.LIGHT_GRAY);
        lblKheTien.setText("Khe tiền: Đang chờ");

        hienThiManHinh("NGON_NGU");
    }

    private void traTheVeManHinhChao(String thongBaoThem) {
        taiKhoanHienTai = null;
        soLanSaiPin = 0;
        txtPin.setText("");
        btnTheVaoRa.setText("Đưa thẻ vào");
        cboTheMau.setEnabled(true);

        lblTrangThaiThe.setText("Chưa đưa thẻ");
        lblKheThe.setBackground(new Color(30, 35, 38));
        lblKheThe.setForeground(Color.LIGHT_GRAY);
        lblKheThe.setText("Khe thẻ: Trống");

        if (thongBaoThem != null && !thongBaoThem.isEmpty()) {
            JOptionPane.showMessageDialog(this, thongBaoThem, "Vietcombank ATM", JOptionPane.INFORMATION_MESSAGE);
        }
        lblKheTien.setBackground(new Color(30, 35, 38));
        lblKheTien.setForeground(Color.LIGHT_GRAY);
        lblKheTien.setText("Khe tiền: Đang chờ");
        hienThiManHinh("CHAO");
    }

    private void kiemTraDangNhapPin() {
        if (taiKhoanHienTai == null) {
            return;
        }
        String pinNhap = new String(txtPin.getPassword()).trim();
        if (!TaiKhoan.laPinHopLe(pinNhap)) {
            JOptionPane.showMessageDialog(this,
                    tiengViet ? "Mã PIN phải gồm đúng 6 chữ số!" : "PIN must be 6 digits!",
                    "Vietcombank ATM", JOptionPane.WARNING_MESSAGE);
            txtPin.setText("");
            return;
        }

        if (taiKhoanHienTai.kiemTraPin(pinNhap)) {
            soLanSaiPin = 0;
            txtPin.setText("");
            chayTacVuCoCho(tiengViet ? "Đang xác thực mã PIN..." : "Verifying PIN...", new Runnable() {
                @Override
                public void run() {
                    hienThiManHinh("MENU");
                }
            });
        } else {
            soLanSaiPin++;
            txtPin.setText("");
            if (soLanSaiPin >= 3) {
                taiKhoanHienTai.setBiKhoa(true);
                try {
                    KetNoiCSDL.capNhatTrangThaiKhoa(taiKhoanHienTai.getSoThe(), true);
                } catch (Exception ex) {
                }
                traTheVeManHinhChao(tiengViet
                        ? "Bạn đã nhập sai PIN quá 3 lần. Thẻ đã bị khóa tạm thời!"
                        : "Incorrect PIN 3 times. Card temporarily locked!");
            } else {
                JOptionPane.showMessageDialog(this,
                        (tiengViet ? "Sai mã PIN! Còn " : "Wrong PIN! Remaining attempts: ") + (3 - soLanSaiPin),
                        "Vietcombank ATM", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void thucHienRutTien(final double soTien) {
        if (taiKhoanHienTai == null) {
            return;
        }
        if (soTien <= 0 || soTien % 20000 != 0) {
            JOptionPane.showMessageDialog(this,
                    tiengViet ? "Số tiền rút phải là bội số của 20,000 VND!" : "Amount must be a multiple of 20,000 VND!",
                    "Vietcombank ATM", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (soTien > 10000000) {
            JOptionPane.showMessageDialog(this,
                    tiengViet ? "Hạn mức rút tối đa 10,000,000 VND/lần!" : "Maximum withdrawal is 10,000,000 VND per transaction!",
                    "Vietcombank ATM", JOptionPane.WARNING_MESSAGE);
            return;
        }

        final double phi = 1000;
        final double vat = 100;
        try {
            if (!KetNoiCSDL.thucHienRutTien(taiKhoanHienTai.getSoThe(), soTien, phi + vat)) {
                JOptionPane.showMessageDialog(this,
                        tiengViet ? "Số dư tài khoản không đủ (tính cả phí 1,100 VND)!" : "Insufficient balance!",
                        "Vietcombank ATM", JOptionPane.ERROR_MESSAGE);
                return;
            }
            TaiKhoan sauRut = KetNoiCSDL.taiTaiKhoanTheoSoThe(taiKhoanHienTai.getSoThe());
            if (sauRut != null) {
                taiKhoanHienTai = sauRut;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    (tiengViet ? "Lỗi cập nhật CSDL MySQL: " : "MySQL update error: ") + ex.getMessage(),
                    "Vietcombank ATM", JOptionPane.ERROR_MESSAGE);
            return;
        }

        chayTacVuCoCho(tiengViet ? "Đang thực hiện giao dịch..." : "Processing transaction...", new Runnable() {
            @Override
            public void run() {
                loaiGiaoDichCuoi = tiengViet ? "RÚT TIỀN MẶT" : "CASH WITHDRAWAL";
                soTienGiaoDichCuoi = soTien;
                phiGiaoDichCuoi = phi;
                vatGiaoDichCuoi = vat;
                thongTinThemCuoi = "";

                lblKheTien.setBackground(new Color(27, 94, 32));
                lblKheTien.setForeground(Color.GREEN);
                lblKheTien.setText("Khe tiền: Đã nhả " + dinhDangTien(soTien));

                capNhatManHinhSoDu();
                hienThiManHinh("SO_DU_HOA_DON");
            }
        });
    }

    private void xuLyXemSoDu() {
        if (taiKhoanHienTai == null) {
            return;
        }
        try {
            TaiKhoan moiNhat = KetNoiCSDL.taiTaiKhoanTheoSoThe(taiKhoanHienTai.getSoThe());
            if (moiNhat != null) {
                taiKhoanHienTai = moiNhat;
            }
        } catch (Exception ex) {
        }
        loaiGiaoDichCuoi = tiengViet ? "VẤN TIN SỐ DƯ" : "BALANCE INQUIRY";
        soTienGiaoDichCuoi = 0;
        phiGiaoDichCuoi = 0;
        vatGiaoDichCuoi = 0;
        thongTinThemCuoi = "";
        capNhatManHinhSoDu();
        hienThiManHinh("SO_DU_HOA_DON");
    }

    private void capNhatManHinhSoDu() {
        if (taiKhoanHienTai == null) {
            return;
        }
        lblGiaTriSoDu.setText(dinhDangTien(taiKhoanHienTai.getSoDu()));
        lblPhiGiaoDich.setText("Fee : " + dinhDangTien(phiGiaoDichCuoi) + "   |   VAT: " + dinhDangTien(vatGiaoDichCuoi));
    }

    private void xuLyChuyenKhoan() {
        if (taiKhoanHienTai == null) {
            return;
        }
        String stkNhan = txtStkNhan.getText().trim();
        String chuoiTien = txtTienChuyen.getText().trim().replace(",", "").replace(" ", "");

        TaiKhoan timThay = null;
        try {
            timThay = KetNoiCSDL.taiTaiKhoanTheoSoThe(stkNhan);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    (tiengViet ? "Lỗi truy vấn CSDL MySQL: " : "MySQL query error: ") + ex.getMessage(),
                    "Vietcombank ATM", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (timThay == null || timThay.getSoThe().equals(taiKhoanHienTai.getSoThe())) {
            JOptionPane.showMessageDialog(this,
                    tiengViet ? "Số thẻ/tài khoản nhận không hợp lệ hoặc trùng với thẻ đang dùng!" : "Invalid beneficiary account!",
                    "Vietcombank ATM", JOptionPane.WARNING_MESSAGE);
            return;
        }

        final TaiKhoan nguoiNhan = timThay;
        try {
            final double soTien = Double.parseDouble(chuoiTien);
            if (soTien <= 0) {
                JOptionPane.showMessageDialog(this,
                        tiengViet ? "Số tiền chuyển phải lớn hơn 0!" : "Amount must be greater than 0!",
                        "Vietcombank ATM", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!KetNoiCSDL.thucHienChuyenKhoan(taiKhoanHienTai.getSoThe(), nguoiNhan.getSoThe(), soTien)) {
                JOptionPane.showMessageDialog(this,
                        tiengViet ? "Số dư không đủ để chuyển khoản!" : "Insufficient balance!",
                        "Vietcombank ATM", JOptionPane.ERROR_MESSAGE);
                return;
            }
            TaiKhoan sauChuyen = KetNoiCSDL.taiTaiKhoanTheoSoThe(taiKhoanHienTai.getSoThe());
            if (sauChuyen != null) {
                taiKhoanHienTai = sauChuyen;
            }

            chayTacVuCoCho(tiengViet ? "Đang chuyển khoản..." : "Transferring funds...", new Runnable() {
                @Override
                public void run() {
                    loaiGiaoDichCuoi = tiengViet ? "CHUYỂN KHOẢN" : "FUND TRANSFER";
                    soTienGiaoDichCuoi = soTien;
                    phiGiaoDichCuoi = 0;
                    vatGiaoDichCuoi = 0;
                    thongTinThemCuoi = "Tài khoản nhận: " + nguoiNhan.laySoTheAn() + " (" + nguoiNhan.getTenChuThe() + ")";

                    capNhatManHinhSoDu();
                    hienThiManHinh("SO_DU_HOA_DON");
                }
            });
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    tiengViet ? "Vui lòng nhập số tiền hợp lệ!" : "Please enter a valid amount!",
                    "Vietcombank ATM", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    (tiengViet ? "Lỗi chuyển khoản trên MySQL: " : "MySQL transfer error: ") + ex.getMessage(),
                    "Vietcombank ATM", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLyDoiPin() {
        if (taiKhoanHienTai == null) {
            return;
        }
        String pinCu = new String(txtPinCu.getPassword()).trim();
        String pinMoi = new String(txtPinMoi.getPassword()).trim();
        String xacNhan = new String(txtXacNhanPinMoi.getPassword()).trim();

        if (!taiKhoanHienTai.kiemTraPin(pinCu)) {
            JOptionPane.showMessageDialog(this,
                    tiengViet ? "Mã PIN cũ không chính xác!" : "Current PIN is incorrect!",
                    "Vietcombank ATM", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!TaiKhoan.laPinHopLe(pinMoi)) {
            JOptionPane.showMessageDialog(this,
                    tiengViet ? "Mã PIN mới phải gồm đúng 6 chữ số!" : "New PIN must be 6 digits!",
                    "Vietcombank ATM", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!pinMoi.equals(xacNhan)) {
            JOptionPane.showMessageDialog(this,
                    tiengViet ? "Xác nhận PIN mới không khớp!" : "PIN confirmation does not match!",
                    "Vietcombank ATM", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (pinMoi.equals(pinCu)) {
            JOptionPane.showMessageDialog(this,
                    tiengViet ? "Mã PIN mới phải khác PIN cũ!" : "New PIN must be different from old PIN!",
                    "Vietcombank ATM", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (KetNoiCSDL.doiPin(taiKhoanHienTai.getSoThe(), pinCu, pinMoi) && taiKhoanHienTai.doiPin(pinCu, pinMoi)) {
                JOptionPane.showMessageDialog(this,
                        tiengViet ? "Đổi mã PIN thành công!" : "PIN changed successfully!",
                        "Vietcombank ATM", JOptionPane.INFORMATION_MESSAGE);
                hienThiManHinh("MENU");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    (tiengViet ? "Lỗi đổi PIN trên MySQL: " : "MySQL PIN update error: ") + ex.getMessage(),
                    "Vietcombank ATM", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hienThiBienLai() {
        if (taiKhoanHienTai == null) {
            return;
        }
        String thoiGian = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());
        StringBuilder sb = new StringBuilder();
        sb.append("==============================================\n");
        sb.append("           VIETCOMBANK - BIÊN LAI ATM         \n");
        sb.append("==============================================\n");
        sb.append("Thời gian    : ").append(thoiGian).append("\n");
        sb.append("Chủ thẻ      : ").append(taiKhoanHienTai.getTenChuThe()).append("\n");
        sb.append("Số thẻ       : ").append(taiKhoanHienTai.laySoTheAn()).append("\n");
        sb.append("Loại GD      : ").append(loaiGiaoDichCuoi).append("\n");
        if (soTienGiaoDichCuoi > 0) {
            sb.append("Số tiền      : ").append(dinhDangTien(soTienGiaoDichCuoi)).append("\n");
        }
        if (!thongTinThemCuoi.isEmpty()) {
            sb.append(thongTinThemCuoi).append("\n");
        }
        sb.append("Phí GD       : ").append(dinhDangTien(phiGiaoDichCuoi)).append("\n");
        sb.append("Thuế VAT     : ").append(dinhDangTien(vatGiaoDichCuoi)).append("\n");
        sb.append("Số dư còn lại: ").append(dinhDangTien(taiKhoanHienTai.getSoDu())).append("\n");
        sb.append("----------------------------------------------\n");
        sb.append("  Cảm ơn Quý khách đã sử dụng dịch vụ VCB!   \n");
        sb.append("==============================================\n");
        txtBienLai.setText(sb.toString());
        hienThiManHinh("BIEN_LAI");
    }

    private void xuLyNutBen(boolean benTrai, int hang) {
        if ("CHAO".equals(manHinhHienTai)) {
            if (!benTrai && hang == 2) {
                btnChaoQr.doClick();
            } else if (!benTrai && hang == 3) {
                btnChaoDuaThe.doClick();
            }
        } else if ("NGON_NGU".equals(manHinhHienTai) && !benTrai) {
            if (hang == 0) {
                btnTiengViet.doClick();
            } else if (hang == 1) {
                btnTiengAnh.doClick();
            } else if (hang == 3) {
                btnHuyNgonNgu.doClick();
            }
        } else if ("PIN".equals(manHinhHienTai)) {
            if (benTrai && hang == 3) {
                btnHuyPin.doClick();
            } else if (!benTrai && hang == 3) {
                btnXacNhanPin.doClick();
            }
        } else if ("MENU".equals(manHinhHienTai)) {
            if (benTrai) {
                btnMenuTrai[hang].doClick();
            } else {
                btnMenuPhai[hang].doClick();
            }
        } else if ("RUT_TIEN".equals(manHinhHienTai)) {
            if (benTrai) {
                btnRutTrai[hang].doClick();
            } else {
                btnRutPhai[hang].doClick();
            }
        } else if ("SO_KHAC".equals(manHinhHienTai)) {
            if (benTrai && hang == 3) {
                btnQuayLaiSoKhac.doClick();
            } else if (!benTrai && hang == 3) {
                btnDongYSoKhac.doClick();
            }
        } else if ("CHUYEN_KHOAN".equals(manHinhHienTai)) {
            if (benTrai && hang == 3) {
                btnHuyChuyen.doClick();
            } else if (!benTrai && hang == 3) {
                btnXacNhanChuyen.doClick();
            }
        } else if ("DOI_PIN".equals(manHinhHienTai)) {
            if (benTrai && hang == 3) {
                btnHuyDoiPin.doClick();
            } else if (!benTrai && hang == 3) {
                btnXacNhanDoiPin.doClick();
            }
        } else if ("SO_DU_HOA_DON".equals(manHinhHienTai)) {
            if (benTrai && hang == 3) {
                btnGiaoDichKhacSoDu.doClick();
            } else if (!benTrai && hang == 2) {
                btnKhongInHoaDon.doClick();
            } else if (!benTrai && hang == 3) {
                btnInHoaDon.doClick();
            }
        } else if ("BIEN_LAI".equals(manHinhHienTai)) {
            if (benTrai && hang == 3) {
                btnTiepTucBienLai.doClick();
            } else if (!benTrai && hang == 3) {
                btnKetThucBienLai.doClick();
            }
        }
    }

    private void xuLyBanPhimSo(String phim) {
        if (oDangNhap == null) {
            return;
        }
        String hienTai = (oDangNhap instanceof JPasswordField)
                ? new String(((JPasswordField) oDangNhap).getPassword())
                : oDangNhap.getText();

        if ("<-".equals(phim)) {
            if (!hienTai.isEmpty()) {
                oDangNhap.setText(hienTai.substring(0, hienTai.length() - 1));
            }
            return;
        }

        if (oDangNhap instanceof JPasswordField) {
            if (hienTai.length() < 6 && !"000".equals(phim)) {
                oDangNhap.setText(hienTai + phim);
            }
        } else {
            oDangNhap.setText(hienTai + phim);
        }
    }

    private void xuLyNutClear() {
        if (oDangNhap != null) {
            oDangNhap.setText("");
            oDangNhap.requestFocusInWindow();
        }
    }

    private void xuLyNutCancel() {
        if ("CHAO".equals(manHinhHienTai)) {
            return;
        }
        if ("NGON_NGU".equals(manHinhHienTai) || "PIN".equals(manHinhHienTai) || "MENU".equals(manHinhHienTai)) {
            traTheVeManHinhChao(tiengViet ? "Giao dịch đã hủy. Vui lòng nhận lại thẻ!" : "Transaction cancelled. Please take your card!");
        } else {
            hienThiManHinh("MENU");
        }
    }

    private void xuLyNutEnter() {
        if ("PIN".equals(manHinhHienTai)) {
            kiemTraDangNhapPin();
        } else if ("SO_KHAC".equals(manHinhHienTai)) {
            btnDongYSoKhac.doClick();
        } else if ("CHUYEN_KHOAN".equals(manHinhHienTai)) {
            xuLyChuyenKhoan();
        } else if ("DOI_PIN".equals(manHinhHienTai)) {
            xuLyDoiPin();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (dangXuLy) {
            return;
        }
        Object src = e.getSource();

        for (int i = 0; i < 4; i++) {
            if (src == btnBenTrai[i]) {
                xuLyNutBen(true, i);
                return;
            }
            if (src == btnBenPhai[i]) {
                xuLyNutBen(false, i);
                return;
            }
        }

        for (int i = 0; i < btnPhimSo.length; i++) {
            if (src == btnPhimSo[i]) {
                xuLyBanPhimSo(btnPhimSo[i].getText());
                return;
            }
        }
        if (src == btnClear) {
            xuLyNutClear();
            return;
        }
        if (src == btnCancel) {
            xuLyNutCancel();
            return;
        }
        if (src == btnEnter) {
            xuLyNutEnter();
            return;
        }

        if (src == btnTheVaoRa) {
            if (taiKhoanHienTai == null) {
                duaTheVao();
            } else {
                traTheVeManHinhChao(tiengViet ? "Đã trả thẻ. Cảm ơn Quý khách!" : "Card returned. Thank you!");
            }
            return;
        }
        if (src == btnChaoDuaThe) {
            duaTheVao();
            return;
        }
        if (src == btnChaoQr) {
            JOptionPane.showMessageDialog(this,
                    tiengViet ? "Tính năng Rút tiền QR cần quét mã bằng ứng dụng VCB Digibank.\nVui lòng bấm 'Đưa thẻ mẫu vào' để mô phỏng trên ATM."
                              : "QR Withdrawal requires scanning with VCB Digibank app.\nPlease click 'Insert Demo Card' to simulate ATM flow.",
                    "Vietcombank ATM", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if (src == btnTiengViet) {
            tiengViet = true;
            capNhatNgonNgu();
            hienThiManHinh("PIN");
            return;
        }
        if (src == btnTiengAnh) {
            tiengViet = false;
            capNhatNgonNgu();
            hienThiManHinh("PIN");
            return;
        }
        if (src == btnHuyNgonNgu) {
            traTheVeManHinhChao(null);
            return;
        }

        if (src == btnXacNhanPin || src == txtPin) {
            kiemTraDangNhapPin();
            return;
        }
        if (src == btnHuyPin) {
            traTheVeManHinhChao(tiengViet ? "Đã hủy giao dịch. Vui lòng nhận lại thẻ!" : "Cancelled. Please take your card!");
            return;
        }

        if (src == btnMenuTrai[0]) {
            hienThiManHinh("RUT_TIEN");
        } else if (src == btnMenuTrai[1]) {
            xuLyXemSoDu();
        } else if (src == btnMenuTrai[2]) {
            txtPinCu.setText("");
            txtPinMoi.setText("");
            txtXacNhanPinMoi.setText("");
            hienThiManHinh("DOI_PIN");
        } else if (src == btnMenuTrai[3]) {
            JOptionPane.showMessageDialog(this,
                    tiengViet ? "Dịch vụ T.T. Bảo hiểm & DVTC đang được mô phỏng!" : "Insurance & Financial Services demo!",
                    "Vietcombank ATM", JOptionPane.INFORMATION_MESSAGE);
        } else if (src == btnMenuPhai[0]) {
            String lichSu = "";
            try {
                lichSu = KetNoiCSDL.layLichSuGanNhat(taiKhoanHienTai.getSoThe(), 5);
            } catch (Exception ex) {
                lichSu = "";
            }
            String thongTin = (tiengViet ? "Thông tin chủ thẻ:\nHọ tên: " : "Cardholder info:\nName: ")
                    + taiKhoanHienTai.getTenChuThe()
                    + "\nSố thẻ: " + taiKhoanHienTai.laySoTheAn()
                    + "\nTrạng thái: Đang hoạt động";
            if (!lichSu.isEmpty()) {
                thongTin += (tiengViet ? "\n\n5 giao dịch gần nhất (MySQL):\n" : "\n\nRecent transactions (MySQL):\n") + lichSu;
            }
            JOptionPane.showMessageDialog(this, thongTin, "Vietcombank ATM", JOptionPane.INFORMATION_MESSAGE);
        } else if (src == btnMenuPhai[1]) {
            txtStkNhan.setText("");
            txtTienChuyen.setText("");
            hienThiManHinh("CHUYEN_KHOAN");
        } else if (src == btnMenuPhai[2]) {
            JOptionPane.showMessageDialog(this,
                    tiengViet ? "Dịch vụ Thanh toán hóa đơn đang được mô phỏng!" : "Bill Payment service demo!",
                    "Vietcombank ATM", JOptionPane.INFORMATION_MESSAGE);
        } else if (src == btnMenuPhai[3]) {
            traTheVeManHinhChao(tiengViet ? "Cảm ơn Quý khách đã giao dịch tại Vietcombank!" : "Thank you for banking with Vietcombank!");
        }

        else if (src == btnRutTrai[0]) {
            thucHienRutTien(500000);
        } else if (src == btnRutTrai[1]) {
            thucHienRutTien(2000000);
        } else if (src == btnRutTrai[2]) {
            thucHienRutTien(5000000);
        } else if (src == btnRutTrai[3]) {
            hienThiManHinh("MENU");
        } else if (src == btnRutPhai[0]) {
            thucHienRutTien(1000000);
        } else if (src == btnRutPhai[1]) {
            thucHienRutTien(3000000);
        } else if (src == btnRutPhai[2]) {
            thucHienRutTien(10000000);
        } else if (src == btnRutPhai[3]) {
            txtSoTienKhac.setText("");
            hienThiManHinh("SO_KHAC");
        }

        else if (src == btnDongYSoKhac || src == txtSoTienKhac) {
            String chuoi = txtSoTienKhac.getText().trim().replace(",", "").replace(" ", "");
            try {
                double soTien = Double.parseDouble(chuoi);
                thucHienRutTien(soTien);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        tiengViet ? "Vui lòng nhập số tiền hợp lệ!" : "Please enter a valid number!",
                        "Vietcombank ATM", JOptionPane.ERROR_MESSAGE);
            }
        } else if (src == btnQuayLaiSoKhac) {
            hienThiManHinh("RUT_TIEN");
        }

        else if (src == btnChonTaiKhoanMau) {
            if (taiKhoanHienTai != null && taiKhoanHienTai.getSoThe().equals("9704360088889999")) {
                txtStkNhan.setText("9704360012345678");
            } else {
                txtStkNhan.setText("9704360088889999");
            }
            txtTienChuyen.requestFocusInWindow();
        } else if (src == btnXacNhanChuyen || src == txtTienChuyen) {
            xuLyChuyenKhoan();
        } else if (src == btnHuyChuyen) {
            hienThiManHinh("MENU");
        }

        else if (src == btnXacNhanDoiPin || src == txtXacNhanPinMoi) {
            xuLyDoiPin();
        } else if (src == btnHuyDoiPin) {
            hienThiManHinh("MENU");
        }

        else if (src == btnKhongInHoaDon) {
            traTheVeManHinhChao(tiengViet ? "Giao dịch hoàn tất. Vui lòng nhận lại thẻ và tiền!" : "Transaction complete. Please take your card and cash!");
        } else if (src == btnInHoaDon) {
            hienThiBienLai();
        } else if (src == btnGiaoDichKhacSoDu) {
            hienThiManHinh("MENU");
        }

        else if (src == btnTiepTucBienLai) {
            hienThiManHinh("MENU");
        } else if (src == btnKetThucBienLai) {
            traTheVeManHinhChao(tiengViet ? "Giao dịch hoàn tất. Vui lòng nhận lại thẻ!" : "Transaction complete. Please take your card!");
        }

    }

    public static void main(String[] args) {
        new ATM_Vietcombank();
    }
}
