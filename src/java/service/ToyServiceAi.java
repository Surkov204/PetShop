package service;

import model.Toy;
import utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ToyServiceAi {

    private static final String TOY_TABLE = "Toy";
    private static final String CATEGORY_TABLE = "ToyCategory";
    private static final String REVIEW_TABLE = "Review";

    private static final String TOY_ID = "toy_id";
    private static final String NAME = "name";
    private static final String PRICE = "price";
    private static final String CATEGORY_ID = "category_id";
    private static final String STOCK_QUANTITY = "stock_quantity";
    private static final String DESCRIPTION = "description";
    private static final String RATING = "rating";

    public boolean testConnection() {
        try (Connection conn = DBConnection.getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Lỗi kết nối: " + e.getMessage());
            return false;
        }
    }

    public List<Toy> getCheapestDogToys(int limit) throws SQLException {
        String sql = "SELECT TOP " + limit + " * FROM " + TOY_TABLE + " t " +
                     "JOIN " + CATEGORY_TABLE + " c ON t." + CATEGORY_ID + " = c." + CATEGORY_ID + " " +
                     "WHERE c." + NAME + " = N'Đồ chơi cho chó' ORDER BY t." + PRICE + " ASC";
        return executeToyQuery(sql);
    }

    public List<Toy> getPremiumDogToys(int limit) throws SQLException {
        String sql = "SELECT TOP " + limit + " * FROM " + TOY_TABLE + " t " +
                     "JOIN " + CATEGORY_TABLE + " c ON t." + CATEGORY_ID + " = c." + CATEGORY_ID + " " +
                     "WHERE c." + NAME + " = N'Đồ chơi cho chó' ORDER BY t." + PRICE + " DESC";
        return executeToyQuery(sql);
    }

    public List<Toy> getMediumPriceDogToys(int limit) throws SQLException {
        String sql = "SELECT TOP " + limit + " * FROM " + TOY_TABLE + " t " +
                     "JOIN " + CATEGORY_TABLE + " c ON t." + CATEGORY_ID + " = c." + CATEGORY_ID + " " +
                     "WHERE c." + NAME + " = N'Đồ chơi cho chó' AND t." + PRICE + " BETWEEN 10 AND 500 ORDER BY t." + PRICE + " ASC";
        return executeToyQuery(sql);
    }

    public List<Toy> getRandomToys(int limit) throws SQLException {
        String sql = "SELECT TOP " + limit + " * FROM " + TOY_TABLE + " ORDER BY NEWID()";
        return executeToyQuery(sql);
    }

    public List<Toy> getPopularDogToys(int limit) throws SQLException {
        String sql =
            "SELECT TOP " + limit + " t.* " +
            "FROM " + TOY_TABLE + " t " +
            "JOIN " + CATEGORY_TABLE + " c ON t." + CATEGORY_ID + " = c." + CATEGORY_ID + " " +
            "WHERE c." + NAME + " IN (N'Đồ chơi nhai', N'Đồ chơi bông', " +
            "                         N'Đồ chơi tương tác', N'Đồ chơi huấn luyện') " +
            "ORDER BY NEWID()";
        return executeToyQuery(sql);
    }

    public List<Toy> getDiscountedDogToys(int limit) throws SQLException {
        String sql = "SELECT TOP " + limit + " * FROM " + TOY_TABLE + " t " +
                     "JOIN " + CATEGORY_TABLE + " c ON t." + CATEGORY_ID + " = c." + CATEGORY_ID + " " +
                     "WHERE c." + NAME + " = N'Đồ chơi cho chó' ORDER BY NEWID()";
        return executeToyQuery(sql);
    }

    public List<Toy> getTopRatedToys(int limit) throws SQLException {
        String sql = "SELECT TOP " + limit + " t.*, AVG(CAST(r.rating AS FLOAT)) AS avg_rating " +
                     "FROM Toy t LEFT JOIN Review r ON t.toy_id = r.toy_id " +
                     "GROUP BY t.toy_id, t.name, t.price, t.category_id, t.stock_quantity, t.supplier_id, t.description, t.admin_id " +
                     "ORDER BY avg_rating DESC";
        return executeToyQuery(sql);
    }

    public List<Toy> getNewArrivalDogToys(int limit) throws SQLException {
        String sql = "SELECT TOP " + limit + " * FROM " + TOY_TABLE + " t " +
                     "JOIN " + CATEGORY_TABLE + " c ON t.category_id = c.category_id " +
                     "WHERE c.name = N'Đồ chơi cho chó' ORDER BY t.toy_id DESC";
        return executeToyQuery(sql);
    }

    public List<Toy> getRandomDogToys(int limit) throws SQLException {
        String sql = "SELECT TOP " + limit + " * FROM " + TOY_TABLE + " t " +
                     "JOIN " + CATEGORY_TABLE + " c ON t." + CATEGORY_ID + " = c." + CATEGORY_ID + " " +
                     "WHERE c." + NAME + " = N'Đồ chơi cho chó' " +
                     "ORDER BY NEWID()";
        return executeToyQuery(sql);
    }

    public List<Toy> getSafeDogToys(int limit) throws SQLException {
        String sql = "SELECT TOP " + limit + " * FROM " + TOY_TABLE + " WHERE description IS NOT NULL ORDER BY price ASC";
        return executeToyQuery(sql);
    }

    public List<String> getToyCategories() throws SQLException {
        String sql = "SELECT DISTINCT name FROM ToyCategory ORDER BY name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<String> categories = new ArrayList<>();
            while (rs.next()) {
                categories.add(rs.getString("name"));
            }
            return categories;
        }
    }

    public List<String> getPopularBrands() throws SQLException {
        String sql = "SELECT DISTINCT name FROM " + TOY_TABLE + " ORDER BY name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<String> brands = new ArrayList<>();
            while (rs.next()) {
                brands.add(rs.getString("name"));
            }
            return brands;
        }
    }

    public List<Toy> getToysByCategoryId(int categoryId) throws SQLException {
        String sql = "SELECT * FROM " + TOY_TABLE + " WHERE category_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Toy> toys = new ArrayList<>();
                while (rs.next()) {
                    Toy toy = new Toy();
                    toy.setToyId(rs.getInt(TOY_ID));
                    toy.setName(rs.getString(NAME));
                    toy.setPrice(rs.getDouble(PRICE));
                    toy.setCategoryId(rs.getInt(CATEGORY_ID));
                    toy.setStockQuantity(rs.getInt(STOCK_QUANTITY));
                    toy.setDescription(rs.getString(DESCRIPTION));
                    toys.add(toy);
                }
                return toys;
            }
        }
    }

    public List<Toy> getAllToys() throws SQLException {
        String sql = "SELECT * FROM " + TOY_TABLE;
        return executeToyQuery(sql);
    }

    private List<Toy> executeToyQuery(String sql) throws SQLException {
        System.out.println("[SQL] " + sql);  
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Toy> toys = new ArrayList<>();
            while (rs.next()) {
                Toy toy = new Toy();
                toy.setToyId(rs.getInt(TOY_ID));
                toy.setName(rs.getString(NAME));
                toy.setPrice(rs.getDouble(PRICE));
                toy.setCategoryId(rs.getInt(CATEGORY_ID));
                toy.setStockQuantity(rs.getInt(STOCK_QUANTITY));
                toy.setDescription(rs.getString(DESCRIPTION));
                toys.add(toy);
            }
            return toys;
        }
    }

    public double getRating(int toyId) throws SQLException {
        String sql = "SELECT AVG(CAST(" + RATING + " AS FLOAT)) FROM " + REVIEW_TABLE +
                     " WHERE " + TOY_ID + " = ? GROUP BY " + TOY_ID;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, toyId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0.0;
            }
        }
    }

    public List<Toy> searchToysByDescription(String keyword) throws SQLException {
        // Tìm kiếm trong cả name và description
        String sql = "SELECT * FROM " + TOY_TABLE + " WHERE " + NAME + " LIKE ? OR " + DESCRIPTION + " LIKE ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                List<Toy> toys = new ArrayList<>();
                while (rs.next()) {
                    Toy toy = new Toy();
                    toy.setToyId(rs.getInt(TOY_ID));
                    toy.setName(rs.getString(NAME));
                    toy.setPrice(rs.getDouble(PRICE));
                    toy.setCategoryId(rs.getInt(CATEGORY_ID));
                    toy.setStockQuantity(rs.getInt(STOCK_QUANTITY));
                    toy.setDescription(rs.getString(DESCRIPTION));
                    toys.add(toy);
                }
                System.out.println("[ToyServiceAi] searchToysByDescription for '" + keyword + "' found " + toys.size() + " toys");
                return toys;
            }
        }
    }


}