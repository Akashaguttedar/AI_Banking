package com.user_service.filter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {



	public static final String CORRELATION_ID_HEADER_NAME = "X-Correlation-Id";

	public static final String CORRELATION_ID_MDC_KEY = "correlationId";







	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		String correlationId = request.getHeader(CORRELATION_ID_HEADER_NAME);

		if (correlationId == null || correlationId.isEmpty()||correlationId.isBlank()) {
			correlationId = generateCorrelationId();
			log.debug("[CORRELATION] No X-Correlation-Id received, generated: {}", correlationId);
		}else {
			log.debug("[CORRELATION] Received X-Correlation-Id: {}", correlationId);
		}

		// Store in MDC so every log line in this request automatically includes it
		MDC.put(CORRELATION_ID_MDC_KEY, correlationId);

		// Also store in request attribute so services can access it 
		request.setAttribute(CORRELATION_ID_MDC_KEY, correlationId);

		// Echo back in response header so client/API Gateway can trace it 
		response.setHeader(CORRELATION_ID_HEADER_NAME, correlationId);

		try { 
			filterChain.doFilter(request, response); 
		} 
		finally {
			// ALWAYS clean up MDC after request completes 
			MDC.remove(CORRELATION_ID_MDC_KEY); 
		}
	}


	private String generateCorrelationId() {

		return UUID.randomUUID().toString();
	}

	

}
