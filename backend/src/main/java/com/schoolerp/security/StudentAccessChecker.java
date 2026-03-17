package com.schoolerp.security;

import com.schoolerp.repository.ParentRepository;
import com.schoolerp.repository.StudentRepository;
import com.schoolerp.repository.TeacherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * Used in @PreAuthorize SpEL expressions to check resource-level access.
 * e.g. @PreAuthorize("@studentAccessChecker.canAccess(authentication, #id)")
 */
@Component("studentAccessChecker")
@RequiredArgsConstructor
public class StudentAccessChecker {

    private final StudentRepository studentRepository;
    private final ParentRepository  parentRepository;

    /** Student can access their own record */
    public boolean canAccess(Authentication auth, Long studentId) {
        if (auth == null || !(auth.getPrincipal() instanceof JwtPrincipal p)) return false;
        return studentRepository.findByUserId(p.getUserId())
                .map(s -> s.getId().equals(studentId))
                .orElse(false);
    }

    /** Parent can access their child's record */
    public boolean canAccessByUser(Authentication auth, Long studentId) {
        if (auth == null || !(auth.getPrincipal() instanceof JwtPrincipal p)) return false;
        // check if direct student
        boolean isOwnStudent = studentRepository.findByUserId(p.getUserId())
                .map(s -> s.getId().equals(studentId))
                .orElse(false);
        if (isOwnStudent) return true;
        // check if parent of this student
        return parentRepository.findByUserId(p.getUserId())
                .map(parent -> parent.getStudent().getId().equals(studentId))
                .orElse(false);
    }
}
