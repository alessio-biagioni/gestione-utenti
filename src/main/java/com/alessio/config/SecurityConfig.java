package com.alessio.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

	@Bean
	SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http 
			.csrf(csrf -> csrf.disable())
			.cors(cors -> {})
			.authorizeHttpRequests(auth -> auth
					.requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
					
					.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

					.requestMatchers(HttpMethod.GET, "/utenti/**").hasAnyRole("USER", "ADMIN")
					.requestMatchers(HttpMethod.GET, "/utenti").hasAnyRole("USER", "ADMIN")
					.requestMatchers(HttpMethod.GET, "/utenti/search").hasAnyRole("USER", "ADMIN")
					.requestMatchers(HttpMethod.GET, "/utenti/fulltext").hasAnyRole("USER", "ADMIN")
		            .requestMatchers(HttpMethod.GET, "/utenti/searchExact").hasAnyRole("USER", "ADMIN")
					
					.requestMatchers(HttpMethod.POST, "/utenti").hasRole("ADMIN")
					.requestMatchers(HttpMethod.PUT, "/utenti/**").hasRole("ADMIN")
					.requestMatchers(HttpMethod.DELETE, "/utenti/**").hasRole("ADMIN")
					
					.anyRequest().authenticated()
			)
			.httpBasic(Customizer.withDefaults());
		
		return http.build();
	}
	
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	@Bean
	InMemoryUserDetailsManager userDetailsService(PasswordEncoder encoder) {
		UserDetails admin = User.builder()
				                .username("admin")
				                .password(encoder.encode("admin123"))
				                .roles("ADMIN")
				                .build();
		
		UserDetails user = User.builder()
							   .username("user")
							   .password(encoder.encode("user123"))
							   .roles("USER")
							   .build();
		
		return new InMemoryUserDetailsManager(admin, user);
	}
	
	@Bean
	CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.addAllowedOriginPattern("*");   // permette tutte le origini (anche origin:null)
        config.addAllowedMethod("*");
        config.addAllowedHeader("*");
        config.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return source;
    }
}
