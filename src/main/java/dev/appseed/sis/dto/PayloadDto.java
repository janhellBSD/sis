package dev.appseed.sis.dto;

import java.util.List;

public record PayloadDto (
		List<RequestDataDto> requestData
		){

}
