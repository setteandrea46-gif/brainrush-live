package com.brainrush.live.security;

import com.brainrush.live.config.BrainRushProperties;
import org.springframework.context.annotation.*;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http.csrf(csrf->csrf.disable()).cors(Customizer.withDefaults()).headers(headers->headers.frameOptions(frame->frame.disable()))
                .authorizeHttpRequests(auth->auth
                        .requestMatchers("/api/youtube/oauth/callback").permitAll()
                        .requestMatchers("/admin","/settings","/analytics","/content","/api/admin/**","/api/settings/**","/api/analytics/**","/actuator/**").hasRole("ADMIN")
                        .requestMatchers("/api/youtube/**").hasRole("ADMIN")
                        .requestMatchers("/api/streamerbot/**").hasRole("ADMIN")
                        .requestMatchers("/api/tikfinity/**").hasRole("ADMIN")
                        .anyRequest().permitAll())
                .httpBasic(Customizer.withDefaults()).build();
    }
    @Bean UserDetailsService users(BrainRushProperties props){
        var encoder=PasswordEncoderFactories.createDelegatingPasswordEncoder();
        return new InMemoryUserDetailsManager(User.withUsername(props.admin().username()).password(encoder.encode(props.admin().password())).roles("ADMIN").build());
    }
}
