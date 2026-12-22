package io.github.deltacndl.metabograph.domain;

import org.springframework.data.neo4j.repository.Neo4jRepository;

public interface PathwayRepository extends Neo4jRepository<Pathway, String> {

}
