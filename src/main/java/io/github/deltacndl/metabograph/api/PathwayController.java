package io.github.deltacndl.metabograph.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import io.github.deltacndl.metabograph.domain.PathwayRepository;
import io.github.deltacndl.metabograph.domain.ReactionRepository;

@RestController
@RequestMapping("/pathways")
class PathwayController {

	private final PathwayRepository pathways;

	private final ReactionRepository reactions;

	PathwayController(PathwayRepository pathways, ReactionRepository reactions) {
		this.pathways = pathways;
		this.reactions = reactions;
	}

	@GetMapping("/{id}/reactions")
	List<ReactionDto> reactions(@PathVariable String id) {
		if (!pathways.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Voie inconnue : " + id);
		}
		return reactions.findAllByPathwaysIdOrderByIdAsc(id).stream().map(ReactionDto::from).toList();
	}

}
