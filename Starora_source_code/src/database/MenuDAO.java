package database;

import model.Menu;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.*;

public class MenuDAO {
    public ObservableList<Menu> getAllMenu() {
        ObservableList<Menu> list = FXCollections.observableArrayList();
        String sql = "SELECT * FROM menu ORDER BY id ASC";
        try (Connection conn = PostgreSQLConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Menu(
                    rs.getInt("id"),
                    rs.getString("nama_item"),
                    rs.getString("kategori"),
                    rs.getDouble("harga"),
                    rs.getInt("star_cost")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insertMenu(Menu menu) {
        String sql = "INSERT INTO menu (nama_item, kategori, harga, star_cost) VALUES (?, ?, ?, ?)";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, menu.getNamaItem());
            pstmt.setString(2, menu.getKategori());
            pstmt.setDouble(3, menu.getHarga());
            pstmt.setInt(4, menu.getStarCost());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateMenu(Menu menu) {
        String sql = "UPDATE menu SET nama_item = ?, kategori = ?, harga = ?, star_cost = ? WHERE id = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, menu.getNamaItem());
            pstmt.setString(2, menu.getKategori());
            pstmt.setDouble(3, menu.getHarga());
            pstmt.setInt(4, menu.getStarCost());
            pstmt.setInt(5, menu.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteMenu(int id) {
        String sql = "DELETE FROM menu WHERE id = ?";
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