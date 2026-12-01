package com.rental.exception;

public class EquipmentNotFoundException extends Exception {
	private static final long serialVersionUID = 1L;

	public EquipmentNotFoundException(String message) {
		super(message);
	}
}
