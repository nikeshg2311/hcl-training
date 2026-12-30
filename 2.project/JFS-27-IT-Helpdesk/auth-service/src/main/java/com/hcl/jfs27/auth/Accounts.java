package com.hcl.jfs27.auth;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
class Accounts {
    @Bean
    PasswordEncoder passwords() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(JdbcTemplate db) {
        return login -> db.query("""
                select username, password_hash, role, enabled from helpdesk_account where username = ?
                """, (row, index) -> User.withUsername(row.getString("username"))
                .password(row.getString("password_hash")).roles(row.getString("role"))
                .disabled(!row.getBoolean("enabled")).build(), login)
                .stream().findFirst().orElseThrow(() -> new UsernameNotFoundException("Unknown account"));
    }

    @Bean
    @Profile("demo")
    ApplicationRunner demoUsers(JdbcTemplate db, PasswordEncoder encoder, Environment env) {
        return args -> {
            try (var connection = db.getDataSource().getConnection()) {
                if (!connection.getMetaData().getURL().startsWith("jdbc:h2:mem:")) {
                    throw new IllegalStateException("Demo accounts require an in-memory database");
                }
            }
            for (String role : new String[]{"EMPLOYEE", "AGENT", "TEAM_LEAD", "ADMIN", "EMPLOYEE2", "AGENT2"}) {
                String password = env.getRequiredProperty("DAY37_" + role + "_PASSWORD");
                if (password.isBlank()) throw new IllegalArgumentException("Empty demo password");
                db.update("insert into helpdesk_account (username, password_hash, role) values (?, ?, ?)",
                        role.toLowerCase(java.util.Locale.ROOT), encoder.encode(password), role.replace("2", ""));
            }
        };
    }
}
