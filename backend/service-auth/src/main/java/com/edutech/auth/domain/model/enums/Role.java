package com.edutech.auth.domain.model.enums;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public enum Role {
    STUDENT(Set.of(Permission.COURSE_READ, Permission.EXAM_READ, Permission.GRADE_READ)),
    LECTURER(Set.of(
            Permission.COURSE_READ, Permission.COURSE_WRITE,
            Permission.EXAM_READ, Permission.EXAM_WRITE,
            Permission.GRADE_READ, Permission.GRADE_WRITE,
            Permission.REPORT_EXPORT
    )),
    ADMIN(Set.of(
            Permission.COURSE_READ, Permission.COURSE_WRITE,
            Permission.EXAM_READ, Permission.EXAM_WRITE,
            Permission.GRADE_READ, Permission.GRADE_WRITE,
            Permission.REPORT_EXPORT, Permission.USER_MANAGE,
            Permission.ADMIN_PANEL
    )),
    SUPER_ADMIN(Collections.unmodifiableSet(EnumSet.allOf(Permission.class)));

    private final Set<Permission> permissions;

    Role(Set<Permission> permissions) {
        this.permissions = permissions;
    }

    public Set<Permission> getPermissions() {
        return permissions;
    }

    public static Set<Permission> resolvePermissions(Set<Role> roles) {
        EnumSet<Permission> resolved = EnumSet.noneOf(Permission.class);
        for (Role role : roles) {
            resolved.addAll(role.permissions);
        }
        return Collections.unmodifiableSet(resolved);
    }
}
