package org.jsp.courierandlogistic.user;

import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name="user_tbl")
@Setter
@Getter
public class User {

	@Id
	@GeneratedValue(strategy=GenerationType.UUID)
	private UUID id;
	
	@Column(nullable=false)
	private String name;
	
	@Column(nullable=false,length=150,unique=true)
	private String email;
	
	@Column(nullable=false,name="password_hash",length=100)
	private String passwordHash;
	
	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(name="user_role",nullable=false,length=30)
	private UserRole userRole;
	
	@Column(name="phone_number",nullable=false,length=150,unique=true)
	private String phoneNumber;
	
	@Column(name="active",nullable=false)
	private Boolean active=true;
	
	
	@PrePersist
	private void setDefaults() {
		
		if(active==null)
			active=true;
		
		if(userRole==null)
			userRole=UserRole.CUSTOMER;
	}
}
