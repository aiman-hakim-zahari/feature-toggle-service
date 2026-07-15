package com.example.featuretoggle.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.featuretoggle.dto.CreateFeatureFlagRequest;
import com.example.featuretoggle.dto.EvaluationReason;
import com.example.featuretoggle.dto.FeatureFlagResponse;
import com.example.featuretoggle.dto.FlagEvaluationResponse;
import com.example.featuretoggle.dto.UpdateFeatureFlagRequest;
import com.example.featuretoggle.entity.FeatureFlag;
import com.example.featuretoggle.exception.DuplicateFlagKeyException;
import com.example.featuretoggle.exception.FlagNotFoundException;
import com.example.featuretoggle.exception.MissingUserIdException;
import com.example.featuretoggle.repository.FeatureFlagRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class FeatureFlagServiceTest {

    private static final String ROLLOUT_FLAG = "beta-search";

    @Mock
    private FeatureFlagRepository repository;

    @InjectMocks
    private FeatureFlagService service;

    private static FeatureFlag flag(String key, boolean enabled, int rolloutPercentage) {
        FeatureFlag flag = new FeatureFlag();
        flag.setFlagKey(key);
        flag.setName("Name for " + key);
        flag.setDescription("Description for " + key);
        flag.setEnabled(enabled);
        flag.setRolloutPercentage(rolloutPercentage);
        return flag;
    }

    @Test
    void createPersistsFlagAndReturnsResponse() {
        CreateFeatureFlagRequest request =
            new CreateFeatureFlagRequest("new-flag", "New Flag", "A brand new flag", true, 40);
        when(repository.existsByFlagKey("new-flag")).thenReturn(false);
        when(repository.saveAndFlush(any(FeatureFlag.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FeatureFlagResponse response = service.create(request);

        assertThat(response.flagKey()).isEqualTo("new-flag");
        assertThat(response.name()).isEqualTo("New Flag");
        assertThat(response.enabled()).isTrue();
        assertThat(response.rolloutPercentage()).isEqualTo(40);
    }

    @Test
    void createDefaultsRolloutPercentageToFullWhenOmitted() {
        CreateFeatureFlagRequest request =
            new CreateFeatureFlagRequest("new-flag", "New Flag", null, false, null);
        when(repository.existsByFlagKey("new-flag")).thenReturn(false);
        when(repository.saveAndFlush(any(FeatureFlag.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FeatureFlagResponse response = service.create(request);

        assertThat(response.rolloutPercentage()).isEqualTo(100);
    }

    @Test
    void createRejectsDuplicateFlagKey() {
        CreateFeatureFlagRequest request =
            new CreateFeatureFlagRequest("existing", "Existing", null, true, 100);
        when(repository.existsByFlagKey("existing")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
            .isInstanceOf(DuplicateFlagKeyException.class);

        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void listReturnsMappedPage() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<FeatureFlag> page = new PageImpl<>(List.of(flag("a", true, 100)), pageable, 1);
        when(repository.findAll(pageable)).thenReturn(page);

        Page<FeatureFlagResponse> result = service.list(pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).flagKey()).isEqualTo("a");
    }

    @Test
    void getByKeyReturnsFlagWhenPresent() {
        when(repository.findByFlagKey("a")).thenReturn(Optional.of(flag("a", true, 100)));

        FeatureFlagResponse response = service.getByKey("a");

        assertThat(response.flagKey()).isEqualTo("a");
    }

    @Test
    void getByKeyThrowsWhenMissing() {
        when(repository.findByFlagKey("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getByKey("missing"))
            .isInstanceOf(FlagNotFoundException.class);
    }

    @Test
    void updateModifiesMutableFields() {
        when(repository.findByFlagKey("a")).thenReturn(Optional.of(flag("a", false, 100)));
        when(repository.saveAndFlush(any(FeatureFlag.class))).thenAnswer(invocation -> invocation.getArgument(0));
        UpdateFeatureFlagRequest request =
            new UpdateFeatureFlagRequest("Renamed", "Updated description", true, 30);

        FeatureFlagResponse response = service.update("a", request);

        assertThat(response.name()).isEqualTo("Renamed");
        assertThat(response.description()).isEqualTo("Updated description");
        assertThat(response.enabled()).isTrue();
        assertThat(response.rolloutPercentage()).isEqualTo(30);
    }

    @Test
    void updateThrowsWhenMissing() {
        when(repository.findByFlagKey("missing")).thenReturn(Optional.empty());
        UpdateFeatureFlagRequest request = new UpdateFeatureFlagRequest("Renamed", null, true, 30);

        assertThatThrownBy(() -> service.update("missing", request))
            .isInstanceOf(FlagNotFoundException.class);
    }

    @Test
    void deleteRemovesFlag() {
        FeatureFlag existing = flag("a", true, 100);
        when(repository.findByFlagKey("a")).thenReturn(Optional.of(existing));

        service.delete("a");

        verify(repository).delete(existing);
    }

    @Test
    void deleteThrowsWhenMissing() {
        when(repository.findByFlagKey("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete("missing"))
            .isInstanceOf(FlagNotFoundException.class);
        verify(repository, never()).delete(any());
    }

    @Test
    void toggleFlipsEnabledState() {
        when(repository.findByFlagKey("a")).thenReturn(Optional.of(flag("a", false, 100)));
        ArgumentCaptor<FeatureFlag> captor = ArgumentCaptor.forClass(FeatureFlag.class);
        when(repository.saveAndFlush(any(FeatureFlag.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FeatureFlagResponse response = service.toggle("a");

        verify(repository).saveAndFlush(captor.capture());
        assertThat(captor.getValue().isEnabled()).isTrue();
        assertThat(response.enabled()).isTrue();
    }

    @Test
    void evaluateReturnsDisabledWhenFlagOff() {
        when(repository.findByFlagKey("a")).thenReturn(Optional.of(flag("a", false, 100)));

        FlagEvaluationResponse response = service.evaluate("a", "user-1");

        assertThat(response.enabled()).isFalse();
        assertThat(response.reason()).isEqualTo(EvaluationReason.DISABLED);
    }

    @Test
    void evaluateReturnsEnabledForFullRollout() {
        when(repository.findByFlagKey("a")).thenReturn(Optional.of(flag("a", true, 100)));

        FlagEvaluationResponse response = service.evaluate("a", null);

        assertThat(response.enabled()).isTrue();
        assertThat(response.reason()).isEqualTo(EvaluationReason.ENABLED);
    }

    @Test
    void evaluatePartialRolloutRequiresUserId() {
        when(repository.findByFlagKey(ROLLOUT_FLAG)).thenReturn(Optional.of(flag(ROLLOUT_FLAG, true, 25)));

        assertThatThrownBy(() -> service.evaluate(ROLLOUT_FLAG, null))
            .isInstanceOf(MissingUserIdException.class);
        assertThatThrownBy(() -> service.evaluate(ROLLOUT_FLAG, "  "))
            .isInstanceOf(MissingUserIdException.class);
    }

    @Test
    void evaluatePartialRolloutIncludesUserInsideBucket() {
        // "carol:beta-search" hashes into bucket 0, which is below the 25% threshold.
        when(repository.findByFlagKey(ROLLOUT_FLAG)).thenReturn(Optional.of(flag(ROLLOUT_FLAG, true, 25)));

        FlagEvaluationResponse response = service.evaluate(ROLLOUT_FLAG, "carol");

        assertThat(response.enabled()).isTrue();
        assertThat(response.reason()).isEqualTo(EvaluationReason.ROLLOUT_INCLUDED);
    }

    @Test
    void evaluatePartialRolloutExcludesUserOutsideBucket() {
        // "user-1:beta-search" hashes into bucket 62, which is above the 25% threshold.
        when(repository.findByFlagKey(ROLLOUT_FLAG)).thenReturn(Optional.of(flag(ROLLOUT_FLAG, true, 25)));

        FlagEvaluationResponse response = service.evaluate(ROLLOUT_FLAG, "user-1");

        assertThat(response.enabled()).isFalse();
        assertThat(response.reason()).isEqualTo(EvaluationReason.ROLLOUT_EXCLUDED);
    }

    @Test
    void evaluatePartialRolloutIsDeterministicForSameUser() {
        when(repository.findByFlagKey(ROLLOUT_FLAG)).thenReturn(Optional.of(flag(ROLLOUT_FLAG, true, 25)));

        FlagEvaluationResponse first = service.evaluate(ROLLOUT_FLAG, "user-1");
        FlagEvaluationResponse second = service.evaluate(ROLLOUT_FLAG, "user-1");

        assertThat(first.enabled()).isEqualTo(second.enabled());
        assertThat(first.reason()).isEqualTo(second.reason());
    }
}
