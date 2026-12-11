package com.inno.userservice.security;

import com.inno.userservice.repository.PaymentCardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component("accessChecker")
@RequiredArgsConstructor
public class AccessChecker {

    private final PaymentCardRepository paymentCardRepository;

    public boolean isSelf(Long userId) {
        Long currentUserId = findCurrentUserId();
        return currentUserId != null && Objects.equals(currentUserId, userId);
    }

    public boolean ownsCard(Long cardId) {
        Long currentUserId = findCurrentUserId();
        if (currentUserId == null) {
            return false;
        }

        return paymentCardRepository.findOwnerIdById(cardId)
                .map(ownerId -> Objects.equals(ownerId, currentUserId))
                .orElse(false);
    }

    private Long findCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt
                && jwt.getClaim("userId") instanceof Number userId) {

            return userId.longValue();
        }

        return null;
    }
}
