package com.project.reflash.backend.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name="reflash.demo.enabled", havingValue="true")
public class DemoDataInitializer implements ApplicationRunner {
    private final JdbcTemplate jdbc;
    private final PasswordEncoder encoder;
    private final String adminPassword;
    public DemoDataInitializer(JdbcTemplate jdbc, PasswordEncoder encoder,
            @Value("${reflash.demo.admin-password:}") String adminPassword) {
        this.jdbc = jdbc; this.encoder = encoder; this.adminPassword = adminPassword;
    }
    @Override
    public void run(ApplicationArguments args) {
        // Deliberately public demo credentials, never a production account.
        String encoded = encoder.encode("ReflashDemo2026!");
        jdbc.update("INSERT INTO students (id, firstname, lastname, password, grade, section, roll, academic_year) VALUES (1, 'Demo', 'Student', ?, '12', 'A', '01', '2026'), (2, 'Sample', 'Learner', ?, '12', 'B', '02', '2026')", encoded, encoded);
        jdbc.update("INSERT INTO teachers (id, firstname, lastname, username, password, email) VALUES (1, 'Demo', 'Teacher', 'demo.teacher', ?, 'teacher@example.test'), (2, 'Sample', 'Teacher', 'sample.teacher', ?, 'sample@example.test')", encoded, encoded);
        jdbc.update("INSERT INTO course_student (course_id, student_id) VALUES (1,1), (2,1), (2,2)");
        jdbc.update("INSERT INTO course_teacher (course_id, teacher_id) VALUES (1,1), (2,2)");
        jdbc.execute("ALTER TABLE students ALTER COLUMN id RESTART WITH 100");
        jdbc.execute("ALTER TABLE teachers ALTER COLUMN id RESTART WITH 100");
        if (!adminPassword.isBlank()) {
            if (adminPassword.length() < 12) throw new IllegalStateException("DEMO_ADMIN_PASSWORD must have at least 12 characters");
            jdbc.update("INSERT INTO administrators (firstname, lastname, username, password, email) VALUES ('Demo', 'Administrator', 'demo.admin', ?, 'admin@example.test')", encoder.encode(adminPassword));
        }
    }
}
