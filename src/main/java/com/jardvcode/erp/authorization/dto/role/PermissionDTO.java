package com.jardvcode.erp.authorization.dto.role;

import com.jardvcode.erp.authorization.entity.permission.PermissionViewEntity;
import com.jardvcode.erp.authorization.entity.role.RolePermissionViewEntity;

import java.util.List;

public record PermissionDTO(
        Long id,
        Long moduleId,
        String code,
        String name,
        String description,
        String fullPath,
        Boolean enabled
) {
    public static PermissionDTO fromEntity(PermissionViewEntity entity) {
        return new PermissionDTO(
                entity.getId(),
                entity.getModuleId(),
                entity.getCode(),
                entity.getName(),
                entity.getDescription(),
                entity.getFullPath(),
                false
        );
    }

    public static PermissionDTO fromEntity(RolePermissionViewEntity entity) {
        return new PermissionDTO(
                entity.getId(),
                entity.getModuleId(),
                entity.getCode(),
                entity.getName(),
                entity.getDescription(),
                entity.getFullPath(),
                entity.getEnabled()
        );
    }

    public static List<PermissionDTO> fromEntities(List<RolePermissionViewEntity> entities) {
        return entities.stream()
                .map(PermissionDTO::fromEntity)
                .toList();
    }

}
