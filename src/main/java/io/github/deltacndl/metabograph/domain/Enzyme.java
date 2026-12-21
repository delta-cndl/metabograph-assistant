package io.github.deltacndl.metabograph.domain;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;

/**
 * Enzyme qui catalyse une ou plusieurs réactions.
 * Plusieurs isoenzymes peuvent partager le même numéro EC, d'où un identifiant distinct.
 */
@Node("Enzyme")
public class Enzyme {

	@Id
	private final String id;

	private final String name;

	private final String ecNumber;

	public Enzyme(String id, String name, String ecNumber) {
		this.id = id;
		this.name = name;
		this.ecNumber = ecNumber;
	}

	public String getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getEcNumber() {
		return ecNumber;
	}

}
