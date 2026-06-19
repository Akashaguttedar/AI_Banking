package com.user_service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import com.user_service.entity.Address;
import com.user_service.entity.User;
import com.user_service.entity.dto.AddressRequest;
import com.user_service.entity.dto.CustomerRegistrationRequest;
import com.user_service.entity.dto.CustomerResponse;

@Mapper(componentModel = "spring",unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface CustomerMapperin {

	
	
	@Mapping(target = "status",ignore = true)
	@Mapping(target = "adresss",ignore = true)
	@Mapping(target = "cutomerId",ignore = true)
	User toentity(CustomerRegistrationRequest registrationRequest);
	
	@Mapping(target = "AdrressId",ignore = true)
	Address toAddress(AddressRequest addressRequest);
	

	
	
	@Mapping(target  = "fullName",
             expression = "java(c.getFirst_name() + ' ' + c.getLast_name())")

    @Mapping(target = "ageYears",
             expression = "java(java.time.Period.between(c.getDatebirth(), java.time.LocalDate.now()).getYears())")

    @Mapping(target = "phone",
             expression = "java(maskPhone(c.getPhone()))")

    @Mapping(target = "pan_number",
             expression = "java(maskPan(c.getPan_number()))")

    @Mapping(target = "adhar_number",
             expression = "java(maskAadhar(c.getAdhar_number()))")

    @Mapping(target = "statusDescription",
             expression = "java(getStatusDescription(c.getStatus()))")
	@Mapping(target = "address",ignore = true)
	CustomerResponse toresponse(User c);
	
	
	CustomerResponse toresponseaddress(Address a);
	
	// ── Masking methods ───────────────────────────────────
    // maskPhone("9876543210") → "******3210"
	@Named("maskPhone")
    default String maskPhone(String phone) {
        if (phone == null || phone.length() < 4) return phone;
        return "******" + phone.substring(phone.length() - 4);
    }

    // maskPan("ABCDE1234F") → "ABCDE****F"
	@Named("maskPan")
    default String maskPan(String pan) {
        if (pan == null || pan.length() < 10) return pan;
        return pan.substring(0, 5) + "****" + pan.substring(9);
    }

    // maskAadhar("234567890123") → "****-****-0123"
	@Named("maskAadhar")
    default String maskAadhar(String aadhar) {
        if (aadhar == null || aadhar.length() < 12) return aadhar;
        return "****-****-" + aadhar.substring(8);
    }

    // Human readable status description
	@Named("getStatusDescription")
    default String getStatusDescription(
            com.user_service.enums.CustomerStatus status) {
        if (status == null) return null;
        return switch (status) {
            case PENDING_KYC   -> "Registration complete. KYC verification pending.";
            case KYC_SUBMITTED -> "KYC documents submitted. Awaiting verification.";
            case ACTIVE        -> "Account is active and fully operational.";
            case SUSPENDED     -> "Account is temporarily suspended. Contact support.";
            case CLOSED        -> "Account is permanently closed.";
		  default -> "Unexpected value: " + status;
        };
    }
	
	
	

	
}
