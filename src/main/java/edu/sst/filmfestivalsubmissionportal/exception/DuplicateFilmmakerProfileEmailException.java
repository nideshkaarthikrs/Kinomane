package edu.sst.filmfestivalsubmissionportal.exception;

public class DuplicateFilmmakerProfileEmailException extends RuntimeException {

	public DuplicateFilmmakerProfileEmailException() {
		super("Email is already in use");
	}
}
