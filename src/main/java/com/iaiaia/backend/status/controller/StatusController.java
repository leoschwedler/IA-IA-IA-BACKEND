package com.iaiaia.backend.status.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.iaiaia.backend.status.response.StatusResponse;
import com.iaiaia.backend.status.service.StatusService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/status")
@RequiredArgsConstructor
public class StatusController {

	private final StatusService statusService;

	@GetMapping
	public StatusResponse getStatus() {
		return statusService.getStatus();
	}

}
