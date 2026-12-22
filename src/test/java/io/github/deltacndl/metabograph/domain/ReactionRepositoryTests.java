package io.github.deltacndl.metabograph.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.neo4j.core.Neo4jClient;

import io.github.deltacndl.metabograph.TestcontainersConfiguration;

/**
 * Enregistre le jeu de données {@link GlycolysisFixture}, puis vérifie que le graphe relu
 * correspond au modèle.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class ReactionRepositoryTests {

	@Autowired
	private ReactionRepository reactions;

	@Autowired
	private MetaboliteRepository metabolites;

	@Autowired
	private Neo4jClient neo4j;

	@BeforeEach
	void setUp() {
		GlycolysisFixture.load(neo4j, reactions);
	}

	@Test
	void reloadsReactionWithParticipantsEnzymeAndPathway() {
		Reaction hexokinase = reactions.findById("R00299").orElseThrow();

		assertThat(hexokinase.isReversible()).isFalse();
		assertThat(hexokinase.getSubstrates()).extracting(p -> p.getMetabolite().getId())
			.containsExactlyInAnyOrder("C00031", "C00002");
		assertThat(hexokinase.getProducts()).extracting(p -> p.getMetabolite().getId())
			.containsExactlyInAnyOrder("C00092", "C00008");
		assertThat(hexokinase.getSubstrates()).allMatch(p -> p.getStoichiometry() == 1);
		assertThat(hexokinase.getEnzymes()).extracting(Enzyme::getEcNumber).containsExactly("2.7.1.1");
		assertThat(hexokinase.getPathways()).extracting(Pathway::getId).containsExactly("map00010");
	}

	@Test
	void sharedMetabolitesAreStoredOnce() {
		assertThat(metabolites.count()).isEqualTo(GlycolysisFixture.METABOLITE_COUNT);

		long g6pLinks = neo4j
			.query("MATCH (:Metabolite {id: 'C00092'})-[r:SUBSTRAT_DE|PRODUIT]-(:Reaction) RETURN count(r)")
			.fetchAs(Long.class)
			.one()
			.orElseThrow();
		// Produit par l'hexokinase, substrat de la PGI et de la G6PD : point de jonction entre les deux voies.
		assertThat(g6pLinks).isEqualTo(3);
	}

	@Test
	void findsReactionsOfPathwayFullyLoaded() {
		assertThat(reactions.findAllByPathwaysIdOrderByIdAsc("map00010"))
			.extracting(Reaction::getId)
			.containsExactly("R00299", "R00756", "R00771");
		assertThat(reactions.findAllByPathwaysIdOrderByIdAsc("map00010"))
			.allSatisfy(r -> assertThat(r.getEnzymes()).hasSize(1));
	}

	@Test
	void findsReactionsConsumingAndProducingMetabolite() {
		assertThat(reactions.findConsumingMetabolite("C00092")).containsExactly(
				new ReactionSummary("R00771", "Phosphoglucose isomérase", true),
				new ReactionSummary("R00835", "Glucose-6-phosphate déshydrogénase", false));
		assertThat(reactions.findProducingMetabolite("C00092"))
			.containsExactly(new ReactionSummary("R00299", "Hexokinase", false));
	}

}
