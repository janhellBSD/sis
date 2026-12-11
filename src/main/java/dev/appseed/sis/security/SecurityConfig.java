package dev.appseed.sis.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
	private final BearerTokenFilter bearerTokenFilter;
	private final SetupTokenFilter setupTokenFilter;
	
	public SecurityConfig(BearerTokenFilter bearerTokenFilter,
			SetupTokenFilter setupTokenFilter
			) {
		this.bearerTokenFilter = bearerTokenFilter;
		this.setupTokenFilter = setupTokenFilter;
    }
	
	
	
	 @Bean
	    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

	        http
	            .csrf(csrf -> csrf.disable())
	            .formLogin(form -> form.disable())
	            .logout(logout -> logout.disable())
	            .httpBasic(httpBasic -> httpBasic.disable())

	            .sessionManagement(session ->
	                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

	            .authorizeHttpRequests(auth -> auth
            		.requestMatchers(
            				HttpMethod.POST, 
            				"/sis/v1/credentials")
            		.hasAuthority("CREDENTIAL_SETUP")
            		
	                .requestMatchers(
	                		HttpMethod.POST,
	                        "/sis/v1/callbacks/sentinel/**"
            		).hasAuthority("SENTINEL_CALLBACK")

	                .anyRequest().denyAll()
	            )

	            .addFilterBefore(
	                   setupTokenFilter,
	                   BasicAuthenticationFilter.class)

	            .addFilterBefore(
	                   bearerTokenFilter,
	                   BasicAuthenticationFilter.class);

	        return http.build();

	    }

}
