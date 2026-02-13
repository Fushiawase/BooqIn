package fr.uge.booqin.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@Order(2)
public class LightSecurityConfig {

    @Bean
    public SecurityFilterChain lightFilterChain(HttpSecurity http) throws Exception {
        return http.securityMatcher("/web/**").authorizeHttpRequests(authorizeRequests -> authorizeRequests.requestMatchers("/web", "/web/register").permitAll().anyRequest().authenticated()).formLogin(login -> login.loginPage("/web/login").failureUrl("/web/login?error=true").successHandler((request, response, authentication) -> {
            var username = authentication.getName();
            request.getSession().setAttribute("USERNAME", username);
            response.sendRedirect(request.getContextPath() + "/web");
        }).permitAll()).build();
    }
}