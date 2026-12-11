package dev.appseed.sis.dto;

public record NotificationPayload (
		String externalId,
		NotificationTypes type,
		NotificationStages stage,
        Integer totalPackages,
        String packageData,
        String manifestUrl,
        String message
		){
	
	
	public enum NotificationTypes {
		NOTIFICATION,
		FILE,
		MANIFEST
	}
	
	public enum NotificationStages {
		REQUEST,
		VERIFICATION,
		DOWNLOAD
	}

}
