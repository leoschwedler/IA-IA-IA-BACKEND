package com.iaiaia.backend.status.mapper;

import java.time.Instant;

import org.springframework.stereotype.Component;

import com.iaiaia.backend.status.domain.DatabaseSetting;
import com.iaiaia.backend.status.response.StatusResponse;

@Component
public class StatusMapper {

	public StatusResponse toResponse(Instant updatedAt, DatabaseSetting version, DatabaseSetting maxConnections,
			long openedConnections) {
		// O PostgreSQL informa "19.0 (Debian ...)"; só o número interessa.
		var versionNumber = version.getValue().split(" ")[0];
		return new StatusResponse(updatedAt, new StatusResponse.Database(versionNumber,
				Integer.parseInt(maxConnections.getValue()), openedConnections));
	}

}
