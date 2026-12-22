package io.github.deltacndl.metabograph.domain;

import java.util.List;

import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;

public interface ReactionRepository extends Neo4jRepository<Reaction, String> {

	/**
	 * Réactions complètes (participants, enzymes, voies) appartenant à une voie.
	 */
	List<Reaction> findAllByPathwaysIdOrderByIdAsc(String pathwayId);

	/**
	 * Réactions qui consomment le métabolite, sans leurs relations.
	 */
	@Query("""
			MATCH (:Metabolite {id: $metaboliteId})-[:SUBSTRAT_DE]->(r:Reaction)
			RETURN r.id AS id, r.name AS name, r.reversible AS reversible ORDER BY r.id""")
	List<ReactionSummary> findConsumingMetabolite(String metaboliteId);

	/**
	 * Réactions qui produisent le métabolite, sans leurs relations.
	 */
	@Query("""
			MATCH (r:Reaction)-[:PRODUIT]->(:Metabolite {id: $metaboliteId})
			RETURN r.id AS id, r.name AS name, r.reversible AS reversible ORDER BY r.id""")
	List<ReactionSummary> findProducingMetabolite(String metaboliteId);

}
