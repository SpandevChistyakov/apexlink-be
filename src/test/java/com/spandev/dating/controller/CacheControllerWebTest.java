//package com.spandev.dating.controller;
//
//import com.spandev.dating.helper.cache.iface.CacheService;
//import org.junit.jupiter.api.Test;
//import org.mockito.Mock;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
//import org.springframework.test.web.servlet.MockMvc;
//
//import java.util.HashMap;
//import java.util.Map;
//
//import static org.mockito.Mockito.doNothing;
//import static org.mockito.Mockito.when;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//@WebMvcTest(CacheController.class)
//class CacheControllerWebTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @Mock
//    private CacheService cacheService;
//
//    @Test
//    void getCacheStats_ShouldReturnOk() throws Exception {
//        Map<String, Object> stats = new HashMap<>();
//        stats.put("size", 100L);
//
//        when(cacheService.getCacheStats("users")).thenReturn(stats);
//
//        mockMvc.perform(get("/cache/stats/users"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.size").value(100));
//    }
//
//    @Test
//    void clearCache_ShouldReturnSuccessMessage() throws Exception {
//        doNothing().when(cacheService).clearCache("users");
//
//        mockMvc.perform(post("/cache/clear/users"))
//                .andExpect(status().isOk())
//                .andExpect(content().string("Cache users cleared"));
//    }
//}