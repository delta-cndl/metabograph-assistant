package io.github.deltacndl.metabograph.api;

import java.util.List;

import io.github.deltacndl.metabograph.domain.Metabolite;
import io.github.deltacndl.metabograph.domain.ReactionSummary;

/**
 * Métabolite avec les réactions qui le consomment et celles qui le produisent, dans le
 * sens où elles sont enregistrées. Une réaction réversible n'apparaît que d'un côté :
 * le champ {@code reversible} indique qu'elle peut aussi fonctionner dans l'autre sens.
 */
public record MetaboliteDto(String id, String name, String formula, List<ReactionSummary> consumedBy,
		List<ReactionSummary> producedBy) {

	static MetaboliteDto from(Metabolite metabolite, List<ReactionSummary> consumedBy,
			List<ReactionSummary> producedBy) {
		return new MetaboliteDto(metabolite.getId(), metabolite.getName(), metabolite.getFormula(), consumedBy,
				producedBy);
	}

}
