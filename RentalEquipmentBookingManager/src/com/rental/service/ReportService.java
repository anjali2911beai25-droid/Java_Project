package com.rental.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.rental.dao.EquipmentDAO;
import com.rental.dao.RentalDAO;
import com.rental.model.Equipment;
import com.rental.model.Rental;
import com.rental.model.Rental.Status;

public class ReportService {
	public static final int UTILIZATION_WINDOW_DAYS = 30;

	private final RentalDAO rentalDAO = new RentalDAO();
	private final EquipmentDAO equipmentDAO = new EquipmentDAO();

	public List<Rental> activeRentals() throws SQLException {
		return rentalDAO.findAll().stream()
				.filter(r -> r.getStatus() == Status.ACTIVE)
				.collect(Collectors.toList());
	}

	public List<Rental> overdueReturns() throws SQLException {
		LocalDate today = LocalDate.now();
		return rentalDAO.findAll().stream()
				.filter(r -> r.getStatus() == Status.ACTIVE && r.getDueDate().isBefore(today))
				.collect(Collectors.toList());
	}

	/** Equipment name -> % of unit-days rented over the last 30 days. */
	public Map<String, Double> utilizationReport() throws SQLException {
		LocalDate to = LocalDate.now();
		LocalDate from = to.minusDays(UTILIZATION_WINDOW_DAYS - 1);
		List<Rental> rentals = rentalDAO.findAll();
		Map<String, Double> result = new LinkedHashMap<>();
		for (Equipment e : equipmentDAO.findAll()) {
			long unitDays = rentals.stream()
					.filter(r -> r.getEquipmentId() == e.getId())
					.mapToLong(r -> unitDaysInWindow(r, from, to))
					.sum();
			double pct = unitDays * 100.0 / ((double) e.getTotalQuantity() * UTILIZATION_WINDOW_DAYS);
			result.put(e.getName(), Math.min(pct, 100.0));
		}
		return result;
	}

	private long unitDaysInWindow(Rental r, LocalDate from, LocalDate to) {
		LocalDate end = r.getStatus() == Status.RETURNED ? r.getReturnDate() : r.getDueDate();
		LocalDate s = r.getStartDate().isAfter(from) ? r.getStartDate() : from;
		LocalDate e = end.isBefore(to) ? end : to;
		if (e.isBefore(s)) {
			return 0;
		}
		return (ChronoUnit.DAYS.between(s, e) + 1) * r.getQuantity();
	}

	/** Equipment name -> revenue (rental charge + late penalties) from returned rentals. */
	public Map<String, Double> revenueReport() throws SQLException {
		Map<Integer, String> names = new HashMap<>();
		for (Equipment e : equipmentDAO.findAll()) {
			names.put(e.getId(), e.getName());
		}
		return rentalDAO.findAll().stream()
				.filter(r -> r.getStatus() == Status.RETURNED)
				.collect(Collectors.groupingBy(r -> names.get(r.getEquipmentId()),
						LinkedHashMap::new,
						Collectors.summingDouble(r -> r.getCharge() + r.getPenalty())));
	}
}
