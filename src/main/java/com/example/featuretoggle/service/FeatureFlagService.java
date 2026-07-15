package com.example.featuretoggle.service;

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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FeatureFlagService {

    private static final int FULL_ROLLOUT = 100;
    private static final int BUCKET_COUNT = 100;

    private final FeatureFlagRepository repository;

    public FeatureFlagService(FeatureFlagRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public FeatureFlagResponse create(CreateFeatureFlagRequest request) {
        if (repository.existsByFlagKey(request.flagKey())) {
            throw new DuplicateFlagKeyException(request.flagKey());
        }
        FeatureFlag flag = new FeatureFlag();
        flag.setFlagKey(request.flagKey());
        flag.setName(request.name());
        flag.setDescription(request.description());
        flag.setEnabled(request.enabled());
        flag.setRolloutPercentage(request.rolloutPercentage() == null ? FULL_ROLLOUT : request.rolloutPercentage());
        return toResponse(repository.saveAndFlush(flag));
    }

    @Transactional(readOnly = true)
    public Page<FeatureFlagResponse> list(Pageable pageable) {
        return repository.findAll(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public FeatureFlagResponse getByKey(String flagKey) {
        return toResponse(findOrThrow(flagKey));
    }

    @Transactional
    public FeatureFlagResponse update(String flagKey, UpdateFeatureFlagRequest request) {
        FeatureFlag flag = findOrThrow(flagKey);
        flag.setName(request.name());
        flag.setDescription(request.description());
        flag.setEnabled(request.enabled());
        flag.setRolloutPercentage(request.rolloutPercentage());
        return toResponse(repository.saveAndFlush(flag));
    }

    @Transactional
    public void delete(String flagKey) {
        repository.delete(findOrThrow(flagKey));
    }

    @Transactional
    public FeatureFlagResponse toggle(String flagKey) {
        FeatureFlag flag = findOrThrow(flagKey);
        flag.setEnabled(!flag.isEnabled());
        return toResponse(repository.saveAndFlush(flag));
    }

    @Transactional(readOnly = true)
    public FlagEvaluationResponse evaluate(String flagKey, String userId) {
        FeatureFlag flag = findOrThrow(flagKey);

        if (!flag.isEnabled()) {
            return new FlagEvaluationResponse(flag.getFlagKey(), false, EvaluationReason.DISABLED);
        }
        if (flag.getRolloutPercentage() >= FULL_ROLLOUT) {
            return new FlagEvaluationResponse(flag.getFlagKey(), true, EvaluationReason.ENABLED);
        }
        if (userId == null || userId.isBlank()) {
            throw new MissingUserIdException(flag.getFlagKey());
        }

        boolean included = bucketFor(userId, flag.getFlagKey()) < flag.getRolloutPercentage();
        EvaluationReason reason = included ? EvaluationReason.ROLLOUT_INCLUDED : EvaluationReason.ROLLOUT_EXCLUDED;
        return new FlagEvaluationResponse(flag.getFlagKey(), included, reason);
    }

    private int bucketFor(String userId, String flagKey) {
        // Hashing the userId together with the flagKey gives each user a stable bucket in
        // [0, 100) that is independent per flag: the same user can be inside one rollout and
        // outside another, and repeated evaluations always land in the same bucket.
        return Math.abs((userId + ":" + flagKey).hashCode()) % BUCKET_COUNT;
    }

    private FeatureFlag findOrThrow(String flagKey) {
        return repository.findByFlagKey(flagKey).orElseThrow(() -> new FlagNotFoundException(flagKey));
    }

    private FeatureFlagResponse toResponse(FeatureFlag flag) {
        return new FeatureFlagResponse(
            flag.getId(),
            flag.getFlagKey(),
            flag.getName(),
            flag.getDescription(),
            flag.isEnabled(),
            flag.getRolloutPercentage(),
            flag.getCreatedAt(),
            flag.getUpdatedAt()
        );
    }
}
