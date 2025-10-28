package com.ai_interview.config;

import com.ai_interview.model.ERole;
import com.ai_interview.model.Role;
import com.ai_interview.repository.RoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);
    
    private final RoleRepository roleRepository;

    public DataInitializer(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public void run(String... args) {
        try {
            initializeRoles();
        } catch (DataAccessException ex) {
            logger.error("Database not ready for role initialization: {}", ex.getMessage());
        } catch (Exception ex) {
            logger.error("Unexpected error during role initialization", ex);
        }
    }

    private void initializeRoles() {
        for (ERole roleName : ERole.values()) {
            if (!roleRepository.findByName(roleName).isPresent()) {
                Role role = new Role(roleName);
                roleRepository.save(role);
                logger.info("Created role: {}", roleName);
            }
        }
        logger.info("Role initialization completed");
    }
}

