package io.github.deltacndl.metabograph.domain;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;

/**
 * Molécule du métabolisme (ex. glucose, ATP).
 * L'identifiant est un identifiant externe stable, par exemple KEGG ("C00031" pour le D-glucose).
 */
@Node("Metabolite")
public class Metabolite {

	@Id
	private final String id;

	private final String name;

	private final String formula;

	public Metabolite(String id, String name, String formula) {
		this.id = id;
		this.name = name;
		this.formula = formula;
	}

	public String getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getFormula() {
		return formula;
	}

}
