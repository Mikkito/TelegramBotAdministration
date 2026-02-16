package com.mikkito.administrator.entity;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

/*
 * This class needed for get slice userlist on data
 */

@Entity
@Table(name="user_role_history")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserRoleHistory {

	@Id
	@GeneratedValue
	private UUID id;
	
	@ManyToOne(fetch = FetchType.LAZY)
	private User user;
	
	@Enumerated(EnumType.STRING)
	private BotRole botRole;
	
	private OffsetDateTime validFrom;
	private OffsetDateTime validTo;
}
