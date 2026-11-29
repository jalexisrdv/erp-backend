package com.jardvcode.erp.authorization.entity.role;

import com.jardvcode.erp.authorization.entity.permission.PermissionEntity;
import jakarta.persistence.*;

import java.util.*;

@Entity
@Table(name = "roles")
public class RoleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
    private String name;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "role_permissions",
            joinColumns = @JoinColumn(name = "role_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    private Set<PermissionEntity> permissions = new HashSet<>();

    public static RoleEntity create(Long id, String name) {
        RoleEntity entity = new RoleEntity();

        entity.setId(id);
        entity.setName(name);

        return entity;
    }

    public void update(String name) {
        this.name = name;
    }

    public void assignPermissions(List<Long> incomingPermissions) {
        Set<Long> permissionsToAssign = new HashSet<>(incomingPermissions);

        this.permissions.removeIf(permission -> !permissionsToAssign.remove(permission.getId()));

        permissionsToAssign.forEach(id -> this.permissions.add(PermissionEntity.withId(id)));
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Set<PermissionEntity> getPermissions() {
        return permissions;
    }

    public void setPermissions(Set<PermissionEntity> permissions) {
        this.permissions = permissions;
    }

}
