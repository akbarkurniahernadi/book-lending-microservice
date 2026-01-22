package com.demandlane.booklending.mapper;

import com.demandlane.booklending.model.dto.MemberDto;
import com.demandlane.booklending.model.entity.Member;
import com.demandlane.booklending.model.response.MemberResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface MemberMapper {
    
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "username", source = "user.username")
    MemberResponse toResponse(Member member);
    
    @Mapping(target = "user", ignore = true)
    Member toEntity(MemberDto memberDto);
    
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "username", source = "user.username")
    @Mapping(target = "password", ignore = true)
    MemberDto toDto(Member member);
}
