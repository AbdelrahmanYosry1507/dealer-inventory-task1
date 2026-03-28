package org.example.task1.domain.mapper;

import org.example.task1.domain.dtos.DealerDto;
import org.example.task1.domain.entities.Dealer;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DealerMapper {

    Dealer toEntity(DealerDto.CreateRequest request);

    DealerDto.Response toResponse(Dealer dealer);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(DealerDto.UpdateRequest request, @MappingTarget Dealer dealer);
}
