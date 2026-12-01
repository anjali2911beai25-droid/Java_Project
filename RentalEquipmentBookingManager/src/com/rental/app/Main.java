package com.rental.app;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import com.rental.dao.CustomerDAO;
import com.rental.dao.EquipmentDAO;
import com.rental.model.Customer;
import com.rental.model.Equipment.Condition;
import com.rental.model.Rental;
import com.rental.service.RentalService;
import com.rental.service.ReportService;

public class Main {
	private static final Scanner sc = new Scanner(System.in);
	private static final RentalService service = new RentalService();
	private static final ReportService reports = new ReportService();
	private static final EquipmentDAO equipmentDAO = new EquipmentDAO();
	private static final CustomerDAO customerDAO = new CustomerDAO();

	public static void main(String[] args) {
		try {
			service.refreshCache();
		} catch (Exception e) {
			System.out.println("Cannot connect to the database: " + e.getMessage());
			System.out.println("Check DBConnection.java (user/password), the MySQL connector JAR, and that MySQL is running.");
			return;
		}
		int choice;
		do {
			printMenu();
			choice = readInt("Choose: ");
			try {
				handle(choice);
			} catch (Exception e) { // custom exceptions + SQLException all end up here
				System.out.println("ERROR: " + e.getMessage());
			}
		} while (choice != 0);
		System.out.println("Goodbye!");
	}

	private static void printMenu() {
		System.out.println("\n===== RENTAL EQUIPMENT BOOKING MANAGER =====");
		System.out.println(" 1. Add equipment          2. View equipment");
		System.out.println(" 3. Update charge/quantity 4. Update condition");
		System.out.println(" 5. Add customer           6. View customers");
		System.out.println(" 7. Book rental            8. Check availability");
		System.out.println(" 9. Record return         10. Active rentals");
		System.out.println("11. Overdue returns       12. Utilization report");
		System.out.println("13. Revenue report         0. Exit");
	}

	private static void handle(int choice) throws Exception {
		switch (choice) {
		case 1: {
			String name = readLine("Name: ");
			double charge = readDouble("Daily charge: ");
			int qty = readInt("Quantity: ");
			Condition cond = readCondition();
			System.out.println("Added with ID " + service.addEquipment(name, charge, qty, cond));
			break;
		}
		case 2:
			equipmentDAO.findAll().forEach(System.out::println);
			break;
		case 3: {
			int id = readInt("Equipment ID: ");
			double charge = readDouble("New daily charge: ");
			int qty = readInt("New total quantity: ");
			service.updateEquipment(id, charge, qty);
			System.out.println("Updated.");
			break;
		}
		case 4: {
			int id = readInt("Equipment ID: ");
			service.updateCondition(id, readCondition());
			System.out.println("Condition updated.");
			break;
		}
		case 5: {
			String name = readLine("Name: ");
			String phone = readLine("Phone: ");
			String email = readLine("Email: ");
			System.out.println("Customer added with ID " + customerDAO.add(new Customer(0, name, phone, email)));
			break;
		}
		case 6:
			customerDAO.findAll().forEach(System.out::println);
			break;
		case 7: {
			int cid = readInt("Customer ID: ");
			int eid = readInt("Equipment ID: ");
			int qty = readInt("Quantity: ");
			LocalDate start = readDate("Start date (yyyy-MM-dd): ");
			LocalDate due = readDate("Due date (yyyy-MM-dd): ");
			Rental r = service.bookRental(cid, eid, qty, start, due);
			System.out.println("Booked! Rental ID " + r.getId());
			break;
		}
		case 8: {
			int eid = readInt("Equipment ID: ");
			LocalDate s = readDate("From (yyyy-MM-dd): ");
			LocalDate e = readDate("To (yyyy-MM-dd): ");
			System.out.println("Available units: " + service.availableQuantity(eid, s, e));
			break;
		}
		case 9: {
			int id = readInt("Rental ID: ");
			LocalDate d = readDate("Return date (yyyy-MM-dd): ");
			Rental r = service.returnEquipment(id, d);
			System.out.printf("Returned. Charge: %.2f | Late penalty: %.2f | TOTAL: %.2f%n",
					r.getCharge(), r.getPenalty(), r.getCharge() + r.getPenalty());
			break;
		}
		case 10:
			printRentals(reports.activeRentals(), "No active rentals.");
			break;
		case 11:
			printRentals(reports.overdueReturns(), "No overdue returns.");
			break;
		case 12:
			System.out.println("Utilization (last " + ReportService.UTILIZATION_WINDOW_DAYS + " days):");
			reports.utilizationReport().forEach((k, v) -> System.out.printf("  %-18s %6.2f%%%n", k, v));
			break;
		case 13: {
			Map<String, Double> rev = reports.revenueReport();
			if (rev.isEmpty()) {
				System.out.println("No completed rentals yet.");
			} else {
				rev.forEach((k, v) -> System.out.printf("  %-18s Rs.%10.2f%n", k, v));
				System.out.printf("  %-18s Rs.%10.2f%n", "TOTAL",
						rev.values().stream().mapToDouble(Double::doubleValue).sum());
			}
			break;
		}
		case 0:
			break;
		default:
			System.out.println("Invalid option.");
		}
	}

	private static void printRentals(List<Rental> list, String emptyMsg) {
		if (list.isEmpty()) {
			System.out.println(emptyMsg);
		} else {
			list.forEach(System.out::println);
		}
	}

	// ---------- input helpers ----------
	private static String readLine(String p) {
		System.out.print(p);
		return sc.nextLine().trim();
	}

	private static int readInt(String p) {
		while (true) {
			try {
				return Integer.parseInt(readLine(p));
			} catch (NumberFormatException e) {
				System.out.println("Enter a whole number.");
			}
		}
	}

	private static double readDouble(String p) {
		while (true) {
			try {
				return Double.parseDouble(readLine(p));
			} catch (NumberFormatException e) {
				System.out.println("Enter a number.");
			}
		}
	}

	private static LocalDate readDate(String p) {
		while (true) {
			try {
				return LocalDate.parse(readLine(p));
			} catch (DateTimeParseException e) {
				System.out.println("Use format yyyy-MM-dd, e.g. 2026-12-01.");
			}
		}
	}

	private static Condition readCondition() {
		while (true) {
			try {
				return Condition.valueOf(readLine("Condition (GOOD/FAIR/UNDER_REPAIR/DAMAGED): ").toUpperCase());
			} catch (IllegalArgumentException e) {
				System.out.println("Invalid condition.");
			}
		}
	}
}
