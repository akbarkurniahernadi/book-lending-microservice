package com.demandlane.booklending.mapper;

import com.demandlane.booklending.model.dto.BookDto;
import com.demandlane.booklending.model.entity.Book;
import com.demandlane.booklending.model.response.BookResponse;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface BookMapper {
    
    BookResponse toResponse(Book book);
    
    Book toEntity(BookDto bookDto);
    
    BookDto toDto(Book book);
}
