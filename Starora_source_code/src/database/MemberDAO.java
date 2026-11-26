package database;

import model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;
import java.time.LocalDate;
import security.PasswordUtil;

public class MemberDAO {

    private static final String MEMBER_SELECT =
        "SELECT m.*, g.free_drink_eligible, gl.gold_voucher_count, gl.gold_expiry_date " +
        "FROM member m " +
        "LEFT JOIN green_level g ON m.id = g.member_id " +
        "LEFT JOIN gold_level gl ON m.id = gl.member_id ";

    public ObservableList<StaroraRewards> getAllMembers() {
        ObservableList<StaroraRewards> list = FXCollections.observableArrayList();
        String sql = MEMBER_SELECT + "ORDER BY m.id ASC";

        try (Connection conn = PostgreSQLConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                StaroraRewards member = mapMember(rs);
                if (member != null) list.add(member);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Mengambil member berdasarkan email lalu memverifikasi password dengan BCrypt.
     * Akun lama yang masih menyimpan plaintext akan di-upgrade menjadi BCrypt
     * setelah login pertamanya berhasil.
     */
    public StaroraRewards authenticate(String email, String password) throws SQLException {
        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            return null;
        }

        String sql = MEMBER_SELECT + "WHERE LOWER(m.email) = LOWER(?)";

        try (Connection conn = PostgreSQLConnection.getConnection()) {
            StaroraRewards member;
            String storedPassword;

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, email.trim());

                try (ResultSet rs = pstmt.executeQuery()) {
                    if (!rs.next()) return null;
                    storedPassword = rs.getString("password");
                    if (!PasswordUtil.matches(password, storedPassword)) return null;
                    member = mapMember(rs);
                }
            }

            if (member == null || !member.validate()) return null;

            // Migrasi transparan: data akun lama tidak perlu dihapus atau dibuat ulang.
            if (PasswordUtil.needsUpgrade(storedPassword)) {
                String upgradedHash = PasswordUtil.hashPassword(password);
                String updateSql = "UPDATE member SET password = ? WHERE id = ? AND password = ?";
                try (PreparedStatement update = conn.prepareStatement(updateSql)) {
                    update.setString(1, upgradedHash);
                    update.setInt(2, member.getId());
                    update.setString(3, storedPassword);
                    int updated = update.executeUpdate();

                    if (updated > 0) {
                        member.setPassword(upgradedHash);
                    } else {
                        // Jika password berubah bersamaan, jangan menimpa perubahan tersebut.
                        try (PreparedStatement reload = conn.prepareStatement(
                                "SELECT password FROM member WHERE id = ?")) {
                            reload.setInt(1, member.getId());
                            try (ResultSet latest = reload.executeQuery()) {
                                if (!latest.next() || !PasswordUtil.matches(password, latest.getString(1))) {
                                    return null;
                                }
                                member.setPassword(latest.getString(1));
                            }
                        }
                    }
                }
            }

            return member;
        }
    }

    private StaroraRewards mapMember(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nama = rs.getString("nama");
        String email = rs.getString("email");
        String password = rs.getString("password");
        String levelType = rs.getString("level_type");
        int stars = rs.getInt("total_stars");
        Date joined = rs.getDate("join_date");
        LocalDate joinDate = joined == null ? LocalDate.now() : joined.toLocalDate();

        if ("GREEN".equalsIgnoreCase(levelType)) {
            return new GreenLevel(
                id, nama, email, password, stars, joinDate,
                rs.getBoolean("free_drink_eligible")
            );
        }

        if ("GOLD".equalsIgnoreCase(levelType)) {
            int vouchers = rs.getInt("gold_voucher_count");
            Date exp = rs.getDate("gold_expiry_date");
            LocalDate expiry = exp == null ? LocalDate.now().plusYears(1) : exp.toLocalDate();
            return new GoldLevel(id, nama, email, password, stars, joinDate, vouchers, expiry);
        }

        return null;
    }

    public boolean insertMember(StaroraRewards member) {
        String sqlMember = "INSERT INTO member (nama, email, password, level_type, total_stars, join_date) " +
                           "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";

        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int generatedId;
                String passwordHash = PasswordUtil.hashForStorage(member.getPassword());
                try (PreparedStatement pstmt = conn.prepareStatement(sqlMember)) {
                    pstmt.setString(1, member.getNama());
                    pstmt.setString(2, member.getEmail());
                    pstmt.setString(3, passwordHash);
                    pstmt.setString(4, member.getLevelType());
                    pstmt.setInt(5, member.getTotalStars());
                    pstmt.setDate(6, Date.valueOf(member.getJoinDate()));

                    try (ResultSet rs = pstmt.executeQuery()) {
                        if (!rs.next()) throw new SQLException("ID member baru tidak berhasil dibuat.");
                        generatedId = rs.getInt(1);
                    }
                }

                member.setId(generatedId);
                member.setPassword(passwordHash);
                insertLevelDetail(conn, member);
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateMember(StaroraRewards member) {
        String sql = "UPDATE member SET nama = ?, email = ?, password = ?, level_type = ? WHERE id = ?";

        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int updated;
                String passwordHash = PasswordUtil.hashForStorage(member.getPassword());
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, member.getNama());
                    pstmt.setString(2, member.getEmail());
                    pstmt.setString(3, passwordHash);
                    pstmt.setString(4, member.getLevelType());
                    pstmt.setInt(5, member.getId());
                    updated = pstmt.executeUpdate();
                }

                if (updated == 0) {
                    conn.rollback();
                    return false;
                }

                // Simpan hash di object agar plaintext tidak terus berada di memory aplikasi.
                member.setPassword(passwordHash);

                // Pastikan detail tabel turunan sesuai dengan tipe member terbaru.
                try (PreparedStatement deleteGreen = conn.prepareStatement(
                         "DELETE FROM green_level WHERE member_id = ?");
                     PreparedStatement deleteGold = conn.prepareStatement(
                         "DELETE FROM gold_level WHERE member_id = ?")) {
                    deleteGreen.setInt(1, member.getId());
                    deleteGreen.executeUpdate();
                    deleteGold.setInt(1, member.getId());
                    deleteGold.executeUpdate();
                }

                insertLevelDetail(conn, member);
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void insertLevelDetail(Connection conn, StaroraRewards member) throws SQLException {
        if (member instanceof GreenLevel) {
            GreenLevel green = (GreenLevel) member;
            String sql = "INSERT INTO green_level (member_id, free_drink_eligible) VALUES (?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, member.getId());
                pstmt.setBoolean(2, green.isFreeDrinkEligible());
                pstmt.executeUpdate();
            }
        } else if (member instanceof GoldLevel) {
            GoldLevel gold = (GoldLevel) member;
            String sql = "INSERT INTO gold_level (member_id, gold_voucher_count, gold_expiry_date) VALUES (?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, member.getId());
                pstmt.setInt(2, gold.getGoldVoucherCount());
                if (gold.getGoldExpiryDate() == null) {
                    pstmt.setNull(3, Types.DATE);
                } else {
                    pstmt.setDate(3, Date.valueOf(gold.getGoldExpiryDate()));
                }
                pstmt.executeUpdate();
            }
        }
    }

    public boolean deleteMember(int id) {
        String sql = "DELETE FROM member WHERE id = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
