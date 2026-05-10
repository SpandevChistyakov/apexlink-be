package com.spandev.dating.feign;

import com.spandev.dating.dto.moderation.BatchResponse;
import com.spandev.dating.dto.moderation.BatchTextRequest;
import com.spandev.dating.dto.moderation.SingleResponse;
import com.spandev.dating.dto.moderation.SingleTextRequest;
import com.spandev.dating.dto.moderation.photoDescription.DescriptionRequest;
import com.spandev.dating.dto.moderation.photoDescription.DescriptionResponse;
import com.spandev.dating.feign.fallback.ModerationClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "moderation-service",
        url = "${app.moderation.service.url}",
        fallback = ModerationClientFallback.class)
public interface ModerationClient {

    @PostMapping("/moderate/single")
    SingleResponse moderateSingle(@RequestBody SingleTextRequest request);

    @PostMapping("/moderate/batch")
    BatchResponse moderateBatch(@RequestBody BatchTextRequest request);

    @PostMapping("/moderate/photoDescription")
    DescriptionResponse moderatePhotoDescription(@RequestBody DescriptionRequest request);
}
