package dev.appseed.sis.security;

import java.io.Serializable;

public class SentinelPrincipal implements Serializable {
    private final String tokenHash;
    
	public String getTokenHash() {
		return tokenHash;
	}
	public SentinelPrincipal(
            String tokenHash
            ) {
        this.tokenHash = tokenHash;
    }
}
