package io.github.deltacndl.metabograph.domain;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;

/**
 * Voie métabolique (ex. glycolyse, voie des pentoses phosphates).
 */
@Node("Pathway")
public class Pathway {

	@Id
	private final String id;

	private final String name;

	public Pathway(String id, String name) {
		this.id = id;
		this.name = name;
	}

	public String getId() {
		return id;
	}

	public String getName() {
		return name;
	}

}
