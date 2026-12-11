package dev.appseed.sis.service;

import org.springframework.stereotype.Service;

import dev.appseed.sis.dao.AccessTokenDao;
import dev.appseed.sis.dto.AccessTokenListDto;
import dev.appseed.sis.security.InvalidTokenException;
import dev.appseed.sis.security.SentinelPrincipal;

@Service
public class TokenService {
	private final AccessTokenDao accessTokenDao;
    private final TokenHashService tokenHashService;

    public TokenService(
    		AccessTokenDao accessTokenDao,
            TokenHashService tokenHashService) {

        this.accessTokenDao = accessTokenDao;
        this.tokenHashService = tokenHashService;
    }

    public SentinelPrincipal authenticate(String token) {
        if (token == null || token.isBlank()) {
            throw new InvalidTokenException("Token is empty");
        }

        String tokenHash = tokenHashService.hash(token);

        Boolean isValid = accessTokenDao.getCallbackAccessByHash(tokenHash);

        if (!isValid) {
            throw new InvalidTokenException("Invalid token");
        }
        
        return new SentinelPrincipal(
        		tokenHash
        );
    }
    
  
}
