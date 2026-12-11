package dev.appseed.sis.service;

import java.net.URI;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import dev.appseed.sis.dao.SisDao;
import dev.appseed.sis.dto.NotificationPayload;
import dev.appseed.sis.dto.PayloadDto;
import dev.appseed.sis.dto.RequestDataDto;

@Service
public class SisService {
	private final SisDao sisDao;
	private String sentinelCfdiRequestUrl;
	private final RestClient restClient;
	
	public SisService(SisDao sisDao,
			RestClient restClient,
			@Value("${sentinel.cfdi-request.url}") String sentinelCfdiRequestUrl
			) {
		this.sisDao = sisDao;
		this.restClient = restClient;
		this.sentinelCfdiRequestUrl = sentinelCfdiRequestUrl;
	}
	
	
	public void claimPendingRequest(){
		
		List<String> candidates = sisDao.claimPendingRequest(10);
		
		for (String uuid: candidates) {
			System.out.println ("Intentando reclamar uuid: " + uuid);
			if (!sisDao.claimRequest(uuid)) {
				System.out.println ("No fue posible reclamar uuid: " + uuid);
		        continue;
			}
			
			process(uuid);
		}
	}
	
	public void process(String uuid) {
		String token = sisDao.getDataForDownloadProcessing(uuid);
		
		RequestDataDto request = new RequestDataDto(uuid, "UUID", uuid);
		
		ResponseEntity<String> response = sendHttp(token, request);
		
		try {
			if ( Arrays.asList(200, 204).contains(response.getStatusCode().value()) ) {
				sisDao.saveCompleteRequest(uuid, 1);
		    }
			throw new Exception( String.valueOf( response.getStatusCode().value()) + " - " + response.getBody() );
		}catch (RestClientResponseException e) {
			
			// REIVSAR AQUI el manejo del error porque originalmente se proponía Exception en lugar de RuntimeException
			/*
			throw new RuntimeException(
		            e.getStatusCode().value()
		            + " - "
		            + e.getResponseBodyAsString(), e
		        );
			*/
			handleProcessingError(uuid,  response.getStatusCode().value() ,  e);
		}catch(Exception e) {
			handleProcessingError(uuid, response.getStatusCode().value(), e);
		}
	}
	
	private ResponseEntity<String> sendHttp(String token, RequestDataDto request) {
		URI uri = UriComponentsBuilder
	        .fromUriString(this.sentinelCfdiRequestUrl)
	        .build()
	        .toUri();

		PayloadDto payload = new PayloadDto(List.of(request));
		
		
	    return restClient.post()
    		.uri(uri)
	        .headers( headers -> {
	        				headers.setBearerAuth(
	        						token
    						);
	        		})
	        .contentType(MediaType.APPLICATION_JSON)
	        .body(payload)
	        .retrieve()
	        .toEntity(String.class);
	}
	
	private void handleProcessingError(String uuid, Integer statusCode, Throwable ex) {
	    Throwable cause = ex;

	    while (cause.getCause() != null) {
	        cause = cause.getCause();
	    }
	    
	    System.out.println(cause.getMessage());
	    
	    sisDao.saveProcessingRequestError (
	    		uuid,
	    		"statusCode: " + String.valueOf( statusCode ) + " > " + cause.getMessage()
	    );
	}
	
	public void saveSentinelResponse(NotificationPayload payload) {
		if ( payload.type().FILE == NotificationPayload.NotificationTypes.FILE) {
			sisDao.saveSentinelResponse( payload.externalId(), Base64.getDecoder().decode( payload.packageData()));
		}else if ( payload.type().NOTIFICATION == NotificationPayload.NotificationTypes.NOTIFICATION ) {
			sisDao.saveProcessingRequestError (
				payload.externalId(),
				payload.stage().name() + ">" + payload.message()
			);
		}
	}
}
