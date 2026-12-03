public class TaiKhoan {
    private String soThe;
    private String tenChuThe;
    private String maPin;
    private double soDu;
    private boolean biKhoa;

    public TaiKhoan(String soThe, String tenChuThe, String maPin, double soDu) {
        this.soThe = soThe;
        this.tenChuThe = tenChuThe;
        this.maPin = maPin;
        this.soDu = soDu;
        this.biKhoa = false;
    }

    public String getSoThe() {
        return soThe;
    }

    public String getTenChuThe() {
        return tenChuThe;
    }

    public synchronized double getSoDu() {
        return soDu;
    }

    public synchronized boolean isBiKhoa() {
        return biKhoa;
    }

    public synchronized void setBiKhoa(boolean biKhoa) {
        this.biKhoa = biKhoa;
    }

    public String laySoTheAn() {
        if (soThe != null && soThe.length() >= 4) {
            return "**** **** **** " + soThe.substring(soThe.length() - 4);
        }
        return soThe;
    }

    public synchronized boolean kiemTraPin(String pinNhap) {
        if (pinNhap == null) {
            return false;
        }
        return this.maPin.equals(pinNhap);
    }

    public synchronized boolean rutTien(double soTien, double phiGiaoDich) {
        if (soTien <= 0 || phiGiaoDich < 0) {
            return false;
        }
        if (soTien + phiGiaoDich > this.soDu) {
            return false;
        }
        this.soDu -= (soTien + phiGiaoDich);
        return true;
    }

    public boolean chuyenKhoan(TaiKhoan nguoiNhan, double soTien) {
        if (nguoiNhan == null || nguoiNhan == this || soTien <= 0) {
            return false;
        }
        TaiKhoan khoaTruoc = this.soThe.compareTo(nguoiNhan.soThe) < 0 ? this : nguoiNhan;
        TaiKhoan khoaSau = (khoaTruoc == this) ? nguoiNhan : this;

        synchronized (khoaTruoc) {
            synchronized (khoaSau) {
                if (soTien > this.soDu) {
                    return false;
                }
                this.soDu -= soTien;
                nguoiNhan.soDu += soTien;
                return true;
            }
        }
    }

    public static double tinhTongSoDu(TaiKhoan tk1, TaiKhoan tk2) {
        TaiKhoan khoaTruoc = tk1.soThe.compareTo(tk2.soThe) < 0 ? tk1 : tk2;
        TaiKhoan khoaSau = (khoaTruoc == tk1) ? tk2 : tk1;
        synchronized (khoaTruoc) {
            synchronized (khoaSau) {
                return tk1.soDu + tk2.soDu;
            }
        }
    }

    public synchronized boolean doiPin(String pinCu, String pinMoi) {
        if (!kiemTraPin(pinCu)) {
            return false;
        }
        if (!laPinHopLe(pinMoi)) {
            return false;
        }
        this.maPin = pinMoi;
        return true;
    }

    public static boolean laPinHopLe(String pin) {
        if (pin == null || pin.length() != 6) {
            return false;
        }
        for (int i = 0; i < pin.length(); i++) {
            if (!Character.isDigit(pin.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}
