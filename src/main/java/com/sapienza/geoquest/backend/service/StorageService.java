package com.sapienza.geoquest.backend.service;

import com.google.cloud.storage.Blob;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class StorageService {

    private final Storage storage =
            StorageOptions.getDefaultInstance().getService();

    @Value("${google.cloud.storage.bucket:geoquest-photos}")
    private String bucketName;

    public String upload(
            MultipartFile file,
            String objectName
    ) throws IOException {

        BlobId blobId =
                BlobId.of(bucketName, objectName);

        BlobInfo blobInfo =
                BlobInfo.newBuilder(blobId)
                        .setContentType(
                                file.getContentType() != null
                                        ? file.getContentType()
                                        : "image/jpeg"
                        )
                        .build();

        storage.create(
                blobInfo,
                file.getBytes()
        );

        return objectName;
    }

    public byte[] download(
            String objectName
    ) {

        Blob blob =
                storage.get(
                        BlobId.of(
                                bucketName,
                                objectName
                        )
                );

        if (blob == null) {
            throw new RuntimeException(
                    "Photo not found in Cloud Storage: "
                            + objectName
            );
        }

        return blob.getContent();
    }

    public void delete(
            String objectName
    ) {

        storage.delete(
                BlobId.of(
                        bucketName,
                        objectName
                )
        );
    }
}