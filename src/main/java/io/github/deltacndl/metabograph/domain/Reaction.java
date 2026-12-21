package io.github.deltacndl.metabograph.domain;

import java.util.List;
import java.util.Set;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;
import org.springframework.data.neo4j.core.schema.Relationship.Direction;

/**
 * Réaction biochimique, modélisée comme un nœud à part entière pour pouvoir y rattacher
 * plusieurs substrats, produits, enzymes et voies.
 *
 * <pre>
 * (:Metabolite)-[:SUBSTRAT_DE]->(:Reaction)-[:PRODUIT]->(:Metabolite)
 * (:Enzyme)-[:CATALYSE]->(:Reaction)-[:FAIT_PARTIE_DE]->(:Pathway)
 * </pre>
 */
@Node("Reaction")
public class Reaction {

	@Id
	private final String id;

	private final String name;

	private final boolean reversible;

	@Relationship(type = "SUBSTRAT_DE", direction = Direction.INCOMING)
	private final List<Participant> substrates;

	@Relationship(type = "PRODUIT", direction = Direction.OUTGOING)
	private final List<Participant> products;

	@Relationship(type = "CATALYSE", direction = Direction.INCOMING)
	private final Set<Enzyme> enzymes;

	@Relationship(type = "FAIT_PARTIE_DE", direction = Direction.OUTGOING)
	private final Set<Pathway> pathways;

	public Reaction(String id, String name, boolean reversible, List<Participant> substrates,
			List<Participant> products, Set<Enzyme> enzymes, Set<Pathway> pathways) {
		this.id = id;
		this.name = name;
		this.reversible = reversible;
		this.substrates = substrates;
		this.products = products;
		this.enzymes = enzymes;
		this.pathways = pathways;
	}

	public String getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public boolean isReversible() {
		return reversible;
	}

	public List<Participant> getSubstrates() {
		return substrates;
	}

	public List<Participant> getProducts() {
		return products;
	}

	public Set<Enzyme> getEnzymes() {
		return enzymes;
	}

	public Set<Pathway> getPathways() {
		return pathways;
	}

}
