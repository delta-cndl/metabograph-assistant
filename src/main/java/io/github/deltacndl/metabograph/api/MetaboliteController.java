package io.github.deltacndl.metabograph.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import io.github.deltacndl.metabograph.domain.MetaboliteRepository;
import io.github.deltacndl.metabograph.domain.ReactionRepository;

@RestController
@RequestMapping("/metabolites")
class MetaboliteController {

	private final MetaboliteRepository metabolites;

	private final ReactionRepository reactions;

	MetaboliteController(MetaboliteRepository metabolites, ReactionRepository reactions) {
		this.metabolites = metabolites;
		this.reactions = reactions;
	}

	@GetMapping("/{id}")
	MetaboliteDto metabolite(@PathVariable String id) {
		return metabolites.findById(id)
			.map(m -> MetaboliteDto.from(m, reactions.findConsumingMetabolite(id),
					reactions.findProducingMetabolite(id)))
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Métabolite inconnu : " + id));
	}

}
