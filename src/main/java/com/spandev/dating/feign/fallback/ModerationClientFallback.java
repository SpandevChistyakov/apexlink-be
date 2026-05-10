package com.spandev.dating.feign.fallback;

import com.spandev.dating.dto.moderation.*;
import com.spandev.dating.dto.moderation.photoDescription.DescriptionRequest;
import com.spandev.dating.dto.moderation.photoDescription.DescriptionResponse;
import com.spandev.dating.dto.moderation.photoDescription.DescriptionResult;
import com.spandev.dating.feign.ModerationClient;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ModerationClientFallback implements ModerationClient {

    @Override
    public SingleResponse moderateSingle(SingleTextRequest request) {

        return new SingleResponse(new ModerationResult(
                request.userId(),
                request.fieldName(),
                "suspicious", 0.0, "Fallback: moderation service unavailable"
        ));
    }

    @Override
    public BatchResponse moderateBatch(BatchTextRequest request) {

        List<ModerationResult> results = request.fields().stream()
                .map(f -> new ModerationResult(
                        request.userId(), f.fieldName(),
                        "suspicious", 0.0, "Fallback: moderation service unavailable"
                ))
                .toList();
        return new BatchResponse(results);
    }

    @Override
    public DescriptionResponse moderatePhotoDescription(DescriptionRequest request) {

        return new DescriptionResponse(new DescriptionResult(
                request.userPhotoId(),
                "suspicious", 0.0, "Fallback: moderation service unavailable"
        ));
    }
}
