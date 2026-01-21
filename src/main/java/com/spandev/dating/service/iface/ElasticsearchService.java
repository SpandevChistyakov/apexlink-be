package com.spandev.dating.service.iface;

import java.util.Map;
import java.util.UUID;

public interface ElasticsearchService {

    void bulkUpdateLastSeen(Map<UUID, Long> usersLastSeen);
}
