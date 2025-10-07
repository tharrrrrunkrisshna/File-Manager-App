package org.example.Config;

import org.example.Repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.util.List;

@Configuration
public class ConfigurationSecurity implements WebMvcConfigurer {
    private static final Logger logger = LoggerFactory.getLogger(ConfigurationSecurity.class);
    private static final Logger securityLogger = LoggerFactory.getLogger("SECURITY");
    private static final Logger corsLogger = LoggerFactory.getLogger("CORS");
    private final UserRepository userRepository;
    public ConfigurationSecurity(UserRepository userRepository) {
        this.userRepository = userRepository;
        logger.info("ConfigurationSecurity initialized with UserRepository");
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        logger.info("Configuring Security Filter Chain");
        securityLogger.info("Starting security configuration setup");
        try {
            http
                    .csrf(csrf -> {
                        csrf.disable();
                        securityLogger.info("CSRF protection disabled");
                    })
                    .cors(cors -> {
                        cors.configurationSource(corsConfigurationSource());
                        corsLogger.info("CORS configuration applied using custom configuration source");
                    })
                    .authorizeHttpRequests(auth -> {
                        auth.requestMatchers("/file/download").permitAll();
                        securityLogger.debug("Permitted access to /file/download endpoint");
                        auth.requestMatchers("/file/**", "/user/**").permitAll();
                        securityLogger.debug("Permitted access to /file/** and /user/** endpoints");
                        auth.requestMatchers("/", "/index.html", "/static/**", "/favicon.ico", "/manifest.json").permitAll();
                        securityLogger.debug("Permitted access to static resources");
                        auth.anyRequest().authenticated();
                        securityLogger.info("All other requests require authentication");
                    })
                    .formLogin(login -> {
                        login.disable();
                        securityLogger.info("Form login disabled");
                    })
                    .logout(logout -> {
                        logout.permitAll();
                        securityLogger.info("Logout permitted for all users");
                    });

            securityLogger.info("Security filter chain configured successfully");
            logger.info("Security Filter Chain configuration completed");
            return http.build();
        } catch (Exception e) {
            logger.error("Error configuring Security Filter Chain", e);
            securityLogger.error("Failed to configure security filter chain: {}", e.getMessage());
            throw e;
        }
    }

    @Bean
    public UserDetailsService userDetailsService() {
        logger.info("Creating UserDetailsService bean");
        securityLogger.info("UserDetailsService configured for email-based authentication");
        return email -> {
            securityLogger.debug("Attempting to load user by email: {}", email);
            logger.debug("Looking up user with email: {}", email);
            try {
                org.example.Entity.User user = userRepository.findByEmail(email)
                        .orElseThrow(() -> {
                            securityLogger.warn("User not found for email: {}", email);
                            logger.warn("Authentication failed - user not found: {}", email);
                            return new UsernameNotFoundException("User not found");
                        });

                securityLogger.info("User found and authenticated successfully: {}", email);
                logger.debug("User authentication successful for: {}", email);
                return org.springframework.security.core.userdetails.User.withUsername(user.getEmail())
                        .password(user.getPassword())
                        .build();
            } catch (Exception e) {
                securityLogger.error("Error during user authentication for email {}: {}", email, e.getMessage());
                logger.error("UserDetailsService error for email: " + email, e);
                throw e;
            }
        };
    }
    @Bean
    public PasswordEncoder passwordEncoder() {
        logger.info("Creating BCryptPasswordEncoder bean");
        securityLogger.info("Password encoder configured with BCrypt");
        return new BCryptPasswordEncoder();
    }
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        logger.info("Adding CORS mappings via WebMvcConfigurer");
        corsLogger.info("Configuring CORS mappings for all endpoints");
        try {
            registry.addMapping("/**")
                    .allowedOriginPatterns("*")
                    .allowedOrigins("http://localhost:3000/", "http://localhost:8080/fileupload-0.0.1-SNAPSHOT/")
                    .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                    .allowedHeaders("*")
                    .allowCredentials(true);
            corsLogger.info("CORS mappings configured successfully");
            corsLogger.debug("Allowed origins: http://localhost:3000/, http://localhost:8080/fileupload-0.0.1-SNAPSHOT/");
            corsLogger.debug("Allowed methods: GET, POST, PUT, DELETE, OPTIONS");
            corsLogger.debug("Allowed headers: * (all)");
            corsLogger.debug("Credentials allowed: true");
            logger.info("CORS mappings configuration completed");
        } catch (Exception e) {
            logger.error("Error configuring CORS mappings", e);
            corsLogger.error("Failed to configure CORS mappings: {}", e.getMessage());
            throw e;
        }
    }
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        logger.info("Creating CORS configuration source bean");
        corsLogger.info("Setting up CORS configuration source");
        try {
            CorsConfiguration config = new CorsConfiguration();
            List<String> allowedOrigins = List.of("http://localhost:3000/", "http://localhost:8080/");
            config.setAllowedOrigins(allowedOrigins);
            corsLogger.debug("CORS allowed origins set: {}", allowedOrigins);
            List<String> allowedMethods = List.of("GET", "POST", "PUT", "DELETE", "OPTIONS");
            config.setAllowedMethods(allowedMethods);
            corsLogger.debug("CORS allowed methods set: {}", allowedMethods);
            config.setAllowedHeaders(List.of("*"));
            corsLogger.debug("CORS allowed headers set to: * (all)");
            config.setAllowCredentials(true);
            corsLogger.debug("CORS credentials allowed: true");

            UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
            source.registerCorsConfiguration("/**", config);
            corsLogger.info("CORS configuration source created successfully");
            logger.info("CORS configuration source bean created");
            return source;
        } catch (Exception e) {
            logger.error("Error creating CORS configuration source", e);
            corsLogger.error("Failed to create CORS configuration source: {}", e.getMessage());
            throw e;
        }
    }
}