package com.subtracker.api.subscription;

import com.subtracker.api.category.repository.CategoryRepository;
import com.subtracker.api.shared.exception.ResourceNotFoundException;
import com.subtracker.api.subscription.dto.CreateSubscriptionRequest;
import com.subtracker.api.subscription.dto.SubscriptionResponse;
import com.subtracker.api.subscription.entity.BillingCycle;
import com.subtracker.api.subscription.entity.Subscription;
import com.subtracker.api.subscription.entity.SubscriptionStatus;
import com.subtracker.api.subscription.mapper.SubscriptionMapper;
import com.subtracker.api.subscription.repository.SubscriptionRepository;
import com.subtracker.api.subscription.service.SubscriptionService;
import com.subtracker.api.user.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SubscriptionService.
 */
@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private SubscriptionMapper subscriptionMapper;

    @InjectMocks
    private SubscriptionService subscriptionService;

    private User testUser;
    private Subscription testSubscription;
    private CreateSubscriptionRequest createRequest;
    private SubscriptionResponse subscriptionResponse;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(UUID.randomUUID())
                .email("test@example.com")
                .build();

        testSubscription = Subscription.builder()
                .id(UUID.randomUUID())
                .user(testUser)
                .name("Netflix")
                .provider("Netflix Inc.")
                .amount(new BigDecimal("15.99"))
                .currency("USD")
                .billingCycle(BillingCycle.MONTHLY)
                .startDate(LocalDate.now())
                .nextBillingDate(LocalDate.now().plusMonths(1))
                .status(SubscriptionStatus.ACTIVE)
                .autoRenew(true)
                .build();

        createRequest = CreateSubscriptionRequest.builder()
                .name("Netflix")
                .provider("Netflix Inc.")
                .amount(new BigDecimal("15.99"))
                .currency("USD")
                .billingCycle(BillingCycle.MONTHLY)
                .startDate(LocalDate.now())
                .build();

        subscriptionResponse = SubscriptionResponse.builder()
                .id(testSubscription.getId())
                .name("Netflix")
                .provider("Netflix Inc.")
                .amount(new BigDecimal("15.99"))
                .currency("USD")
                .billingCycle(BillingCycle.MONTHLY)
                .status(SubscriptionStatus.ACTIVE)
                .build();
    }

    @Test
    @DisplayName("Should create a subscription successfully")
    void shouldCreateSubscription() {
        // Given
        when(subscriptionMapper.toEntity(any(CreateSubscriptionRequest.class))).thenReturn(testSubscription);
        when(subscriptionRepository.save(any(Subscription.class))).thenReturn(testSubscription);
        when(subscriptionMapper.toResponse(any(Subscription.class))).thenReturn(subscriptionResponse);

        // When
        SubscriptionResponse response = subscriptionService.create(createRequest, testUser);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getName()).isEqualTo("Netflix");
        verify(subscriptionRepository).save(any(Subscription.class));
    }

    @Test
    @DisplayName("Should get subscription by ID")
    void shouldGetSubscriptionById() {
        // Given
        UUID subscriptionId = testSubscription.getId();
        when(subscriptionRepository.findByIdAndUserId(subscriptionId, testUser.getId()))
                .thenReturn(Optional.of(testSubscription));
        when(subscriptionMapper.toResponse(testSubscription)).thenReturn(subscriptionResponse);

        // When
        SubscriptionResponse response = subscriptionService.getById(subscriptionId, testUser.getId());

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(subscriptionId);
    }

    @Test
    @DisplayName("Should throw exception when subscription not found")
    void shouldThrowExceptionWhenSubscriptionNotFound() {
        // Given
        UUID subscriptionId = UUID.randomUUID();
        when(subscriptionRepository.findByIdAndUserId(subscriptionId, testUser.getId()))
                .thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> subscriptionService.getById(subscriptionId, testUser.getId()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Subscription");
    }

    @Test
    @DisplayName("Should pause a subscription")
    void shouldPauseSubscription() {
        // Given
        UUID subscriptionId = testSubscription.getId();
        when(subscriptionRepository.findByIdAndUserId(subscriptionId, testUser.getId()))
                .thenReturn(Optional.of(testSubscription));
        when(subscriptionRepository.save(any(Subscription.class))).thenReturn(testSubscription);
        when(subscriptionMapper.toResponse(any(Subscription.class))).thenReturn(subscriptionResponse);

        // When
        subscriptionService.pause(subscriptionId, testUser.getId());

        // Then
        assertThat(testSubscription.getStatus()).isEqualTo(SubscriptionStatus.PAUSED);
        verify(subscriptionRepository).save(testSubscription);
    }

    @Test
    @DisplayName("Should cancel a subscription")
    void shouldCancelSubscription() {
        // Given
        UUID subscriptionId = testSubscription.getId();
        when(subscriptionRepository.findByIdAndUserId(subscriptionId, testUser.getId()))
                .thenReturn(Optional.of(testSubscription));
        when(subscriptionRepository.save(any(Subscription.class))).thenReturn(testSubscription);
        when(subscriptionMapper.toResponse(any(Subscription.class))).thenReturn(subscriptionResponse);

        // When
        subscriptionService.cancel(subscriptionId, testUser.getId());

        // Then
        assertThat(testSubscription.getStatus()).isEqualTo(SubscriptionStatus.CANCELLED);
        assertThat(testSubscription.isAutoRenew()).isFalse();
        verify(subscriptionRepository).save(testSubscription);
    }

    @Test
    @DisplayName("Should delete a subscription")
    void shouldDeleteSubscription() {
        // Given
        UUID subscriptionId = testSubscription.getId();
        when(subscriptionRepository.findByIdAndUserId(subscriptionId, testUser.getId()))
                .thenReturn(Optional.of(testSubscription));

        // When
        subscriptionService.delete(subscriptionId, testUser.getId());

        // Then
        verify(subscriptionRepository).delete(testSubscription);
    }

    @Test
    @DisplayName("Should calculate monthly total")
    void shouldCalculateMonthlyTotal() {
        // Given
        BigDecimal expectedTotal = new BigDecimal("45.99");
        when(subscriptionRepository.calculateMonthlyTotal(testUser.getId())).thenReturn(expectedTotal);

        // When
        BigDecimal result = subscriptionService.calculateMonthlyTotal(testUser.getId());

        // Then
        assertThat(result).isEqualByComparingTo(expectedTotal);
    }
}
