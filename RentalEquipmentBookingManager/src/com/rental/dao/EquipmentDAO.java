package com.rental.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.rental.model.Equipment;
import com.rental.model.Equipment.Condition;
import com.rental.util.DBConnection;

public class EquipmentDAO {

	public int add(Equipment e) throws SQLException {
		String sql = "INSERT INTO equipment(name, daily_charge, total_quantity, equipment_condition) VALUES (?,?,?,?)";
		try (Connection c = DBConnection.getConnection();
				PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, e.getName());
			ps.setDouble(2, e.getDailyCharge());
			ps.setInt(3, e.getTotalQuantity());
			ps.setString(4, e.getCondition().name());
			ps.executeUpdate();
			try (ResultSet rs = ps.getGeneratedKeys()) {
				if (rs.next()) {
					return rs.getInt(1);
				}
			}
		}
		return -1;
	}

	public List<Equipment> findAll() throws SQLException {
		List<Equipment> list = new ArrayList<>();
		String sql = "SELECT * FROM equipment ORDER BY equipment_id";
		try (Connection c = DBConnection.getConnection();
				PreparedStatement ps = c.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				list.add(map(rs));
			}
		}
		return list;
	}

	public Equipment findById(int id) throws SQLException {
		String sql = "SELECT * FROM equipment WHERE equipment_id = ?";
		try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? map(rs) : null;
			}
		}
	}

	public void updateDetails(int id, double dailyCharge, int quantity) throws SQLException {
		String sql = "UPDATE equipment SET daily_charge = ?, total_quantity = ? WHERE equipment_id = ?";
		try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setDouble(1, dailyCharge);
			ps.setInt(2, quantity);
			ps.setInt(3, id);
			ps.executeUpdate();
		}
	}

	public void updateCondition(int id, Condition condition) throws SQLException {
		String sql = "UPDATE equipment SET equipment_condition = ? WHERE equipment_id = ?";
		try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setString(1, condition.name());
			ps.setInt(2, id);
			ps.executeUpdate();
		}
	}

	private Equipment map(ResultSet rs) throws SQLException {
		return new Equipment(rs.getInt("equipment_id"), rs.getString("name"), rs.getDouble("daily_charge"),
				rs.getInt("total_quantity"), Condition.valueOf(rs.getString("equipment_condition")));
	}
}
