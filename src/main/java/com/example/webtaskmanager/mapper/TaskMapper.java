package com.example.webtaskmanager.mapper;

import com.example.webtaskmanager.dto.TaskRequest;
import com.example.webtaskmanager.dto.TaskResponse;
import com.example.webtaskmanager.entity.Task;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface TaskMapper {
    TaskMapper INSTANCE = Mappers.getMapper(TaskMapper.class);

    TaskResponse toDto(Task task);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "reporterId", ignore = true)
    Task toEntity(TaskRequest request);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "reporterId", ignore = true)
    void updateEntityFromDto(TaskRequest dto, @MappingTarget Task entity);
}
