package io.github.deltacndl.metabograph.domain;

import java.util.List;
import java.util.Set;

import org.springframework.data.neo4j.core.Neo4jClient;

/**
 * Jeu de données de test : le début de la glycolyse et l'entrée de la voie des pentoses
 * phosphates (identifiants KEGG). Le glucose-6-phosphate (C00092) fait la jonction entre
 * les deux voies : produit par l'hexokinase, substrat de la PGI et de la G6PD.
 */
public final class GlycolysisFixture {

	public static final int METABOLITE_COUNT = 9;

	private GlycolysisFixture() {
	}

	/**
	 * Vide la base puis enregistre les quatre réactions.
	 */
	public static void load(Neo4jClient neo4j, ReactionRepository reactions) {
		neo4j.query("MATCH (n) DETACH DELETE n").run();

		Metabolite glucose = new Metabolite("C00031", "D-Glucose", "C6H12O6");
		Metabolite atp = new Metabolite("C00002", "ATP", "C10H16N5O13P3");
		Metabolite adp = new Metabolite("C00008", "ADP", "C10H15N5O10P2");
		Metabolite g6p = new Metabolite("C00092", "D-Glucose 6-phosphate", "C6H13O9P");
		Metabolite f6p = new Metabolite("C00085", "D-Fructose 6-phosphate", "C6H13O9P");
		Metabolite f16bp = new Metabolite("C00354", "D-Fructose 1,6-bisphosphate", "C6H14O12P2");
		Metabolite nadp = new Metabolite("C00006", "NADP+", "C21H29N7O17P3");
		Metabolite nadph = new Metabolite("C00005", "NADPH", "C21H30N7O17P3");
		Metabolite pgl = new Metabolite("C01236", "6-Phospho-D-glucono-1,5-lactone", "C6H11O9P");

		Pathway glycolysis = new Pathway("map00010", "Glycolyse / Néoglucogenèse");
		Pathway pentosePhosphate = new Pathway("map00030", "Voie des pentoses phosphates");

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

}
