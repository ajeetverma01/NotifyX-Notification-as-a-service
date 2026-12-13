package notifyx_backend.service;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class ApiKeyService {
    private final SecureRandom random = new SecureRandom();
    public String generateApiKey(){
        byte[] randomBytes = new byte[32];
        random.nextBytes(randomBytes);

        String secret = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        return "nx_live_" + secret;
    }

    public String hashApiKey(String key){
        try{
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(key.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }
}
