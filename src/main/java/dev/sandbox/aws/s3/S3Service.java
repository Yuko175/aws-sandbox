package dev.sandbox.aws.s3;

import java.nio.charset.StandardCharsets;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CreateBucketConfiguration;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

@Service
public class S3Service {

	private final S3Client s3Client;
	@Getter
    private final String bucket;
	private final String region;

	public S3Service(
			S3Client s3Client,
			@Value("${aws.s3.bucket}") String bucket,
			@Value("${aws.region}") String region) {
		this.s3Client = s3Client;
		this.bucket = bucket;
		this.region = region;
	}

	public String uploadText(String title, String text) {
		if (title == null || title.isBlank() || title.equals(".") || title.equals("..")
				|| title.contains("/") || title.contains("\\")
				|| title.chars().anyMatch(Character::isISOControl)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "title must be a valid file name");
		}
		if (text == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "text is required");
		}

		String objectKey = title + ".txt";
		ensureBucketExists();
		s3Client.putObject(
				PutObjectRequest.builder()
						.bucket(bucket)
						.key(objectKey)
						.contentType("text/plain; charset=UTF-8")
						.build(),
				RequestBody.fromString(text, StandardCharsets.UTF_8));
		return objectKey;
	}

    private void ensureBucketExists() {
		try {
			s3Client.headBucket(HeadBucketRequest.builder().bucket(bucket).build());
		} catch (S3Exception exception) {
			if (exception.statusCode() != 404) {
				throw exception;
			}
			s3Client.createBucket(CreateBucketRequest.builder()
					.bucket(bucket)
					.createBucketConfiguration(CreateBucketConfiguration.builder()
							.locationConstraint(region)
							.build())
					.build());
		}
	}
}
