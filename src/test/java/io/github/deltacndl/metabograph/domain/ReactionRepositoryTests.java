package io.github.deltacndl.metabograph.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.neo4j.core.Neo4jClient;

import io.github.deltacndl.metabograph.TestcontainersConfiguration;

/**
 * Enregistre le début de la glycolyse et l'entrée de la voie des pentoses phosphates
 * (identifiants KEGG), puis vérifie que le graphe relu correspond au modèle.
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

	private final Metabolite glucose = new Metabolite("C00031", "D-Glucose", "C6H12O6");
	private final Metabolite atp = new Metabolite("C00002", "ATP", "C10H16N5O13P3");
	private final Metabolite adp = new Metabolite("C00008", "ADP", "C10H15N5O10P2");
	private final Metabolite g6p = new Metabolite("C00092", "D-Glucose 6-phosphate", "C6H13O9P");
	private final Metabolite f6p = new Metabolite("C00085", "D-Fructose 6-phosphate", "C6H13O9P");
	private final Metabolite f16bp = new Metabolite("C00354", "D-Fructose 1,6-bisphosphate", "C6H14O12P2");
	private final Metabolite nadp = new Metabolite("C00006", "NADP+", "C21H29N7O17P3");
	private final Metabolite nadph = new Metabolite("C00005", "NADPH", "C21H30N7O17P3");
	private final Metabolite pgl = new Metabolite("C01236", "6-Phospho-D-glucono-1,5-lactone", "C6H11O9P");

	private final Pathway glycolysis = new Pathway("map00010", "Glycolyse / Néoglucogenèse");
	private final Pathway pentosePhosphate = new Pathway("map00030", "Voie des pentoses phosphates");

	@BeforeEach
	void setUp() {
		neo4j.query("MATCH (n) DETACH DELETE n").run();

		reactions.saveAll(List.of(
				new Reaction("R00299", "Hexokinase", false,
						List.of(new Participant(1, glucose), new Participant(1, atp)),
						List.of(new Participant(1, g6p), new Participant(1, adp)),
						Set.of(new Enzyme("HK1", "Hexokinase 1", "2.7.1.1")), Set.of(glycolysis)),
				new Reaction("R00771", "Phosphoglucose isomérase", true,
						List.of(new Participant(1, g6p)),
						List.of(new Participant(1, f6p)),
						Set.of(new Enzyme("GPI", "Glucose-6-phosphate isomérase", "5.3.1.9")), Set.of(glycolysis)),
				new Reaction("R00756", "Phosphofructokinase-1", false,
						List.of(new Participant(1, f6p), new Participant(1, atp)),
						List.of(new Participant(1, f16bp), new Participant(1, adp)),
						Set.of(new Enzyme("PFKM", "Phosphofructokinase musculaire", "2.7.1.11")), Set.of(glycolysis)),
				new Reaction("R00835", "Glucose-6-phosphate déshydrogénase", false,
						List.of(new Participant(1, g6p), new Participant(1, nadp)),
						List.of(new Participant(1, pgl), new Participant(1, nadph)),
						Set.of(new Enzyme("G6PD", "Glucose-6-phosphate déshydrogénase", "1.1.1.49")),
						Set.of(pentosePhosphate))));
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
		assertThat(metabolites.count()).isEqualTo(9);

		long g6pLinks = neo4j
			.query("MATCH (:Metabolite {id: 'C00092'})-[r:SUBSTRAT_DE|PRODUIT]-(:Reaction) RETURN count(r)")
			.fetchAs(Long.class)
			.one()
			.orElseThrow();
		// Produit par l'hexokinase, substrat de la PGI et de la G6PD : point de jonction entre les deux voies.
		assertThat(g6pLinks).isEqualTo(3);
	}

}
