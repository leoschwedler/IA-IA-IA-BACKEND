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
 * Configuração do PostgreSQL, lida da view de sistema pg_settings.
 * Usa Subselect em vez de Table para o Hibernate não tentar criar nem validar a view como tabela.
 */
@Entity
@Immutable
@Subselect("select name, setting from pg_catalog.pg_settings")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DatabaseSetting {

	@Id
	private String name;

	@Column(name = "setting")
	private String value;

}
