package accountfinder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;
import java.util.List;
import java.util.regex.Pattern;

import com.team.accountfinder.controller.AccountApiController;
import com.team.accountfinder.model.Account;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class QaAccountFinderWebApplicationTests {

	@Autowired
	private AccountApiController accountApiController;

	@Test
	void contextLoads() {
	}

	@Test
	void mobilityOnlyRequestFiltersCombinedServices() throws Exception {
		List<Account> mobilityResults = search(null);
		List<Account> mobilityOnlyResults =
				search("MOBILITY_ONLY");

		assertTrue(mobilityOnlyResults.size() < mobilityResults.size());
		assertFalse(mobilityOnlyResults.isEmpty());

		assertTrue(mobilityOnlyResults.stream().allMatch(account -> {
			String services = (
					account.getServices()
							+ " "
							+ account.getServiceCategory()
			).toLowerCase(Locale.ROOT);

			return (hasToken(services, "mdn")
					|| hasToken(services, "mobility")
					|| hasToken(services, "mobile"))
					&& !hasToken(services, "int")
					&& !hasToken(services, "internet")
					&& !hasToken(services, "tv")
					&& !hasToken(services, "television")
					&& !hasToken(services, "tel")
					&& !hasToken(services, "phone");
		}));
	}

	private List<Account> search(String serviceMode) {

		return accountApiController.searchAccounts(
				null,
				null,
				null,
				null,
				null,
				null,
				null,
				null,
				null,
				serviceMode,
				List.of("MOBILITY")
		);
	}

	private boolean hasToken(
			String services,
			String token) {

		return Pattern.compile(
				"(^|[\\s,/|;+])"
						+ Pattern.quote(token)
						+ "($|[\\s,/|;+])"
		).matcher(services).find();
	}
}
