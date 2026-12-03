package com.Space_Movie.Movie.service;

import java.io.IOException;
import java.util.Map;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ImgBBService {

    private static final long MAX_BYTES = 5L * 1024 * 1024;

    @Value("${app.imgbb.api-key:}")
    private String apiKey;

    private final RestClient restClient = RestClient.create();

    @SuppressWarnings("unchecked")
    public String subir(MultipartFile archivo) {

        if (apiKey == null || apiKey.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "El servicio de imágenes no está configurado.");
        }

        if (archivo == null || archivo.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "No se recibió ninguna imagen.");
        }

        String tipo = archivo.getContentType();
        if (tipo == null || !(tipo.equals("image/jpeg")
                || tipo.equals("image/png")
                || tipo.equals("image/webp"))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Solo se permiten JPG, PNG o WebP.");
        }

        if (archivo.getSize() > MAX_BYTES) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "La imagen no debe superar los 5 MB.");
        }

                try {
            byte[] bytes = archivo.getBytes();
            String nombre = archivo.getOriginalFilename() != null
                    ? archivo.getOriginalFilename()
                    : "poster.jpg";

            ByteArrayResource recurso = new ByteArrayResource(bytes) {
                @Override
                public String getFilename() {
                    return nombre;
                }
            };

            MultiValueMap<String, Object> cuerpo = new LinkedMultiValueMap<>();
            cuerpo.add("image", recurso);

            Map<String, Object> respuesta = restClient.post()
                    .uri("https://api.imgbb.com/1/upload?key={key}", apiKey.trim())
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(cuerpo)
                    .retrieve()
                    .body(Map.class);

            Object data = respuesta != null ? respuesta.get("data") : null;
            if (data instanceof Map<?, ?> mapa && mapa.get("url") instanceof String url) {
                return url;
            }

            log.error("ImgBB respondió sin una URL en 'data'.");
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "ImgBB no devolvió una URL válida.");

                } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "No se pudo leer la imagen.");
        } catch (ResponseStatusException e) {
            throw e;
                } catch (RestClientResponseException e) {
            String cuerpoError = e.getResponseBodyAsString();
            log.error("ImgBB respondió {}: {}", e.getStatusCode(), cuerpoError);

            String motivo = "sin detalle";
            java.util.regex.Matcher m = java.util.regex.Pattern
                    .compile("\"message\"\\s*:\\s*\"([^\"]+)\"")
                    .matcher(cuerpoError);
            if (m.find()) {
                motivo = m.group(1);
            }

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "ImgBB rechazó la subida (código "
                            + e.getStatusCode().value() + "): " + motivo);
        } catch (Exception e) {
            log.error("Error al subir a ImgBB: {}", e.getClass().getSimpleName());
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "No se pudo subir la imagen a ImgBB.");
        }
    }
}
