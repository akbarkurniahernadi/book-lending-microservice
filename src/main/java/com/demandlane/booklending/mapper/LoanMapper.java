package com.demandlane.booklending.mapper;

import com.demandlane.booklending.model.dto.LoanDto;
import com.demandlane.booklending.model.entity.Loan;
import com.demandlane.booklending.model.response.LoanResponse;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface LoanMapper {
    
    LoanResponse toResponse(Loan loan);
    
    Loan toEntity(LoanDto loanDto);
    
    LoanDto toDto(Loan loan);
}
