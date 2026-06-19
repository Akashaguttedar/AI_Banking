package com.user_service.payload;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FieldResult {
	    private String status;  // UPDATED / SKIPPED / UNCHANGED
	    private String value;   // new value (only for UPDATED)
	    private String reason;  // reason (only for SKIPPED)
}
