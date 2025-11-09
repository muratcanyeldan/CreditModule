package com.muratcan.yeldan.creditmodule.service.impl;

import com.muratcan.yeldan.creditmodule.dto.ParameterDto;
import com.muratcan.yeldan.creditmodule.dto.request.ParameterUpdateRequestDto;
import com.muratcan.yeldan.creditmodule.entity.Parameter;
import com.muratcan.yeldan.creditmodule.exception.ParameterNotFoundException;
import com.muratcan.yeldan.creditmodule.mapper.ParameterMapper;
import com.muratcan.yeldan.creditmodule.repository.ParameterRepository;
import com.muratcan.yeldan.creditmodule.service.ParameterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ParameterServiceImpl implements ParameterService {

    private final ParameterRepository parameterRepository;
    private final ParameterMapper mapper;

    @Cacheable(value = "parameters", key = "#name")
    public ParameterDto findByName(String name) {
        Parameter parameter = parameterRepository.findByName(name)
                .orElseThrow(() -> new ParameterNotFoundException(name));
        return mapper.toDto(parameter);
    }

    @CacheEvict(value = "parameters", key = "#parameterUpdateRequestDto.name()")
    public void updateParameter(ParameterUpdateRequestDto parameterUpdateRequestDto) {
        Parameter parameter = parameterRepository.findByName(parameterUpdateRequestDto.name())
                .orElseThrow(() -> new ParameterNotFoundException(parameterUpdateRequestDto.name()));
        parameter.setValue(parameterUpdateRequestDto.value());
        parameterRepository.save(parameter);
    }
}
