//package com.spandev.dating.controller;
//
//import com.spandev.dating.helper.cache.iface.CacheService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import java.util.HashMap;
//import java.util.Map;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class CacheControllerTest {
//
//    @Mock
//    private CacheService cacheService;
//
//    @InjectMocks
//    private CacheController cacheController;
//
//    private Map<String, Object> sampleCacheStats;
//    private Map<String, Object> sampleCitiesStats;
//
//    @BeforeEach
//    void setUp() {
//        sampleCacheStats = new HashMap<>();
//        sampleCacheStats.put("size", 150L);
//        sampleCacheStats.put("hitCount", 1000L);
//        sampleCacheStats.put("missCount", 50L);
//        sampleCacheStats.put("hitRate", 0.95);
//
//        sampleCitiesStats = new HashMap<>();
//        sampleCitiesStats.put("size", 50L);
//        sampleCitiesStats.put("hitCount", 500L);
//        sampleCitiesStats.put("missCount", 10L);
//        sampleCitiesStats.put("hitRate", 0.98);
//    }
//
//    @Test
//    void getCacheStats_ValidCacheName_ShouldReturnStats() {
//        // Arrange
//        String cacheName = "users";
//        when(cacheService.getCacheStats(cacheName)).thenReturn(sampleCacheStats);
//
//        // Act
//        Map<String, Object> result = cacheController.getCacheStats(cacheName);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(150L, result.get("size"));
//        assertEquals(1000L, result.get("hitCount"));
//        assertEquals(50L, result.get("missCount"));
//        assertEquals(0.95, result.get("hitRate"));
//
//        verify(cacheService, times(1)).getCacheStats(cacheName);
//    }
//
//    @Test
//    void getCacheStats_EmptyCacheName_ShouldReturnStats() {
//        // Arrange
//        String cacheName = "";
//        when(cacheService.getCacheStats(cacheName)).thenReturn(sampleCacheStats);
//
//        // Act
//        Map<String, Object> result = cacheController.getCacheStats(cacheName);
//
//        // Assert
//        assertNotNull(result);
//        verify(cacheService, times(1)).getCacheStats(cacheName);
//    }
//
//    @Test
//    void getCacheStats_ServiceReturnsNull_ShouldReturnNull() {
//        // Arrange
//        String cacheName = "nonExistentCache";
//        when(cacheService.getCacheStats(cacheName)).thenReturn(null);
//
//        // Act
//        Map<String, Object> result = cacheController.getCacheStats(cacheName);
//
//        // Assert
//        assertNull(result);
//        verify(cacheService, times(1)).getCacheStats(cacheName);
//    }
//
//    @Test
//    void getCacheStats_ServiceReturnsEmptyMap_ShouldReturnEmptyMap() {
//        // Arrange
//        String cacheName = "emptyCache";
//        when(cacheService.getCacheStats(cacheName)).thenReturn(new HashMap<>());
//
//        // Act
//        Map<String, Object> result = cacheController.getCacheStats(cacheName);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.isEmpty());
//        verify(cacheService, times(1)).getCacheStats(cacheName);
//    }
//
//    @Test
//    void clearCache_ValidCacheName_ShouldClearCache() {
//        // Arrange
//        String cacheName = "users";
//        doNothing().when(cacheService).clearCache(cacheName);
//
//        // Act
//        String result = cacheController.clearCache(cacheName);
//
//        // Assert
//        assertEquals("Cache users cleared", result);
//        verify(cacheService, times(1)).clearCache(cacheName);
//    }
//
//    @Test
//    void clearCache_EmptyCacheName_ShouldClearCache() {
//        // Arrange
//        String cacheName = "";
//        doNothing().when(cacheService).clearCache(cacheName);
//
//        // Act
//        String result = cacheController.clearCache(cacheName);
//
//        // Assert
//        assertEquals("Cache  cleared", result);
//        verify(cacheService, times(1)).clearCache(cacheName);
//    }
//
//    @Test
//    void clearCache_WithSpecialCharacters_ShouldClearCache() {
//        // Arrange
//        String cacheName = "user-cache_v2";
//        doNothing().when(cacheService).clearCache(cacheName);
//
//        // Act
//        String result = cacheController.clearCache(cacheName);
//
//        // Assert
//        assertEquals("Cache user-cache_v2 cleared", result);
//        verify(cacheService, times(1)).clearCache(cacheName);
//    }
//
//    @Test
//    void getAllCacheStats_ShouldReturnAllStats() {
//        // Arrange
//        when(cacheService.getCacheStats("cities")).thenReturn(sampleCitiesStats);
//
//        // Act
//        Map<String, Object> result = cacheController.getAllCacheStats();
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.containsKey("cities"));
//
//        @SuppressWarnings("unchecked")
//        Map<String, Object> citiesStats = (Map<String, Object>) result.get("cities");
//        assertNotNull(citiesStats);
//        assertEquals(50L, citiesStats.get("size"));
//        assertEquals(500L, citiesStats.get("hitCount"));
//        assertEquals(0.98, citiesStats.get("hitRate"));
//
//        verify(cacheService, times(1)).getCacheStats("cities");
//    }
//
//    @Test
//    void getAllCacheStats_WhenCitiesCacheIsNull_ShouldHandleGracefully() {
//        // Arrange
//        when(cacheService.getCacheStats("cities")).thenReturn(null);
//
//        // Act
//        Map<String, Object> result = cacheController.getAllCacheStats();
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.containsKey("cities"));
//        assertNull(result.get("cities"));
//
//        verify(cacheService, times(1)).getCacheStats("cities");
//    }
//
//    @Test
//    void getAllCacheStats_WhenCitiesCacheIsEmpty_ShouldReturnEmptyStats() {
//        // Arrange
//        when(cacheService.getCacheStats("cities")).thenReturn(new HashMap<>());
//
//        // Act
//        Map<String, Object> result = cacheController.getAllCacheStats();
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.containsKey("cities"));
//
//        @SuppressWarnings("unchecked")
//        Map<String, Object> citiesStats = (Map<String, Object>) result.get("cities");
//        assertNotNull(citiesStats);
//        assertTrue(citiesStats.isEmpty());
//
//        verify(cacheService, times(1)).getCacheStats("cities");
//    }
//
//    @Test
//    void clearCache_ServiceThrowsException_ShouldPropagateException() {
//        // Arrange
//        String cacheName = "users";
//        doThrow(new RuntimeException("Cache error")).when(cacheService).clearCache(cacheName);
//
//        // Act & Assert
//        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
//            cacheController.clearCache(cacheName);
//        });
//
//        assertEquals("Cache error", exception.getMessage());
//        verify(cacheService, times(1)).clearCache(cacheName);
//    }
//
//    @Test
//    void getCacheStats_ServiceThrowsException_ShouldPropagateException() {
//        // Arrange
//        String cacheName = "users";
//        when(cacheService.getCacheStats(cacheName))
//                .thenThrow(new RuntimeException("Stats error"));
//
//        // Act & Assert
//        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
//            cacheController.getCacheStats(cacheName);
//        });
//
//        assertEquals("Stats error", exception.getMessage());
//        verify(cacheService, times(1)).getCacheStats(cacheName);
//    }
//}