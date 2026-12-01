package com.rental.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.rental.model.Customer;
import com.rental.util.DBConnection;

public class CustomerDAO {

	public int add(Customer cu) throws SQLException {
		String sql = "INSERT INTO customer(name, phone, email) VALUES (?,?,?)";
		try (Connection c = DBConnection.getConnection();
				PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, cu.getName());
			ps.setString(2, cu.getPhone());
			ps.setString(3, cu.getEmail());
			ps.executeUpdate();
			try (ResultSet rs = ps.getGeneratedKeys()) {
				if (rs.next()) {
					return rs.getInt(1);
				}
			}
		}
		return -1;
	}

	public Customer findById(int id) throws SQLException {
		String sql = "SELECT * FROM customer WHERE customer_id = ?";
		try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? map(rs) : null;
			}
		}
	}

	public List<Customer> findAll() throws SQLException {
		List<Customer> list = new ArrayList<>();
		try (Connection c = DBConnection.getConnection();
				PreparedStatement ps = c.prepareStatement("SELECT * FROM customer ORDER BY customer_id");
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				list.add(map(rs));
			}
		}
		return list;
	}

	private Customer map(ResultSet rs) throws SQLException {
		return new Customer(rs.getInt("customer_id"), rs.getString("name"), rs.getString("phone"),
				rs.getString("email"));
	}
}
