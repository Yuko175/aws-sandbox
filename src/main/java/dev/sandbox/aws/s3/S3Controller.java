package dev.sandbox.aws.s3;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class S3Controller {

	private final S3Service s3Service;

	@PostMapping(path = "/api/s3/upload", consumes = MediaType.APPLICATION_JSON_VALUE)
	public UploadResponse upload(@RequestBody UploadRequest request) {
		String key = s3Service.uploadText(request.title(), request.text());
		return new UploadResponse(s3Service.getBucket(), key);
	}

	public record UploadRequest(String title, String text) {
	}

	public record UploadResponse(String bucket, String key) {
	}
}
