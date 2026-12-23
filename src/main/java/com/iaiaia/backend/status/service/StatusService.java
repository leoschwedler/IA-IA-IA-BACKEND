package com.iaiaia.backend.status.service;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iaiaia.backend.status.mapper.StatusMapper;
import com.iaiaia.backend.status.repository.DatabaseConnectionRepository;
import com.iaiaia.backend.status.repository.DatabaseSettingRepository;
import com.iaiaia.backend.status.response.StatusResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StatusService {

	private final DatabaseSettingRepository settingRepository;
	private final DatabaseConnectionRepository connectionRepository;
	private final StatusMapper statusMapper;

	@Transactional(readOnly = true)
	public StatusResponse getStatus() {
		return statusMapper.toResponse(Instant.now(),
				settingRepository.getByName("server_version"),
				settingRepository.getByName("max_connections"),
				connectionRepository.countInCurrentDatabase());
	}

}
