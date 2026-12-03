package com.school.backoffice.security;

import com.school.backoffice.model.Student;
import com.school.backoffice.repository.StudentRepository;
import com.school.backoffice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("studentSecurity")
@RequiredArgsConstructor
public class StudentSecurity {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    public boolean isOwner(Long studentId, Authentication authentication) {
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .map(user -> {
                    // Check if user is the student themselves
                    return studentRepository.findByEmail(user.getEmail())
                            .map(student -> student.getId().equals(studentId))
                            .orElse(false);
                })
                .orElse(false);
    }
}
