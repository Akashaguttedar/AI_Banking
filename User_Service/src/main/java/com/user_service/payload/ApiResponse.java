package com.user_service.payload;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

	
	private boolean success;
    private String message;
    private T data;
    private String timestamp; 
    private Map<String,String> errors;
	
    
    
    public static <T> ApiResponse<T> success(String message,T data){
    	
    	
    	return ApiResponse.<T>builder()
    			.success(true)
    			.message(message)
    			.data(data)
    			.build();
    }
	
     public static <T> ApiResponse<T> failure(String message,T data){
    	
    	
    	return ApiResponse.<T>builder()
    			.success(false)
    			.message(message)
    			.data(data)
    			.build();
    }

     public static <T> ApiResponse<T> error(String msg){ 
	     return ApiResponse.<T>builder()
			     .success(false)
			     .message(msg)
			     .timestamp(LocalDateTime.now().toString())
			     .build();
}


     public static<T> ApiResponse<T> validationError(Map<String,String> errors){
	     return ApiResponse.<T>builder()
			     .success(false)
			     .message("Validation failed")
			     .timestamp(LocalDateTime.now().toString())
			     .errors(errors)
			     .build();
     }
     
}
