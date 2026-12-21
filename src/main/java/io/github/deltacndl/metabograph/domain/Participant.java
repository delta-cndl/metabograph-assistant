package io.github.deltacndl.metabograph.domain;

import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.RelationshipId;
import org.springframework.data.neo4j.core.schema.RelationshipProperties;
import org.springframework.data.neo4j.core.schema.TargetNode;

/**
 * Participation d'un métabolite à une réaction, comme substrat ou comme produit.
 * La stœchiométrie est portée par la relation : un même métabolite peut intervenir
 * avec des coefficients différents selon la réaction.
 */
@RelationshipProperties
public class Participant {

	@RelationshipId
	@GeneratedValue
	private String id;

	private final double stoichiometry;

	@TargetNode
	private final Metabolite metabolite;

	public Participant(double stoichiometry, Metabolite metabolite) {
		this.stoichiometry = stoichiometry;
		this.metabolite = metabolite;
	}

	public double getStoichiometry() {
		return stoichiometry;
	}

	public Metabolite getMetabolite() {
		return metabolite;
	}

}
