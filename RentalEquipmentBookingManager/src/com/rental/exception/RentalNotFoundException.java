package com.rental.exception;

public class RentalNotFoundException extends Exception {
	private static final long serialVersionUID = 1L;

	public RentalNotFoundException(String message) {
		super(message);
	}
}
