package io.github.deltacndl.metabograph.domain;

import org.springframework.data.neo4j.repository.Neo4jRepository;

public interface MetaboliteRepository extends Neo4jRepository<Metabolite, String> {

}
