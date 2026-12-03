package com.Space_Movie.Movie.controller;

import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.Space_Movie.Movie.service.ImgBBService;

@RestController
@RequestMapping("/api/v1/uploads")
public class UploadController {

    private final ImgBBService imgBBService;

    public UploadController(ImgBBService imgBBService) {
        this.imgBBService = imgBBService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, String>> subir(
            @RequestParam("archivo") MultipartFile archivo) {
        try {
            String url = imgBBService.subir(archivo);
            return ResponseEntity.ok(Map.of("url", url));
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .body(Map.of("mensaje", e.getReason() != null
                            ? e.getReason() : "Error al subir la imagen."));
        }
    }
}
