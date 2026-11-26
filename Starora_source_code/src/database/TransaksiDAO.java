package database;

import model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;

public class TransaksiDAO {
    private final MemberDAO memberDAO = new MemberDAO();
    private final MenuDAO menuDAO = new MenuDAO();

    public ObservableList<Transaksi> getAllTransaksi() {
        ObservableList<Transaksi> list = FXCollections.observableArrayList();
        Map<Integer, StaroraRewards> memberById = new HashMap<>();
        Map<Integer, Menu> menuById = new HashMap<>();

        for (StaroraRewards member : memberDAO.getAllMembers()) {
            memberById.put(member.getId(), member);
        }
        for (Menu menu : menuDAO.getAllMenu()) {
            menuById.put(menu.getId(), menu);
        }

        String sql = "SELECT * FROM transaksi ORDER BY id DESC";
        try (Connection conn = PostgreSQLConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int memberId = rs.getInt("member_id");
                StaroraRewards member = memberById.get(memberId);
                if (member == null) continue;

                List<Integer> productIds = readIntegerArray(rs, "listproduk");
                List<Integer> quantities = readIntegerArray(rs, "listjumlah");

                if (productIds.isEmpty()) {
                    productIds.add(rs.getInt("menu_id"));
                }
                if (quantities.isEmpty()) {
                    quantities.add(rs.getInt("jumlah"));
                }

                List<Menu> orderedMenus = new ArrayList<>();
                List<Integer> orderedQuantities = new ArrayList<>();
                for (int i = 0; i < productIds.size(); i++) {
                    Menu menu = menuById.get(productIds.get(i));
                    if (menu == null) continue;
                    orderedMenus.add(menu);
                    orderedQuantities.add(i < quantities.size() ? quantities.get(i) : 1);
                }

                if (orderedMenus.isEmpty()) continue;
                Timestamp timestamp = rs.getTimestamp("tgl_transaksi");
                if (timestamp == null) continue;

                list.add(new Transaksi(
                    rs.getInt("id"),
                    member,
                    orderedMenus,
                    orderedQuantities,
                    timestamp.toLocalDateTime(),
                    rs.getInt("jumlah"),
                    rs.getDouble("total_bayar"),
                    rs.getInt("stars_earned")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private List<Integer> readIntegerArray(ResultSet rs, String columnName) throws SQLException {
        List<Integer> values = new ArrayList<>();
        Array sqlArray = rs.getArray(columnName);
        if (sqlArray == null) return values;

        try {
            Object rawArray = sqlArray.getArray();
            if (rawArray instanceof Object[]) {
                for (Object value : (Object[]) rawArray) {
                    if (value instanceof Number) {
                        values.add(((Number) value).intValue());
                    } else if (value != null) {
                        values.add(Integer.parseInt(value.toString()));
                    }
                }
            }
        } finally {
            sqlArray.free();
        }
        return values;
    }

    public Transaksi insertTransaksi(StaroraRewards member, List<Menu> orderedMenus, List<Integer> quantities,
                                    double totalBayar, int starsEarned) {
        if (member == null || orderedMenus == null || quantities == null || orderedMenus.isEmpty()
                || orderedMenus.size() != quantities.size()) {
            return null;
        }

        Integer[] menuIds = new Integer[orderedMenus.size()];
        Integer[] itemQuantities = new Integer[quantities.size()];
        int totalQuantity = 0;
        for (int i = 0; i < orderedMenus.size(); i++) {
            if (orderedMenus.get(i) == null || quantities.get(i) == null || quantities.get(i) <= 0) {
                return null;
            }
            menuIds[i] = orderedMenus.get(i).getId();
            itemQuantities[i] = quantities.get(i);
            totalQuantity += quantities.get(i);
        }

        
        String sqlTransaksi = "INSERT INTO transaksi "
                + "(member_id, menu_id, listproduk, listjumlah, jumlah, total_bayar, stars_earned) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id, tgl_transaksi";
        String sqlUpdateStars = "UPDATE member SET total_stars = total_stars + ? WHERE id = ?";

        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            Array productArray = null;
            Array quantityArray = null;
            int transactionId;
            LocalDateTime transactionTime;

            try {
                productArray = conn.createArrayOf("integer", menuIds);
                quantityArray = conn.createArrayOf("integer", itemQuantities);

                try (PreparedStatement pt = conn.prepareStatement(sqlTransaksi);
                     PreparedStatement pu = conn.prepareStatement(sqlUpdateStars)) {
                    pt.setInt(1, member.getId());
                    pt.setInt(2, menuIds[0]);
                    pt.setArray(3, productArray);
                    pt.setArray(4, quantityArray);
                    pt.setInt(5, totalQuantity);
                    pt.setDouble(6, totalBayar);
                    pt.setInt(7, starsEarned);

                    try (ResultSet rs = pt.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Nomor transaksi tidak berhasil dibuat.");
                        }
                        transactionId = rs.getInt("id");
                        Timestamp createdAt = rs.getTimestamp("tgl_transaksi");
                        if (createdAt == null) {
                            throw new SQLException("Waktu transaksi tidak tersedia.");
                        }
                        transactionTime = createdAt.toLocalDateTime();
                    }

                    pu.setInt(1, starsEarned);
                    pu.setInt(2, member.getId());
                    if (pu.executeUpdate() != 1) {
                        throw new SQLException("Member tidak ditemukan saat memperbarui Stars.");
                    }
                }

                conn.commit();
                return new Transaksi(transactionId, member, orderedMenus, quantities,
                        transactionTime, totalQuantity, totalBayar, starsEarned);
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return null;
            } finally {
                if (productArray != null) {
                    try { productArray.free(); } catch (SQLException ignored) { }
                }
                if (quantityArray != null) {
                    try { quantityArray.free(); } catch (SQLException ignored) { }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

}
