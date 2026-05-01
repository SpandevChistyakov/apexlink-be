package com.spandev.dating.feign;

import com.spandev.dating.dto.moderation.BatchResponse;
import com.spandev.dating.dto.moderation.BatchTextRequest;
import com.spandev.dating.dto.moderation.SingleResponse;
import com.spandev.dating.dto.moderation.SingleTextRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "moderation-service", url = "${app.moderation.service.url}")
public interface ModerationClient {

    @PostMapping("/moderate/single")
    SingleResponse moderateSingle(@RequestBody SingleTextRequest request);

    @PostMapping("/moderate/batch")
    BatchResponse moderateBatch(@RequestBody BatchTextRequest request);
}
