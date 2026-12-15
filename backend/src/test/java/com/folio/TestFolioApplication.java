package com.folio;

import org.springframework.boot.SpringApplication;

public class TestFolioApplication {

	public static void main(String[] args) {
		SpringApplication.from(FolioApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
