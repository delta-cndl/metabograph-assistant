package io.github.deltacndl.metabograph.domain;

/**
 * Vue en lecture seule d'une réaction, sans ses relations. Utilisée quand on liste des
 * réactions autour d'un métabolite et qu'on n'a pas besoin de tout le voisinage.
 */
public record ReactionSummary(String id, String name, boolean reversible) {

}
