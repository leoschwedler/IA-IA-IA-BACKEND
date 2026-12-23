package com.iaiaia.backend.status.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import com.iaiaia.backend.status.domain.DatabaseConnection;

/** Estende Repository, e não JpaRepository, porque a view é somente leitura. */
public interface DatabaseConnectionRepository extends Repository<DatabaseConnection, Integer> {

	@Query("select count(c) from DatabaseConnection c where c.databaseName = function('current_database')")
	long countInCurrentDatabase();

}
