package io.github.deltacndl.metabograph.api;

import java.util.Comparator;
import java.util.List;

import io.github.deltacndl.metabograph.domain.Enzyme;
import io.github.deltacndl.metabograph.domain.Participant;
import io.github.deltacndl.metabograph.domain.Pathway;
import io.github.deltacndl.metabograph.domain.Reaction;

/**
 * Réaction telle qu'exposée par l'API : ses participants, enzymes et voies, triés pour
 * que la réponse soit stable d'un appel à l'autre.
 */
public record ReactionDto(String id, String name, boolean reversible, List<ParticipantDto> substrates,
		List<ParticipantDto> products, List<EnzymeDto> enzymes, List<PathwayDto> pathways) {

	static ReactionDto from(Reaction reaction) {
		return new ReactionDto(reaction.getId(), reaction.getName(), reaction.isReversible(),
				participants(reaction.getSubstrates()), participants(reaction.getProducts()),
				reaction.getEnzymes().stream().map(EnzymeDto::from).sorted(Comparator.comparing(EnzymeDto::id)).toList(),
				reaction.getPathways().stream().map(PathwayDto::from).sorted(Comparator.comparing(PathwayDto::id)).toList());
	}

	private static List<ParticipantDto> participants(List<Participant> participants) {
		return participants.stream()
			.map(ParticipantDto::from)
			.sorted(Comparator.comparing(ParticipantDto::metaboliteId))
			.toList();
	}

	public record ParticipantDto(String metaboliteId, String name, double stoichiometry) {

		static ParticipantDto from(Participant participant) {
			return new ParticipantDto(participant.getMetabolite().getId(), participant.getMetabolite().getName(),
					participant.getStoichiometry());
		}

	}

	public record EnzymeDto(String id, String name, String ecNumber) {

		static EnzymeDto from(Enzyme enzyme) {
			return new EnzymeDto(enzyme.getId(), enzyme.getName(), enzyme.getEcNumber());
		}

	}

	public record PathwayDto(String id, String name) {

		static PathwayDto from(Pathway pathway) {
			return new PathwayDto(pathway.getId(), pathway.getName());
		}

	}

}
