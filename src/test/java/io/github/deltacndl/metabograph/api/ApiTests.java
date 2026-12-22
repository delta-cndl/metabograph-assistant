package io.github.deltacndl.metabograph.api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import io.github.deltacndl.metabograph.TestcontainersConfiguration;
import io.github.deltacndl.metabograph.domain.GlycolysisFixture;
import io.github.deltacndl.metabograph.domain.ReactionRepository;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class ApiTests {

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private Neo4jClient neo4j;

	@Autowired
	private ReactionRepository reactions;

	@BeforeEach
	void setUp() {
		GlycolysisFixture.load(neo4j, reactions);
	}

	@Test
	void getReaction() {
		var json = assertThat(mvc.get().uri("/reactions/{id}", "R00299")).hasStatusOk().bodyJson();

		json.extractingPath("$.name").isEqualTo("Hexokinase");
		json.extractingPath("$.reversible").isEqualTo(false);
		json.extractingPath("$.substrates[*].metaboliteId").asArray().containsExactly("C00002", "C00031");
		json.extractingPath("$.substrates[0].stoichiometry").isEqualTo(1.0);
		json.extractingPath("$.products[*].metaboliteId").asArray().containsExactly("C00008", "C00092");
		json.extractingPath("$.enzymes[0].ecNumber").isEqualTo("2.7.1.1");
		json.extractingPath("$.pathways[0].id").isEqualTo("map00010");
	}

	@Test
	void getUnknownReactionReturns404() {
		assertThat(mvc.get().uri("/reactions/{id}", "R99999")).hasStatus(HttpStatus.NOT_FOUND);
	}

	@Test
	void getMetaboliteWithConsumingAndProducingReactions() {
		var json = assertThat(mvc.get().uri("/metabolites/{id}", "C00092")).hasStatusOk().bodyJson();

		json.extractingPath("$.name").isEqualTo("D-Glucose 6-phosphate");
		json.extractingPath("$.formula").isEqualTo("C6H13O9P");
		json.extractingPath("$.consumedBy[*].id").asArray().containsExactly("R00771", "R00835");
		json.extractingPath("$.consumedBy[0].reversible").isEqualTo(true);
		json.extractingPath("$.producedBy[*].id").asArray().containsExactly("R00299");
	}

	@Test
	void getUnknownMetaboliteReturns404() {
		assertThat(mvc.get().uri("/metabolites/{id}", "C99999")).hasStatus(HttpStatus.NOT_FOUND);
	}

	@Test
	void getReactionsOfPathway() {
		var json = assertThat(mvc.get().uri("/pathways/{id}/reactions", "map00010")).hasStatusOk().bodyJson();

		json.extractingPath("$[*].id").asArray().containsExactly("R00299", "R00756", "R00771");
		json.extractingPath("$[2].substrates[0].metaboliteId").isEqualTo("C00092");
	}

	@Test
	void getReactionsOfUnknownPathwayReturns404() {
		assertThat(mvc.get().uri("/pathways/{id}/reactions", "map99999")).hasStatus(HttpStatus.NOT_FOUND);
	}

}
