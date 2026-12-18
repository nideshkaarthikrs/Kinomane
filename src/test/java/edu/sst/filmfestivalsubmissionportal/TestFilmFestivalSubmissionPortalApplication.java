package edu.sst.filmfestivalsubmissionportal;

import org.springframework.boot.SpringApplication;

public class TestFilmFestivalSubmissionPortalApplication {

	public static void main(String[] args) {
		SpringApplication.from(FilmFestivalSubmissionPortalApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
