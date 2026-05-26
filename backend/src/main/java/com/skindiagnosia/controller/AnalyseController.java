package com.skindiagnosia.controller;

import com.skindiagnosia.model.dto.AnalyseResultat;
import com.skindiagnosia.model.entity.AnalysePeau;
import com.skindiagnosia.security.UserPrincipal;
import com.skindiagnosia.service.AnalysePeauService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class AnalyseController {

    private final AnalysePeauService analysePeauService;

    @PostMapping(value = "/analyse", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AnalyseResultat> analyser(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam("photo") MultipartFile photo,
            @RequestParam(value = "age", required = false) Integer age,
            @RequestParam(value = "typePeau", required = false) String typePeau) {
        return ResponseEntity.ok(analysePeauService.analyser(principal.getId(), photo, age, typePeau));
    }

    @GetMapping("/historique")
    public ResponseEntity<List<AnalysePeau>> historique(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(analysePeauService.historique(principal.getId()));
    }
}
