package com.sapienza.geoquest.backend.service;

import com.google.cloud.storage.Blob;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StorageServiceTest {

    @Mock
    private Storage storage;

    @Mock
    private Blob blob;

    @InjectMocks
    private StorageService storageService;

    private final String bucketName = "geoquest-test-photos";

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(storageService, "bucketName", bucketName);
        ReflectionTestUtils.setField(storageService, "storage", storage);
    }

    @Test
    void shouldUploadFile() throws IOException {
        MultipartFile file = new MockMultipartFile(
                "photo",
                "test.jpg",
                "image/jpeg",
                "image-content".getBytes()
        );

        String objectName = "missions/1/test.jpg";

        when(storage.create(
                any(BlobInfo.class),
                any(byte[].class)
        )).thenReturn(blob);

        String result = storageService.upload(file, objectName);

        assertEquals(objectName, result);

        verify(storage).create(
                argThat(blobInfo ->
                        blobInfo.getBlobId().getBucket().equals(bucketName)
                                && blobInfo.getBlobId().getName().equals(objectName)
                                && "image/jpeg".equals(blobInfo.getContentType())
                ),
                eq("image-content".getBytes())
        );
    }

    @Test
    void shouldUseDefaultContentTypeWhenFileContentTypeIsNull() throws IOException {
        MultipartFile file = new MockMultipartFile(
                "photo",
                "test.jpg",
                null,
                "image-content".getBytes()
        );

        String objectName = "missions/1/test.jpg";

        when(storage.create(
                any(BlobInfo.class),
                any(byte[].class)
        )).thenReturn(blob);

        String result = storageService.upload(file, objectName);

        assertEquals(objectName, result);

        verify(storage).create(
                argThat(blobInfo ->
                        "image/jpeg".equals(blobInfo.getContentType())
                ),
                any(byte[].class)
        );
    }

    @Test
    void shouldPropagateIOExceptionWhenReadingFile() throws IOException {
        MultipartFile file = mock(MultipartFile.class);

        when(file.getContentType()).thenReturn("image/jpeg");
        when(file.getBytes()).thenThrow(new IOException("Cannot read file"));

        IOException exception = assertThrows(
                IOException.class,
                () -> storageService.upload(file, "missions/1/test.jpg")
        );

        assertEquals("Cannot read file", exception.getMessage());

        verify(storage, never()).create(
                any(BlobInfo.class),
                any(byte[].class)
        );
    }

    @Test
    void shouldDownloadFile() {
        String objectName = "missions/1/test.jpg";
        byte[] expectedContent = "image-content".getBytes();

        when(storage.get(BlobId.of(bucketName, objectName)))
                .thenReturn(blob);
        when(blob.getContent()).thenReturn(expectedContent);

        byte[] result = storageService.download(objectName);

        assertArrayEquals(expectedContent, result);

        verify(storage).get(BlobId.of(bucketName, objectName));
        verify(blob).getContent();
    }

    @Test
    void shouldThrowWhenDownloadingNonExistingFile() {
        String objectName = "missions/1/missing.jpg";

        when(storage.get(BlobId.of(bucketName, objectName)))
                .thenReturn(null);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> storageService.download(objectName)
        );

        assertEquals(
                "Photo not found in Cloud Storage: " + objectName,
                exception.getMessage()
        );

        verify(storage).get(BlobId.of(bucketName, objectName));
    }

    @Test
    void shouldDeleteFile() {
        String objectName = "missions/1/test.jpg";

        when(storage.delete(BlobId.of(bucketName, objectName)))
                .thenReturn(true);

        storageService.delete(objectName);

        verify(storage).delete(BlobId.of(bucketName, objectName));
    }

    @Test
    void shouldHandleDeleteWhenFileDoesNotExist() {
        String objectName = "missions/1/missing.jpg";

        when(storage.delete(BlobId.of(bucketName, objectName)))
                .thenReturn(false);

        assertDoesNotThrow(() -> storageService.delete(objectName));

        verify(storage).delete(BlobId.of(bucketName, objectName));
    }
}