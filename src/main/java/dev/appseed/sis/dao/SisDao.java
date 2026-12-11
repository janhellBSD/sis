package dev.appseed.sis.dao;

import java.sql.Types;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;


@Repository
public class SisDao {
	private final JdbcTemplate jdbcTemplate;
	
	private final SimpleJdbcCall claimPendingRequestCall;
	private final SimpleJdbcCall claimRequestCall;
	private final SimpleJdbcCall getDataForProcessingCall;
	private final SimpleJdbcCall saveCompleteRequestCall;
	private final SimpleJdbcCall saveRequestProcessingErrorCall;
	private final SimpleJdbcCall saveSentinelResponseCall;
	
	public SisDao(JdbcTemplate jdbcTemplate,
			@Value("${heineken.datasource.schema}") String schema
			) {
		this.jdbcTemplate = jdbcTemplate;
		
		
		this.claimPendingRequestCall = new SimpleJdbcCall(jdbcTemplate)
				.withCatalogName(schema)
        		.withProcedureName("sis_claim_pending_request")
        		.declareParameters(
        				new SqlParameter("p_number_of_records", Types.INTEGER )
                        )
        		.returningResultSet("rs", 
        				(rs, rowNum) -> rs.getString("uuid")
        				);
		
		this.claimRequestCall = new SimpleJdbcCall(jdbcTemplate)
				.withCatalogName(schema)
        		.withProcedureName("sis_claim_request")
        		.declareParameters(
        				new SqlParameter("p_uuid", Types.VARCHAR ),
        				new SqlOutParameter("o_claimed", Types.BIT )
                        );
		
		this.getDataForProcessingCall = new SimpleJdbcCall(jdbcTemplate)
				.withCatalogName(schema)
        		.withProcedureName("sis_get_data_for_request_processing")
        		.declareParameters(
        				new SqlParameter("p_uuid", Types.VARCHAR )
                        )
        		.returningResultSet("rs", 
        				(rs, rowNum) -> rs.getString("tokensentinel")
        				);
		
		this.saveCompleteRequestCall = new SimpleJdbcCall(jdbcTemplate)
				.withCatalogName(schema)
        		.withProcedureName("sis_save_complete_request")
        		.declareParameters(
        				new SqlParameter("p_uuid", Types.VARCHAR ),
        				new SqlParameter("p_processing_code", Types.INTEGER )
                        );
		
		this.saveRequestProcessingErrorCall = new SimpleJdbcCall(jdbcTemplate)
				.withCatalogName(schema)
        		.withProcedureName("sis_save_request_processing_error")
        		.declareParameters(
        				new SqlParameter("p_uuid", Types.VARCHAR ),
        				new SqlParameter("p_processing_message", Types.VARCHAR )
                        );
		
		this.saveSentinelResponseCall = new SimpleJdbcCall(jdbcTemplate)
				.withCatalogName(schema)
        		.withProcedureName("sis_save_sentinel_response")
        		.declareParameters(
        				new SqlParameter("p_uuid", Types.VARCHAR ),
        				new SqlParameter("p_cfdi", Types.BLOB )
                        );
		
	}
	
	
	public List<String> claimPendingRequest ( Integer numberOfRecords ) {
    	Map<String, Object> out = claimPendingRequestCall.execute(
                new MapSqlParameterSource()
                .addValue("p_number_of_records", numberOfRecords )
            );
    	
    	@SuppressWarnings("unchecked")
    	List<String> uuids = (List<String>) out.get("rs");
    	
    	return uuids;
    }
	
	public Boolean claimRequest (
			String uuid
    ) {
    	Map<String, Object> out = claimRequestCall.execute(
                new MapSqlParameterSource()
                .addValue("p_uuid", uuid )
            );
    	
    	return (Boolean)(out.get("o_claimed"));
	}	
	
	
	public String getDataForDownloadProcessing (
			String uuid
    ) {
    	Map<String, Object> out = getDataForProcessingCall.execute(
                new MapSqlParameterSource()
                .addValue("p_uuid", uuid )
            );
    	
    	@SuppressWarnings("unchecked")
    	List<String> list = (List<String>) out.get("rs");
    	
        return list.isEmpty() ? null : list.get(0);
	}
	
	public void saveCompleteRequest (
			String uuid ,
			Integer processing_code
    ) {
    	Map<String, Object> out = saveCompleteRequestCall.execute(
                new MapSqlParameterSource()
                .addValue("p_uuid", uuid )
                .addValue("p_processing_code", processing_code )
            );
    	
	}
	
	public void saveProcessingRequestError (
			String uuid,
			String processingMessage
    ) {
    	Map<String, Object> out = saveRequestProcessingErrorCall.execute(
                new MapSqlParameterSource()
                .addValue("p_uuid", uuid )
                .addValue("p_processing_message", processingMessage )
            );
    	
	}
	
	public void saveSentinelResponse (
			String uuid,
			byte[] cfdi
    ) {
    	Map<String, Object> out = saveSentinelResponseCall.execute(
                new MapSqlParameterSource()
                .addValue("p_uuid", uuid )
                .addValue("p_cfdi", cfdi )
            );
    	
	}
}
