package com.user_service.filter;

import java.util.List;
import java.util.Map;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class MdcInterceptor implements HandlerInterceptor {

	private static final List<String> PUBLIC_ENDPOINTS = List.of(
			"/api/v1/customers/register"
			);
	
	
	@Override
	public boolean preHandle(HttpServletRequest request,
							 HttpServletResponse response, Object handler) throws Exception {
		//
		boolean anyMatch = PUBLIC_ENDPOINTS.stream().anyMatch(endpoint -> request.getRequestURI().startsWith(endpoint));
        

		if(anyMatch) {
			MDC.put("requestorIp",  getClientIp(request));
			log.info("[CORRELATION] Processing request for public endpoint: {}, correlationId={}", request.getRequestURI());

		}else {
			log.info(" Processing request for endpoint: {}, correlationId={}", request.getRequestURI());
			
			 Map<String, String> pathVariables =
					(Map<String, String>) request.getAttribute(
							HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
			
			    pathVariables.entrySet().stream().forEach(entry -> {
				log.info("Processing path variable. Actual key: {}, Expected keys: [userId, customerId]",
						entry.getKey());
				
				if(entry.getKey().equalsIgnoreCase("userId") || entry.getKey().equalsIgnoreCase("customerId")) {
					log.debug("Matched expected key. Actual key: {}", entry.getKey());
					MDC.put("userId", entry.getValue());
					log.debug(" User ID Added path variable to MDC: {}={}", entry.getKey(), entry.getValue());
				}
				else {
					log.warn("Unexpected path variable key. Actual key: {}, Expected keys: [userId, customerId]",
							entry.getKey());
					MDC.put(entry.getKey(), entry.getValue());
					log.debug("User ID Added path variable to MDC: {}={}", entry.getKey(), entry.getValue());
				}
			});
		}
		return true;
	}

	@Override
	public void afterCompletion(HttpServletRequest request,
							   HttpServletResponse response, Object handler, Exception ex) throws Exception {
		// Clear MDC to prevent memory leaks in thread pools
		MDC.clear();
	}

	
	// Handle X-Forwarded-For for clients behind proxy/load balancer
		private String getClientIp(HttpServletRequest req) {
			String forwarded = req.getHeader("X-Forwarded-For");
			if (forwarded != null && !forwarded.isBlank())
				return forwarded.split(",")[0].trim(); // first IP is real client
			return req.getRemoteAddr();
		}
	
}
