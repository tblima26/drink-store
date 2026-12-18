package com.thiago.drink_store;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Testcontainers;

/** Sobe a aplicação inteira com um MongoDB do Testcontainers. Pulado se o Docker não estiver rodando. */
@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
class DrinkStoreApplicationTests {

	@Test
	void contextLoads() {
	}

}
