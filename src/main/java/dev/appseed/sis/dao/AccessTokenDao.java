package dev.appseed.sis.dao;

import java.sql.Types;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import dev.appseed.sis.dto.AccessTokenListDto;

@Repository
public class AccessTokenDao {
	private final String heinekenSetupToken;
	private final String heinekenCallbackToken;
	
	public AccessTokenDao( 
			@Value("${heineken.setup.token}") String heinekenSetupToken,
			@Value("${heineken.callback.token}") String heinekenCallbackToken			
			) {
		this.heinekenSetupToken = heinekenSetupToken;
		this.heinekenCallbackToken = heinekenCallbackToken;
	}
	
	
	public Boolean getSetupAccessByHash (
            String tokenHash
    ) {
        return  tokenHash.compareTo(this.heinekenSetupToken) == 0;
    }
	
	public Boolean getCallbackAccessByHash (
            String tokenHash
    ) {
        return  tokenHash.compareTo(this.heinekenCallbackToken) == 0;
    }
	
}
