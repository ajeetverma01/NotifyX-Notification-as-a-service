package notifyx_backend.service;

import notifyx_backend.entity.RefreshToken;
import notifyx_backend.entity.User;
import notifyx_backend.repository.RefreshTokenRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import notifyx_backend.exception.InvalidRefreshTokenException;
import java.util.Optional;

import notifyx_backend.dto.RefreshTokenResponse;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            JwtService jwtService) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
    }

    public String createRefreshToken(User user) {

        String rawToken = jwtService.generateRefreshToken();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setTokenHash(
                jwtService.hashRefreshToken(rawToken)
        );
        refreshToken.setUser(user);
        refreshToken.setExpiresAt(
                LocalDateTime.now().plusDays(7)
        );
        refreshToken.setRevoked(false);

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    @Transactional
    public RefreshTokenResponse refreshToken(String rawToken) {

        String tokenHash = jwtService.hashRefreshToken(rawToken);

        RefreshToken existingToken = refreshTokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new InvalidRefreshTokenException("Invalid refresh token")
                );

        if (existingToken.isRevoked() ||
                existingToken.getExpiresAt().isBefore(LocalDateTime.now())) {

            throw new InvalidRefreshTokenException(
                    "Refresh token is expired or revoked"
            );
        }

        User user = existingToken.getUser();

        existingToken.setRevoked(true);
        refreshTokenRepository.save(existingToken);

        String newRefreshToken = createRefreshToken(user);

        String newAccessToken =
                jwtService.generateAccessToken(user.getEmail());

        return new RefreshTokenResponse(
                newAccessToken,
                newRefreshToken
        );
    }

    @Transactional
    public void logout(String rawToken, String email) {

        String tokenHash = jwtService.hashRefreshToken(rawToken);

        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new InvalidRefreshTokenException("Invalid refresh token")
                );

        if (!refreshToken.getUser().getEmail().equals(email)) {
            throw new InvalidRefreshTokenException("Invalid refresh token");
        }

        refreshToken.setRevoked(true);

        refreshTokenRepository.save(refreshToken);
    }
}
