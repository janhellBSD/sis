package dev.appseed.sis.service;

import org.springframework.stereotype.Service;

import dev.appseed.sis.dao.AccessTokenDao;
import dev.appseed.sis.dto.AccessTokenListDto;
import dev.appseed.sis.security.InvalidTokenException;
import dev.appseed.sis.security.SentinelPrincipal;

@Service
public class SetupService {
	private final AccessTokenDao accessTokenDao;
    private final TokenHashService tokenHashService;

    public SetupService(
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

        Boolean isValid = accessTokenDao.getSetupAccessByHash(tokenHash);

        if (!isValid) {
            throw new InvalidTokenException("Invalid token");
        }
        
        return new SentinelPrincipal(
        		tokenHash
        );
    }
    
    public AccessTokenListDto generateKeyPair() {
		String token = tokenHashService.generateSecureToken();
		return new AccessTokenListDto(token, tokenHashService.hash(token));
	}
}
