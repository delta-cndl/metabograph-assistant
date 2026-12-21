package io.github.deltacndl.metabograph.domain;

import org.springframework.data.neo4j.repository.Neo4jRepository;

public interface ReactionRepository extends Neo4jRepository<Reaction, String> {

}
