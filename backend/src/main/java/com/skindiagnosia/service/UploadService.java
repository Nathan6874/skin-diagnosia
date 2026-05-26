package com.skindiagnosia.service;

import com.skindiagnosia.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
@Slf4j
public class UploadService {

    @Value("${app.s3.bucket:skin-diagnosia}")
    private String bucket;

    public String uploadTemporaire(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("Photo requise pour l'analyse", HttpStatus.BAD_REQUEST);
        }
        String key = "analyses/temp/" + UUID.randomUUID() + "-" + file.getOriginalFilename();
        // TODO: upload vers S3/MinIO
        log.debug("Upload simulé vers {}/{}", bucket, key);
        return key;
    }

    public void supprimer(String photoUrl) {
        if (photoUrl == null) {
            return;
        }
        // TODO: suppression S3/MinIO (RGPD)
        log.debug("Suppression simulée: {}", photoUrl);
    }
}
