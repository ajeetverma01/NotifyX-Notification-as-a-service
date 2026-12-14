package notifyx_backend.service;

import notifyx_backend.dto.ApiKeyRes;
import notifyx_backend.entity.ApiKey;
import notifyx_backend.entity.Application;
import notifyx_backend.entity.User;
import notifyx_backend.exception.ApiKeyNotFoundException;
import notifyx_backend.exception.ApplicationNotFoundException;
import notifyx_backend.exception.UserNotFoundException;
import notifyx_backend.repository.ApiKeyRepository;
import notifyx_backend.repository.ApplicationRepository;
import notifyx_backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;

@Service
public class ApiKeyService {

    private final ApiKeyRepository apiKeyRepository;
    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    public ApiKeyService(
            ApiKeyRepository apiKeyRepository,
            ApplicationRepository applicationRepository,
            UserRepository userRepository) {
        this.apiKeyRepository = apiKeyRepository;
        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
    }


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


    public ApiKeyRes createApiKey(Long appId, String email, String name){
        User user = userRepository.findByEmail(email).orElseThrow(()->new UserNotFoundException("User not found."));
        Application app = applicationRepository.findByIdAndUserId(appId, user.getId()).orElseThrow(()->new ApplicationNotFoundException("Application not found"));
        String rawKey = generateApiKey();
        String keyHash = hashApiKey(rawKey);
        String keyPrefix = rawKey.substring(0,12);

        ApiKey apiKey = new ApiKey();
        apiKey.setName(name);
        apiKey.setKeyHash(keyHash);
        apiKey.setKeyPrefix(keyPrefix);
        apiKey.setApplication(app);

        ApiKey savedApiKey = apiKeyRepository.save(apiKey);

        return new ApiKeyRes(
                savedApiKey.getId(),
                savedApiKey.getName(),
                rawKey,
                savedApiKey.getKeyPrefix(),
                savedApiKey.isRevoked(),
                savedApiKey.getCreatedAt()
        );

    }


    public List<ApiKeyRes> getApiKeys(Long appId, String email){
        User user = userRepository.findByEmail(email).orElseThrow(()->new UserNotFoundException("User not found."));
        Application app = applicationRepository.findByIdAndUserId(appId, user.getId()).orElseThrow(()->new ApplicationNotFoundException("Application not found"));

        return apiKeyRepository.findAllByApplicationId(app.getId())
                .stream()
                .map(apiKey -> new ApiKeyRes(
                        apiKey.getId(),
                        apiKey.getName(),
                        null,
                        apiKey.getKeyPrefix(),
                        apiKey.isRevoked(),
                        apiKey.getCreatedAt()
                ))
                .toList();
    }

    public void revokeApiKey(Long appId, Long apiKeyId, String email){
        User user = userRepository.findByEmail(email).orElseThrow(()->new UserNotFoundException("User not found."));
        Application app = applicationRepository.findByIdAndUserId(appId, user.getId()).orElseThrow(()->new ApplicationNotFoundException("Application not found"));
        ApiKey apiKey = apiKeyRepository.findById(apiKeyId).orElseThrow(() -> new ApiKeyNotFoundException("API key not found"));

        if(!apiKey.getApplication().getId().equals(app.getId())){
            throw new ApiKeyNotFoundException("API key not found");
        }

        apiKey.setRevoked(true);
        apiKeyRepository.save(apiKey);
    }

    public Optional<ApiKey> validateApiKey(String rawApi){
        String keyHash = hashApiKey(rawApi);
        return apiKeyRepository.findByKeyHashAndRevokedFalse(keyHash);
    }

}
