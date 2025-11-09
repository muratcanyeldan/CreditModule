package com.muratcan.yeldan.creditmodule.service;

import com.muratcan.yeldan.creditmodule.dto.ParameterDto;
import com.muratcan.yeldan.creditmodule.dto.request.ParameterUpdateRequestDto;

public interface ParameterService {

    ParameterDto findByName(String name);

    void updateParameter(ParameterUpdateRequestDto parameterUpdateRequestDto);
}
