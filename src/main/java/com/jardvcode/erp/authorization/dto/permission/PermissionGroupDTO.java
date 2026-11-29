package com.jardvcode.erp.authorization.dto.permission;

import com.jardvcode.erp.authorization.dto.role.PermissionDTO;
import com.jardvcode.erp.authorization.entity.permission.PermissionViewEntity;
import com.jardvcode.erp.authorization.entity.role.RolePermissionViewEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

public record PermissionGroupDTO(
        Long moduleId,
        String module,
        List<PermissionDTO> permissions
) {

    public static PermissionGroupDTO fromPermissionEntities(List<PermissionViewEntity> entities) {
        List<PermissionDTO> permissions = entities.stream()
                .map(permissionViewEntity -> PermissionDTO.fromEntity(permissionViewEntity))
                .collect(Collectors.toList());

        return new PermissionGroupDTO(
                entities.getFirst().getModuleId(),
                entities.getFirst().getFullPath(),
                permissions
        );
    }

    public static List<PermissionGroupDTO> fromRolePermissionEntities(List<RolePermissionViewEntity> entities) {
        HashMap<String, PermissionGroupDTO> permissionGroups = new HashMap<>();

        for(RolePermissionViewEntity rolePermissionViewEntity: entities) {
            permissionGroups
                    .computeIfAbsent(rolePermissionViewEntity.getFullPath(), path -> new PermissionGroupDTO(
                            rolePermissionViewEntity.getModuleId(),
                            path,
                            new ArrayList<>()
                    ))
                    .permissions()
                    .add(PermissionDTO.fromEntity(rolePermissionViewEntity));
        }

        return permissionGroups.values().stream().toList();
    }

}
