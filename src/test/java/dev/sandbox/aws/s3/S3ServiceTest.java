package dev.sandbox.aws.s3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;

class S3ServiceTest {

	@Test
	void uploadsTextAsUtf8TxtObject() throws Exception {
		S3Client s3Client = org.mockito.Mockito.mock(S3Client.class);
		when(s3Client.headBucket(any(HeadBucketRequest.class)))
				.thenReturn(HeadBucketResponse.builder().build());
		when(s3Client.putObject(any(PutObjectRequest.class), any(RequestBody.class)))
				.thenReturn(PutObjectResponse.builder().build());
		S3Service service = new S3Service(s3Client, "sandbox-bucket", "ap-northeast-1");

		String key = service.uploadText("タイトル", "こんにちは");

		assertEquals("タイトル.txt", key);
		ArgumentCaptor<PutObjectRequest> requestCaptor = ArgumentCaptor.forClass(PutObjectRequest.class);
		ArgumentCaptor<RequestBody> bodyCaptor = ArgumentCaptor.forClass(RequestBody.class);
		verify(s3Client).putObject(requestCaptor.capture(), bodyCaptor.capture());
		assertEquals("sandbox-bucket", requestCaptor.getValue().bucket());
		assertEquals("タイトル.txt", requestCaptor.getValue().key());
		assertEquals("text/plain; charset=UTF-8", requestCaptor.getValue().contentType());
		try (var stream = bodyCaptor.getValue().contentStreamProvider().newStream()) {
			assertEquals("こんにちは", new String(stream.readAllBytes(), StandardCharsets.UTF_8));
		}
	}
}
