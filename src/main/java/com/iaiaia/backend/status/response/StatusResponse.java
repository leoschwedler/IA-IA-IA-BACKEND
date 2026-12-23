package com.iaiaia.backend.status.response;

import java.time.Instant;

public record StatusResponse(Instant updatedAt, Database database) {

	public record Database(String version, int maxConnections, long openedConnections) {
	}

}
