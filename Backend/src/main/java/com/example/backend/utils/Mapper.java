package com.example.backend.utils;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class Mapper {
    @Autowired
    private ModelMapper modelMapper;

    public <T> T map(Object source, Class<T> destinationClass) {
        if (source == null) {
            return null;
        }
        return modelMapper.map(source, destinationClass);
    }

    public <T> List<T> mapList(List<?> sourceList, Class<T> destinationClass) {
        if (sourceList == null) {
            return null;
        }
        return sourceList.stream()
                .map(source -> modelMapper.map(source,destinationClass)).collect(Collectors.toList());
    }

}
