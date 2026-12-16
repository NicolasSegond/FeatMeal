package com.fitmeal.user;

import com.fitmeal.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

@IntegrationTest
class CurrentUserServiceIntegrationTests {

	@Autowired
	private CurrentUserService currentUserService;

	@Test
	void renvoieLUtilisateurDemo() {
		assertThat(currentUserService.getCurrentUser().getEmail()).isEqualTo("demo@fitmeal.local");
	}

}
