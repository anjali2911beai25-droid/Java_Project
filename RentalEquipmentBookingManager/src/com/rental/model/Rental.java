package com.rental.model;

import java.time.LocalDate;

public class Rental {
	public enum Status { ACTIVE, RETURNED }

	private int id;
	private int customerId;
	private int equipmentId;
	private int quantity;
	private LocalDate startDate;
	private LocalDate dueDate;
	private LocalDate returnDate;
	private Status status;
	private double charge;
	private double penalty;

	public Rental(int id, int customerId, int equipmentId, int quantity, LocalDate startDate,
			LocalDate dueDate, LocalDate returnDate, Status status, double charge, double penalty) {
		this.id = id;
		this.customerId = customerId;
		this.equipmentId = equipmentId;
		this.quantity = quantity;
		this.startDate = startDate;
		this.dueDate = dueDate;
		this.returnDate = returnDate;
		this.status = status;
		this.charge = charge;
		this.penalty = penalty;
	}

	public int getId() { return id; }
	public void setId(int id) { this.id = id; }
	public int getCustomerId() { return customerId; }
	public int getEquipmentId() { return equipmentId; }
	public int getQuantity() { return quantity; }
	public LocalDate getStartDate() { return startDate; }
	public LocalDate getDueDate() { return dueDate; }
	public LocalDate getReturnDate() { return returnDate; }
	public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
	public Status getStatus() { return status; }
	public void setStatus(Status status) { this.status = status; }
	public double getCharge() { return charge; }
	public void setCharge(double charge) { this.charge = charge; }
	public double getPenalty() { return penalty; }
	public void setPenalty(double penalty) { this.penalty = penalty; }

	@Override
	public String toString() {
		return String.format("Rental #%d | Cust %d | Equip %d x%d | %s -> %s | Returned: %s | %s | Charge: %.2f | Penalty: %.2f",
				id, customerId, equipmentId, quantity, startDate, dueDate,
				returnDate == null ? "-" : returnDate.toString(), status, charge, penalty);
	}
}
