package com.iaiaia.backend.status.domain;

import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Subselect;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Conexão aberta no PostgreSQL, lida da view de sistema pg_stat_activity.
 * Usa Subselect em vez de Table para o Hibernate não tentar criar nem validar a view como tabela.
 */
@Entity
@Immutable
@Subselect("select pid, datname from pg_catalog.pg_stat_activity")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DatabaseConnection {

	@Id
	@Column(name = "pid")
	private Integer id;

	@Column(name = "datname")
	private String databaseName;

}
