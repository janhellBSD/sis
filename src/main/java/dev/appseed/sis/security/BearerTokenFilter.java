package dev.appseed.sis.security;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import dev.appseed.sis.service.TokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class BearerTokenFilter extends OncePerRequestFilter{
	private final TokenService tokenService;
	
	public BearerTokenFilter(TokenService tokenService) {
		this.tokenService = tokenService;
		
	}
	
	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {

	    return !request.getServletPath()
	            .startsWith("/sis/v1/callbacks/sentinel");
	}
	
	@Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {
		
		//Extraer el token
		String authorization = request.getHeader("Authorization");
		

		//validar que existe		
		if (authorization == null ||
			    !authorization.startsWith("Bearer ")) {
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			return;
		}
			
		
		try {
		    String token = authorization.substring(7);
		    
		    SentinelPrincipal principal = tokenService.authenticate(token) ;
		    
		    List<SimpleGrantedAuthority> authorities =
		            List.of(new SimpleGrantedAuthority("SENTINEL_CALLBACK"));
		    
		    Authentication authentication =
		            new UsernamePasswordAuthenticationToken(
		            		"SENTINEL",
		                    null,
		                    authorities);

		    SecurityContextHolder.getContext()
		            .setAuthentication(authentication);
		    
		    filterChain.doFilter(request, response);
		} catch (InvalidTokenException e) {
		    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		} finally {
		    SecurityContextHolder.clearContext();
		}
    }
}
