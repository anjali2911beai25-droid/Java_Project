package com.rental.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

import com.rental.dao.CustomerDAO;
import com.rental.dao.EquipmentDAO;
import com.rental.dao.RentalDAO;
import com.rental.exception.EquipmentNotFoundException;
import com.rental.exception.EquipmentUnavailableException;
import com.rental.exception.InvalidBookingException;
import com.rental.exception.RentalNotFoundException;
import com.rental.model.Equipment;
import com.rental.model.Equipment.Condition;
import com.rental.model.Rental;
import com.rental.model.Rental.Status;

public class RentalService {

	/** Predefined late penalty: every late day is billed at 150% of the normal daily rate. */
	public static final double LATE_PENALTY_MULTIPLIER = 1.5;

	private final EquipmentDAO equipmentDAO = new EquipmentDAO();
	private final CustomerDAO customerDAO = new CustomerDAO();
	private final RentalDAO rentalDAO = new RentalDAO();

	// HashMap cache: equipmentId -> Equipment
	private final Map<Integer, Equipment> equipmentCache = new HashMap<>();

	public void refreshCache() throws SQLException {
		equipmentCache.clear();
		for (Equipment e : equipmentDAO.findAll()) {
			equipmentCache.put(e.getId(), e);
		}
	}

	public Equipment getEquipment(int id) throws SQLException, EquipmentNotFoundException {
		Equipment e = equipmentCache.get(id);
		if (e == null) {
			e = equipmentDAO.findById(id);
			if (e == null) {
				throw new EquipmentNotFoundException("No equipment found with ID " + id);
			}
			equipmentCache.put(id, e);
		}
		return e;
	}

	public int addEquipment(String name, double dailyCharge, int qty, Condition condition)
			throws SQLException, InvalidBookingException {
		if (name == null || name.trim().isEmpty() || dailyCharge <= 0 || qty <= 0) {
			throw new InvalidBookingException("Name, positive daily charge and positive quantity are required.");
		}
		Equipment e = new Equipment(0, name.trim(), dailyCharge, qty, condition);
		e.setId(equipmentDAO.add(e));
		equipmentCache.put(e.getId(), e);
		return e.getId();
	}

	public void updateEquipment(int id, double dailyCharge, int qty)
			throws SQLException, EquipmentNotFoundException, InvalidBookingException {
		getEquipment(id);
		if (dailyCharge <= 0 || qty <= 0) {
			throw new InvalidBookingException("Charge and quantity must be positive.");
		}
		equipmentDAO.updateDetails(id, dailyCharge, qty);
		equipmentCache.remove(id);
	}

	public void updateCondition(int id, Condition condition) throws SQLException, EquipmentNotFoundException {
		getEquipment(id);
		equipmentDAO.updateCondition(id, condition);
		equipmentCache.remove(id);
	}

	/** Units free for the whole period [start, end] after removing overlapping active rentals. */
	public int availableQuantity(int equipmentId, LocalDate start, LocalDate end)
			throws SQLException, EquipmentNotFoundException {
		Equipment eq = getEquipment(equipmentId);
		LocalDate today = LocalDate.now();
		int booked = rentalDAO.findActiveByEquipment(equipmentId).stream()
				.filter(r -> {
					// an overdue, not-yet-returned rental still occupies the stock until today
					LocalDate effectiveEnd = r.getDueDate().isBefore(today) ? today : r.getDueDate();
					return !r.getStartDate().isAfter(end) && !effectiveEnd.isBefore(start);
				})
				.mapToInt(Rental::getQuantity).sum();
		return eq.getTotalQuantity() - booked;
	}

	public Rental bookRental(int customerId, int equipmentId, int qty, LocalDate start, LocalDate due)
			throws SQLException, InvalidBookingException, EquipmentNotFoundException, EquipmentUnavailableException {
		if (start == null || due == null) {
			throw new InvalidBookingException("Start and due dates are required.");
		}
		if (due.isBefore(start)) {
			throw new InvalidBookingException("Due date cannot be before the start date.");
		}
		if (start.isBefore(LocalDate.now())) {
			throw new InvalidBookingException("Start date cannot be in the past.");
		}
		if (qty <= 0) {
			throw new InvalidBookingException("Quantity must be at least 1.");
		}
		if (customerDAO.findById(customerId) == null) {
			throw new InvalidBookingException("No customer found with ID " + customerId);
		}
		Equipment eq = getEquipment(equipmentId);
		if (eq.getCondition() == Condition.UNDER_REPAIR || eq.getCondition() == Condition.DAMAGED) {
			throw new EquipmentUnavailableException(eq.getName() + " is " + eq.getCondition() + " and cannot be rented.");
		}
		int available = availableQuantity(equipmentId, start, due);
		if (qty > available) {
			throw new EquipmentUnavailableException("Only " + Math.max(available, 0) + " unit(s) of " + eq.getName()
					+ " free between " + start + " and " + due + ".");
		}
		Rental r = new Rental(0, customerId, equipmentId, qty, start, due, null, Status.ACTIVE, 0, 0);
		r.setId(rentalDAO.insert(r));
		return r;
	}

	public Rental returnEquipment(int rentalId, LocalDate returnDate)
			throws SQLException, RentalNotFoundException, InvalidBookingException, EquipmentNotFoundException {
		Rental r = rentalDAO.findById(rentalId);
		if (r == null) {
			throw new RentalNotFoundException("No rental found with ID " + rentalId);
		}
		if (r.getStatus() == Status.RETURNED) {
			throw new InvalidBookingException("Rental #" + rentalId + " is already returned.");
		}
		if (returnDate.isBefore(r.getStartDate())) {
			throw new InvalidBookingException("Return date cannot be before the start date.");
		}
		Equipment eq = getEquipment(r.getEquipmentId());
		double dailyForAllUnits = eq.getDailyCharge() * r.getQuantity();
		long plannedDays = ChronoUnit.DAYS.between(r.getStartDate(), r.getDueDate()) + 1;
		long lateDays = Math.max(0, ChronoUnit.DAYS.between(r.getDueDate(), returnDate));

		double charge = dailyForAllUnits * plannedDays;
		double penalty = dailyForAllUnits * lateDays * LATE_PENALTY_MULTIPLIER;

		rentalDAO.recordReturn(rentalId, returnDate, charge, penalty);
		r.setReturnDate(returnDate);
		r.setStatus(Status.RETURNED);
		r.setCharge(charge);
		r.setPenalty(penalty);
		return r;
	}
}
