package com.user_service.entity;

import java.util.Optional;

import org.springframework.boot.actuate.endpoint.SecurityContext;
import org.springframework.data.domain.AuditorAware;

public class AuditorAwareImpl implements AuditorAware<String> {

	@Override
	public Optional<String> getCurrentAuditor() {
		// TODO Auto-generated method stub
		return Optional.empty();
	}

	

	

}
