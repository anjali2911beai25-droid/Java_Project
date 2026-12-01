package com.rental.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.rental.model.Rental;
import com.rental.model.Rental.Status;
import com.rental.util.DBConnection;

public class RentalDAO {

	public int insert(Rental r) throws SQLException {
		String sql = "INSERT INTO rental(customer_id, equipment_id, quantity, start_date, due_date, status) "
				+ "VALUES (?,?,?,?,?,'ACTIVE')";
		try (Connection c = DBConnection.getConnection();
				PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			ps.setInt(1, r.getCustomerId());
			ps.setInt(2, r.getEquipmentId());
			ps.setInt(3, r.getQuantity());
			ps.setDate(4, Date.valueOf(r.getStartDate()));
			ps.setDate(5, Date.valueOf(r.getDueDate()));
			ps.executeUpdate();
			try (ResultSet rs = ps.getGeneratedKeys()) {
				if (rs.next()) {
					return rs.getInt(1);
				}
			}
		}
		return -1;
	}

	public Rental findById(int id) throws SQLException {
		String sql = "SELECT * FROM rental WHERE rental_id = ?";
		try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? map(rs) : null;
			}
		}
	}

	public List<Rental> findAll() throws SQLException {
		return query("SELECT * FROM rental ORDER BY rental_id", null);
	}

	public List<Rental> findActiveByEquipment(int equipmentId) throws SQLException {
		return query("SELECT * FROM rental WHERE equipment_id = ? AND status = 'ACTIVE'", equipmentId);
	}

	public void recordReturn(int rentalId, LocalDate returnDate, double charge, double penalty) throws SQLException {
		String sql = "UPDATE rental SET return_date = ?, status = 'RETURNED', rental_charge = ?, late_penalty = ? "
				+ "WHERE rental_id = ?";
		try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setDate(1, Date.valueOf(returnDate));
			ps.setDouble(2, charge);
			ps.setDouble(3, penalty);
			ps.setInt(4, rentalId);
			ps.executeUpdate();
		}
	}

	private List<Rental> query(String sql, Integer param) throws SQLException {
		List<Rental> list = new ArrayList<>();
		try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
			if (param != null) {
				ps.setInt(1, param);
			}
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					list.add(map(rs));
				}
			}
		}
		return list;
	}

	private Rental map(ResultSet rs) throws SQLException {
		Date ret = rs.getDate("return_date");
		return new Rental(rs.getInt("rental_id"), rs.getInt("customer_id"), rs.getInt("equipment_id"),
				rs.getInt("quantity"), rs.getDate("start_date").toLocalDate(), rs.getDate("due_date").toLocalDate(),
				ret == null ? null : ret.toLocalDate(), Status.valueOf(rs.getString("status")),
				rs.getDouble("rental_charge"), rs.getDouble("late_penalty"));
	}
}
