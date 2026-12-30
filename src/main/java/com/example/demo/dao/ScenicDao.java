package com.example.demo.dao;

import com.example.demo.entity.ScenicSpot;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class ScenicDao {

    private final DataSource dataSource;

    public ScenicDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<ScenicSpot> findAll() {
        String sql = "select id, name, city, price, stock from scenic_spot order by id";
        List<ScenicSpot> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询景点列表失败", e);
        }
        return list;
    }

    public ScenicSpot findById(Long id) {
        String sql = "select id, name, city, price, stock from scenic_spot where id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("按 ID 查询景点失败: " + id, e);
        }
    }

    private ScenicSpot mapRow(ResultSet rs) throws SQLException {
        ScenicSpot spot = new ScenicSpot();
        spot.setId(rs.getLong("id"));
        spot.setName(rs.getString("name"));
        spot.setCity(rs.getString("city"));
        BigDecimal price = rs.getBigDecimal("price");
        spot.setPrice(price);
        spot.setStock(rs.getInt("stock"));
        return spot;
    }
}
