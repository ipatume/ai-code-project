package com.example.mvcdemo.model;

import java.util.EnumSet;
import java.util.Set;

public enum Role {
    ADMIN(EnumSet.of(Permission.DASHBOARD_VIEW, Permission.TASK_READ, Permission.TASK_WRITE, Permission.USER_MANAGE)),
    MANAGER(EnumSet.of(Permission.DASHBOARD_VIEW, Permission.TASK_READ, Permission.TASK_WRITE)),
    USER(EnumSet.of(Permission.DASHBOARD_VIEW, Permission.TASK_READ));

    private final Set<Permission> permissions;
    Role(Set<Permission> permissions) { this.permissions = permissions; }
    public Set<Permission> getPermissions() { return permissions; }
}
