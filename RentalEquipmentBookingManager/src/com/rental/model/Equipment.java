package com.rental.model;

public class Equipment {
	public enum Condition { GOOD, FAIR, UNDER_REPAIR, DAMAGED }

	private int id;
	private String name;
	private double dailyCharge;
	private int totalQuantity;
	private Condition condition;

	public Equipment(int id, String name, double dailyCharge, int totalQuantity, Condition condition) {
		this.id = id;
		this.name = name;
		this.dailyCharge = dailyCharge;
		this.totalQuantity = totalQuantity;
		this.condition = condition;
	}

	public int getId() { return id; }
	public void setId(int id) { this.id = id; }
	public String getName() { return name; }
	public double getDailyCharge() { return dailyCharge; }
	public void setDailyCharge(double dailyCharge) { this.dailyCharge = dailyCharge; }
	public int getTotalQuantity() { return totalQuantity; }
	public void setTotalQuantity(int totalQuantity) { this.totalQuantity = totalQuantity; }
	public Condition getCondition() { return condition; }
	public void setCondition(Condition condition) { this.condition = condition; }

	@Override
	public String toString() {
		return String.format("[%d] %-18s Rs.%8.2f/day  Qty: %-3d Condition: %s",
				id, name, dailyCharge, totalQuantity, condition);
	}
}
