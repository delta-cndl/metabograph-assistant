package io.github.deltacndl.metabograph.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import io.github.deltacndl.metabograph.domain.ReactionRepository;

@RestController
@RequestMapping("/reactions")
class ReactionController {

	private final ReactionRepository reactions;

	ReactionController(ReactionRepository reactions) {
		this.reactions = reactions;
	}

	@GetMapping("/{id}")
	ReactionDto reaction(@PathVariable String id) {
		return reactions.findById(id)
			.map(ReactionDto::from)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Réaction inconnue : " + id));
	}

}
