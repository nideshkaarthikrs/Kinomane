package edu.sst.filmfestivalsubmissionportal.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Routes for film entries (listings). Every method answers 501 until the service and DTOs are added;
 * request bodies and response types will be added then.
 */
@RestController
@RequestMapping("/api/listings")
public class FilmEntryController {

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public void create() {
		throw notImplemented();
	}

	@GetMapping
	public void findAll() {
		throw notImplemented();
	}

	@GetMapping("/{id}")
	public void findById(@PathVariable Long id) {
		throw notImplemented();
	}

	@PutMapping("/{id}")
	public void replace(@PathVariable Long id) {
		throw notImplemented();
	}

	@PatchMapping("/{id}")
	public void patch(@PathVariable Long id) {
		throw notImplemented();
	}

	@GetMapping("/search")
	public void searchByTag(@RequestParam String tag) {
		throw notImplemented();
	}

	@GetMapping("/by-owner/{ownerId}")
	public void findByOwnerId(@PathVariable Long ownerId) {
		throw notImplemented();
	}

	private static ResponseStatusException notImplemented() {
		return new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED);
	}
}
