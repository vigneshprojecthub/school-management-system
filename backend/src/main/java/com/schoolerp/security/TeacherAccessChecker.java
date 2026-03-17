package com.schoolerp.security;

import com.schoolerp.repository.TeacherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("teacherAccessChecker")
@RequiredArgsConstructor
public class TeacherAccessChecker {

    private final TeacherRepository teacherRepository;

    public boolean canAccess(Authentication auth, Long teacherId) {
        if (auth == null || !(auth.getPrincipal() instanceof JwtPrincipal p)) return false;
        return teacherRepository.findByUserId(p.getUserId())
                .map(t -> t.getId().equals(teacherId))
                .orElse(false);
    }
}
