
package com.krikbuzz.live.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.krikbuzz.live.dto.BallResponse;
import com.krikbuzz.live.service.BallService;

@RestController
@RequestMapping("/api/matches")
public class BallController {

	private final BallService ballService;

	public BallController(BallService ballService) {
		this.ballService = ballService;
	}

	// Get ball-by-ball history
	@GetMapping("/{id}/balls")
	public List<BallResponse> getBalls(@PathVariable String id, @RequestParam(defaultValue = "0") Integer since) {

		if (since < 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sequence number cannot be negative");
		}

		return ballService.getBallsAfterSequence(id, since);
	}
}
