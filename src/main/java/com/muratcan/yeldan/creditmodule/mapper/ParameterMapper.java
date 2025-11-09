package com.muratcan.yeldan.creditmodule.mapper;

import com.muratcan.yeldan.creditmodule.dto.ParameterDto;
import com.muratcan.yeldan.creditmodule.entity.Parameter;
import org.springframework.stereotype.Component;

@Component
public class ParameterMapper {

    public ParameterDto toDto(Parameter parameter) {
        if (parameter == null) {
            return null;
        }
        return new ParameterDto(parameter.getId(), parameter.getName(), parameter.getValue());
    }

    public Parameter toEntity(ParameterDto dto) {
        if (dto == null) {
            return null;
        }
        return Parameter.builder()
                .id(dto.id())
                .name(dto.name())
                .value(dto.value())
                .build();
    }
}
