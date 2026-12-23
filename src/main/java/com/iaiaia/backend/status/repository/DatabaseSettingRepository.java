package com.iaiaia.backend.status.repository;

import org.springframework.data.repository.Repository;

import com.iaiaia.backend.status.domain.DatabaseSetting;

/** Estende Repository, e não JpaRepository, porque a view é somente leitura. */
public interface DatabaseSettingRepository extends Repository<DatabaseSetting, String> {

	DatabaseSetting getByName(String name);

}
