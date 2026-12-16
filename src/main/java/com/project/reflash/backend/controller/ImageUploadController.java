package com.project.reflash.backend.controller;

import com.project.reflash.backend.auth.user_details.TeacherUserDetails;
import com.project.reflash.backend.repository.DeckRepository;
import com.project.reflash.backend.service.DemoUsageLimiter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;

@RestController
public class ImageUploadController {
    private final DeckRepository decks;
    private final DemoUsageLimiter limiter;
    private final String url, key, bucket;
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    public ImageUploadController(DeckRepository decks, DemoUsageLimiter limiter,
            @Value("${supabase.url}") String url, @Value("${supabase.service-key}") String key,
            @Value("${supabase.bucket}") String bucket) {
        this.decks=decks; this.limiter=limiter; this.url=url.replaceAll("/+$", ""); this.key=key; this.bucket=bucket;
    }
    @PreAuthorize("hasRole('TEACHER')")
    @PostMapping("/api/teacher/images")
    public Map<String, String> upload(@AuthenticationPrincipal TeacherUserDetails teacher,
            @RequestParam Integer deckId, @RequestParam MultipartFile file) {
        decks.getDeckByIdIfAccessibleByTeacher(deckId, teacher.getId())
                .orElseThrow(() -> new AccessDeniedException("Deck is not assigned to this teacher"));
        if (url.isBlank() || key.isBlank()) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Image uploads are not enabled on this demo. Text cards still work.");
        if (!url.matches("https://[a-z0-9-]+\\.supabase\\.co") || !bucket.matches("[a-zA-Z0-9_-]+"))
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Storage configuration is invalid.");
        if (file.isEmpty() || file.getSize()>2*1024*1024) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose an image smaller than 2 MB.");
        try {
            byte[] data=file.getBytes();
            String type=Objects.requireNonNullElse(file.getContentType(), "");
            boolean png=data.length>8 && Arrays.equals(Arrays.copyOf(data,8), new byte[]{(byte)137,80,78,71,13,10,26,10});
            boolean jpg=data.length>3 && data[0]==(byte)255 && data[1]==(byte)216 && data[2]==(byte)255;
            boolean webp=data.length>12 && new String(data,0,4,java.nio.charset.StandardCharsets.US_ASCII).equals("RIFF")
                    && new String(data,8,4,java.nio.charset.StandardCharsets.US_ASCII).equals("WEBP");
            String extension = type.equals("image/png") && png ? "png" : type.equals("image/jpeg") && jpg ? "jpg" : type.equals("image/webp") && webp ? "webp" : null;
            if (extension==null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only PNG, JPEG and WebP images are supported.");
            limiter.claimUpload();
            String path="deck-"+deckId+"/"+UUID.randomUUID()+"."+extension;
            var request=HttpRequest.newBuilder(URI.create(url+"/storage/v1/object/"+bucket+"/"+path))
                    .timeout(Duration.ofSeconds(20)).header("apikey", key).header("Authorization", "Bearer "+key)
                    .header("Content-Type",type).header("x-upsert","false").POST(HttpRequest.BodyPublishers.ofByteArray(data)).build();
            int status=client.send(request,HttpResponse.BodyHandlers.discarding()).statusCode();
            if (status<200 || status>=300) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Image storage is unavailable. Please try later.");
            return Map.of("url",url+"/storage/v1/object/public/"+bucket+"/"+path);
        } catch (ResponseStatusException ex) { throw ex;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt(); throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Upload interrupted.");
        } catch (Exception ex) { throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Image storage is unavailable. Please try later."); }
    }
}
