package org.example.task1.domain.mapper;

import org.example.task1.domain.dtos.VehicleDto;
import org.example.task1.domain.entities.Vehicle;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface VehicleMapper {

    @Mapping(target = "dealerId", source = "dealer.id")
    @Mapping(target = "dealerName", source = "dealer.name")
    VehicleDto.Response toResponse(Vehicle vehicle);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "dealer", ignore = true)
    void updateEntity(VehicleDto.UpdateRequest request, @MappingTarget Vehicle vehicle);
}
