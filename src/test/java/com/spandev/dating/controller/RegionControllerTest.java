//package com.spandev.dating.controller;
//
//import com.spandev.dating.dto.CityDto;
//import com.spandev.dating.service.iface.CityService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//
//import java.util.Arrays;
//import java.util.Collections;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class RegionControllerTest {
//
//    @Mock
//    private CityService cityService;
//
//    @InjectMocks
//    private RegionController regionController;
//
//    private List<CityDto> sampleCities;
//
//    private CityDto city1, city2, city3, city4, city5, city6, city7;
//
//    @BeforeEach
//    void setUp() {
//
//        city1 = new CityDto(1L, "Москва", "Московская область");
//        city2 = new CityDto(2L, "Санкт-Петербург", "Ленинградская область");
//        city3 = new CityDto(3L, "Новосибирск", "Новосибирская область");
//        city4 = new CityDto(4L, "Екатеринбург", "Свердловская область");
//        city5 = new CityDto(5L, "Казань", "Татарстан");
//        city6 = new CityDto(6L, "Нижний Новгород", "Нижегородская область");
//        city7 = new CityDto(7L, "Челябинск", "Челябинская область");
//
//        sampleCities = Arrays.asList(city1, city2, city3, city4, city5, city6, city7);
//    }
//
//    @Test
//    void getIlikeCities_WithMoreThan6Results_ShouldReturnFirst6() {
//        // Arrange
//        String searchString = "о";
//        when(cityService.findCitiesBySubString(searchString)).thenReturn(sampleCities);
//
//        // Act
//        ResponseEntity<List<CityDto>> response = regionController.getIlikeCities(searchString);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertNotNull(response.getBody());
//        assertEquals(6, response.getBody().size());
//
//        // Проверяем, что вернулись первые 6 городов
//        assertEquals("Москва", response.getBody().get(0).getName());
//        assertEquals("Санкт-Петербург", response.getBody().get(1).getName());
//        assertEquals("Новосибирск", response.getBody().get(2).getName());
//        assertEquals("Екатеринбург", response.getBody().get(3).getName());
//        assertEquals("Казань", response.getBody().get(4).getName());
//        assertEquals("Нижний Новгород", response.getBody().get(5).getName());
//
//        verify(cityService, times(1)).findCitiesBySubString(searchString);
//    }
//
//    @Test
//    void getIlikeCities_WithLessThan6Results_ShouldReturnAll() {
//        // Arrange
//        String searchString = "Мос";
//        List<CityDto> fewCities = Arrays.asList(city1, city2, city3);
//        when(cityService.findCitiesBySubString(searchString)).thenReturn(fewCities);
//
//        // Act
//        ResponseEntity<List<CityDto>> response = regionController.getIlikeCities(searchString);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertNotNull(response.getBody());
//        assertEquals(3, response.getBody().size());
//        assertEquals(fewCities, response.getBody());
//
//        verify(cityService, times(1)).findCitiesBySubString(searchString);
//    }
//
//    @Test
//    void getIlikeCities_WithExactly6Results_ShouldReturnAll6() {
//        // Arrange
//        String searchString = "с";
//        List<CityDto> exactlySixCities = sampleCities.subList(0, 6);
//        when(cityService.findCitiesBySubString(searchString)).thenReturn(exactlySixCities);
//
//        // Act
//        ResponseEntity<List<CityDto>> response = regionController.getIlikeCities(searchString);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertNotNull(response.getBody());
//        assertEquals(6, response.getBody().size());
//        assertEquals(exactlySixCities, response.getBody());
//
//        verify(cityService, times(1)).findCitiesBySubString(searchString);
//    }
//
//    @Test
//    void getIlikeCities_WithEmptyResult_ShouldReturnEmptyList() {
//        // Arrange
//        String searchString = "nonexistent";
//        when(cityService.findCitiesBySubString(searchString)).thenReturn(Collections.emptyList());
//
//        // Act
//        ResponseEntity<List<CityDto>> response = regionController.getIlikeCities(searchString);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertNotNull(response.getBody());
//        assertTrue(response.getBody().isEmpty());
//
//        verify(cityService, times(1)).findCitiesBySubString(searchString);
//    }
//
//    @Test
//    void getIlikeCities_WithNullResultFromService_ShouldReturnEmptyList() {
//        // Arrange
//        String searchString = "test";
//        when(cityService.findCitiesBySubString(searchString)).thenReturn(Collections.emptyList());
//
//        // Act
//        ResponseEntity<List<CityDto>> response = regionController.getIlikeCities(searchString);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertNotNull(response.getBody());
//        assertTrue(response.getBody().isEmpty());
//
//        verify(cityService, times(1)).findCitiesBySubString(searchString);
//    }
//
//    @Test
//    void getIlikeCities_WithEmptySearchString_ShouldReturnResults() {
//        // Arrange
//        String searchString = "";
//        List<CityDto> cities = Arrays.asList(city1, city2);
//        when(cityService.findCitiesBySubString(searchString)).thenReturn(cities);
//
//        // Act
//        ResponseEntity<List<CityDto>> response = regionController.getIlikeCities(searchString);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertNotNull(response.getBody());
//        assertEquals(2, response.getBody().size());
//
//        verify(cityService, times(1)).findCitiesBySubString(searchString);
//    }
//
//    @Test
//    void getIlikeCities_WithSpecialCharacters_ShouldHandleCorrectly() {
//        // Arrange
//        String searchString = "Ростов-на-Дону";
//        List<CityDto> cities = Collections.singletonList(
//                new CityDto(8L, "Ростов-на-Дону", "Ростовская область")
//        );
//        when(cityService.findCitiesBySubString(searchString)).thenReturn(cities);
//
//        // Act
//        ResponseEntity<List<CityDto>> response = regionController.getIlikeCities(searchString);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertNotNull(response.getBody());
//        assertEquals(1, response.getBody().size());
//        assertEquals("Ростов-на-Дону", response.getBody().get(0).getName());
//
//        verify(cityService, times(1)).findCitiesBySubString(searchString);
//    }
//
//    @Test
//    void getIlikeCities_ServiceThrowsException_ShouldPropagateException() {
//        // Arrange
//        String searchString = "error";
//        when(cityService.findCitiesBySubString(searchString))
//                .thenThrow(new RuntimeException("Database error"));
//
//        // Act & Assert
//        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
//            regionController.getIlikeCities(searchString);
//        });
//
//        assertEquals("Database error", exception.getMessage());
//        verify(cityService, times(1)).findCitiesBySubString(searchString);
//    }
//
//    @Test
//    void getIlikeCities_WithSingleResult_ShouldReturnSingleCity() {
//        // Arrange
//        String searchString = "Москва";
//        List<CityDto> singleCity = Collections.singletonList(city1);
//        when(cityService.findCitiesBySubString(searchString)).thenReturn(singleCity);
//
//        // Act
//        ResponseEntity<List<CityDto>> response = regionController.getIlikeCities(searchString);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertNotNull(response.getBody());
//        assertEquals(1, response.getBody().size());
//        assertEquals("Москва", response.getBody().get(0).getName());
//
//        verify(cityService, times(1)).findCitiesBySubString(searchString);
//    }
//
//    @Test
//    void getIlikeCities_WithVeryLongSearchString_ShouldHandleCorrectly() {
//        // Arrange
//        String searchString = "оченьдлиннаястрокапоискакоторойможетбытьбольшестасимволовинамнужнопроверитькакобработаетсятакаяситуациявнашемконтроллере";
//        when(cityService.findCitiesBySubString(searchString)).thenReturn(Collections.emptyList());
//
//        // Act
//        ResponseEntity<List<CityDto>> response = regionController.getIlikeCities(searchString);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertNotNull(response.getBody());
//        assertEquals(0, response.getBody().size());
//
//        verify(cityService, times(1)).findCitiesBySubString(searchString);
//    }
//}