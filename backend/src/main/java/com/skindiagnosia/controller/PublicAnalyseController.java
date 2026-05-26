package com.skindiagnosia.controller;

import com.skindiagnosia.model.dto.AnalyseFormRequest;
import com.skindiagnosia.model.dto.AnalyseResultat;
import com.skindiagnosia.service.AnalysePeauService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicAnalyseController {

    private final AnalysePeauService analysePeauService;

    @PostMapping(value = "/analyse", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AnalyseResultat> analyser(
            @RequestParam("photo") MultipartFile photo,
            @RequestParam(value = "nomComplet", required = false) String nomComplet,
            @RequestParam(value = "email", required = false) String email,
            @RequestParam(value = "whatsapp", required = false) String whatsapp,
            @RequestParam(value = "anonyme", defaultValue = "false") boolean anonyme,
            @RequestParam(value = "envoiEmail", defaultValue = "false") boolean envoiEmail,
            @RequestParam(value = "envoiWhatsapp", defaultValue = "false") boolean envoiWhatsapp,
            @RequestParam(value = "age", required = false) Integer age,
            @RequestParam(value = "typePeau", required = false) String typePeau) {

        AnalyseFormRequest form = AnalyseFormRequest.builder()
                .nomComplet(nomComplet)
                .email(email)
                .whatsapp(whatsapp)
                .anonyme(anonyme)
                .envoiEmail(envoiEmail)
                .envoiWhatsapp(envoiWhatsapp)
                .age(age)
                .typePeau(typePeau)
                .build();

        return ResponseEntity.ok(analysePeauService.analyserPublic(form, photo));
    }
}
