//package com.spandev.dating.service;
//
//import com.spandev.dating.dto.CityDto;
//import com.spandev.dating.entity.Area;
//import com.spandev.dating.entity.City;
//import com.spandev.dating.repository.CityRepository;
//import com.spandev.dating.service.impl.CityServiceImpl;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import java.util.Arrays;
//import java.util.Collections;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class CityServiceImplTest {
//
//    @Mock
//    private CityRepository cityRepository;
//
//    @InjectMocks
//    private CityServiceImpl cityService;
//
//    private City city1;
//
//    private City city2;
//
//    private City city3;
//
//    @BeforeEach
//    void setUp() {
//
//        Area area1 = new Area();
//        area1.setId(1L);
//        area1.setSourceId(1L);
//        area1.setName("Московская область");
//        area1.setOkrug("Какой-то округ");
//        area1.setCountry("RU");
//
//        Area area2 = new Area();
//        area2.setId(2L);
//        area2.setSourceId(2L);
//        area2.setName("Ленинградская область");
//        area2.setOkrug("Какой-то округ");
//        area2.setCountry("RU");
//
//        Area area3 = new Area();
//        area3.setId(3L);
//        area3.setSourceId(3L);
//        area3.setName("Новосибирская область");
//        area3.setOkrug("Какой-то округ");
//        area3.setCountry("RU");
//
//        city1 = new City();
//        city1.setId(1L);
//        city1.setName("Москва");
//        city1.setArea(area1);
//
//        city2 = new City();
//        city2.setId(2L);
//        city2.setName("Санкт-Петербург");
//        city2.setArea(area2);
//
//        city3 = new City();
//        city3.setId(3L);
//        city3.setName("Новосибирск");
//        city3.setArea(area3);
//    }
//
//    @Test
//    void findCitiesBySubString_ValidRussianString_ShouldReturnCities() {
//        // Arrange
//        String searchString = "мос";
//        List<City> cities = Arrays.asList(city1);
//        when(cityRepository.findByNameContainingIgnoreCase("мос")).thenReturn(cities);
//
//        // Act
//        List<CityDto> result = cityService.findCitiesBySubString(searchString);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1, result.size());
//        assertEquals("Москва", result.get(0).getName());
//        assertEquals("Московская область", result.get(0).getAreaName());
//        verify(cityRepository, times(1)).findByNameContainingIgnoreCase("мос");
//    }
//
//    @Test
//    void findCitiesBySubString_MultipleCities_ShouldReturnAll() {
//        // Arrange
//        String searchString = "ск";
//        List<City> cities = Arrays.asList(city1, city2, city3);
//        when(cityRepository.findByNameContainingIgnoreCase("ск")).thenReturn(cities);
//
//        // Act
//        List<CityDto> result = cityService.findCitiesBySubString(searchString);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(3, result.size());
//        verify(cityRepository, times(1)).findByNameContainingIgnoreCase("ск");
//    }
//
//    @Test
//    void findCitiesBySubString_EmptyString_ShouldReturnEmptyList() {
//        // Arrange
//        String searchString = "";
//
//        // Act
//        List<CityDto> result = cityService.findCitiesBySubString(searchString);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.isEmpty());
//        verify(cityRepository, never()).findByNameContainingIgnoreCase(anyString());
//    }
//
//    @Test
//    void findCitiesBySubString_BlankString_ShouldReturnEmptyList() {
//        // Arrange
//        String searchString = "   ";
//
//        // Act
//        List<CityDto> result = cityService.findCitiesBySubString(searchString);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.isEmpty());
//        verify(cityRepository, never()).findByNameContainingIgnoreCase(anyString());
//    }
//
//    @Test
//    void findCitiesBySubString_NullString_ShouldReturnEmptyList() {
//        // Act
//        List<CityDto> result = cityService.findCitiesBySubString(null);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.isEmpty());
//        verify(cityRepository, never()).findByNameContainingIgnoreCase(anyString());
//    }
//
//    @Test
//    void findCitiesBySubString_StringTooLong_ShouldReturnEmptyList() {
//        // Arrange
//        String searchString = "оченьдлиннаястрокапревышающаяпятьдесятсимволоввдлину";
//
//        // Act
//        List<CityDto> result = cityService.findCitiesBySubString(searchString);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.isEmpty());
//        verify(cityRepository, never()).findByNameContainingIgnoreCase(anyString());
//    }
//
//    @Test
//    void findCitiesBySubString_Exactly50Characters_ShouldSearch() {
//        // Arrange
//        String searchString = "а".repeat(50);
//        List<City> cities = Arrays.asList(city1);
//        when(cityRepository.findByNameContainingIgnoreCase(searchString)).thenReturn(cities);
//
//        // Act
//        List<CityDto> result = cityService.findCitiesBySubString(searchString);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1, result.size());
//        verify(cityRepository, times(1)).findByNameContainingIgnoreCase(searchString);
//    }
//
//    @Test
//    void findCitiesBySubString_51Characters_ShouldReturnEmptyList() {
//        // Arrange
//        String searchString = "а".repeat(51);
//
//        // Act
//        List<CityDto> result = cityService.findCitiesBySubString(searchString);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.isEmpty());
//        verify(cityRepository, never()).findByNameContainingIgnoreCase(anyString());
//    }
//
//    @Test
//    void findCitiesBySubString_WithEnglishLetters_ShouldReturnEmptyList() {
//        // Arrange
//        String searchString = "Moscow";
//
//        // Act
//        List<CityDto> result = cityService.findCitiesBySubString(searchString);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.isEmpty());
//        verify(cityRepository, never()).findByNameContainingIgnoreCase(anyString());
//    }
//
//    @Test
//    void findCitiesBySubString_WithNumbers_ShouldReturnEmptyList() {
//        // Arrange
//        String searchString = "мос123";
//
//        // Act
//        List<CityDto> result = cityService.findCitiesBySubString(searchString);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.isEmpty());
//        verify(cityRepository, never()).findByNameContainingIgnoreCase(anyString());
//    }
//
//    @Test
//    void findCitiesBySubString_WithSpecialSymbols_ShouldReturnEmptyList() {
//        // Arrange
//        String searchString = "мос@";
//
//        // Act
//        List<CityDto> result = cityService.findCitiesBySubString(searchString);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.isEmpty());
//        verify(cityRepository, never()).findByNameContainingIgnoreCase(anyString());
//    }
//
//    @Test
//    void findCitiesBySubString_WithAllowedHyphen_ShouldSearch() {
//        // Arrange
//        String searchString = "росс-на-дону";
//        List<City> cities = Collections.singletonList(city1);
//        when(cityRepository.findByNameContainingIgnoreCase("росс-на-дону")).thenReturn(cities);
//
//        // Act
//        List<CityDto> result = cityService.findCitiesBySubString(searchString);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1, result.size());
//        verify(cityRepository, times(1)).findByNameContainingIgnoreCase("росс-на-дону");
//    }
//
//    @Test
//    void findCitiesBySubString_WithSpace_ShouldSearch() {
//        // Arrange
//        String searchString = "нижний   нов"; // Добавляем множественные пробелы
//        List<City> cities = Collections.singletonList(city2);
//        // Ожидаем схлопнутые пробелы
//        when(cityRepository.findByNameContainingIgnoreCase("нижний нов")).thenReturn(cities);
//
//        // Act
//        List<CityDto> result = cityService.findCitiesBySubString(searchString);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1, result.size());
//        verify(cityRepository, times(1)).findByNameContainingIgnoreCase("нижний нов");
//    }
//
//    @Test
//    void findCitiesBySubString_WithYoLetter_ShouldSearch() {
//        // Arrange
//        String searchString = "ёрш";
//        List<City> cities = Collections.singletonList(city1);
//        when(cityRepository.findByNameContainingIgnoreCase("ёрш")).thenReturn(cities);
//
//        // Act
//        List<CityDto> result = cityService.findCitiesBySubString(searchString);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1, result.size());
//        verify(cityRepository, times(1)).findByNameContainingIgnoreCase("ёрш");
//    }
//
//    @Test
//    void findCitiesBySubString_WithUpperCaseYo_ShouldSearch() {
//        // Arrange
//        String searchString = "ЁЖ";
//        List<City> cities = Collections.singletonList(city1);
//        when(cityRepository.findByNameContainingIgnoreCase("ЁЖ")).thenReturn(cities);
//
//        // Act
//        List<CityDto> result = cityService.findCitiesBySubString(searchString);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1, result.size());
//        verify(cityRepository, times(1)).findByNameContainingIgnoreCase("ЁЖ");
//    }
//
//    @Test
//    void findCitiesBySubString_RepositoryReturnsEmpty_ShouldReturnEmptyList() {
//        // Arrange
//        String searchString = " несуществующий ";
//        when(cityRepository.findByNameContainingIgnoreCase("несуществующий")).thenReturn(Collections.emptyList());
//
//        // Act
//        List<CityDto> result = cityService.findCitiesBySubString(searchString);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.isEmpty());
//        verify(cityRepository, times(1)).findByNameContainingIgnoreCase("несуществующий");
//    }
//
//    @Test
//    void findCitiesBySubString_TrimsInput_ShouldCallRepositoryWithTrimmed() {
//        // Arrange
//        String searchString = "  москва  ";
//        List<City> cities = Arrays.asList(city1);
//        when(cityRepository.findByNameContainingIgnoreCase("москва")).thenReturn(cities);
//
//        // Act
//        List<CityDto> result = cityService.findCitiesBySubString(searchString);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1, result.size());
//        verify(cityRepository, times(1)).findByNameContainingIgnoreCase("москва");
//    }
//
//    @Test
//    void findCitiesBySubString_MixedCaseRussian_ShouldSearchCaseInsensitive() {
//        // Arrange
//        String searchString = "МоСкВа";
//        List<City> cities = Arrays.asList(city1);
//        when(cityRepository.findByNameContainingIgnoreCase("МоСкВа")).thenReturn(cities);
//
//        // Act
//        List<CityDto> result = cityService.findCitiesBySubString(searchString);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1, result.size());
//        verify(cityRepository, times(1)).findByNameContainingIgnoreCase("МоСкВа");
//    }
//
//    @Test
//    void findCitiesBySubString_WithMultipleSpaces_ShouldCollapseSpaces() {
//        // Arrange
//        String searchString = "  нижний   новгород  ";
//        List<City> cities = Collections.singletonList(city2);
//        // Ожидаем что множественные пробелы будут схлопнуты
//        when(cityRepository.findByNameContainingIgnoreCase("нижний новгород")).thenReturn(cities);
//
//        // Act
//        List<CityDto> result = cityService.findCitiesBySubString(searchString);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1, result.size());
//        // Проверяем что пробелы схлопнулись до одного
//        verify(cityRepository, times(1)).findByNameContainingIgnoreCase("нижний новгород");
//    }
//
//    @Test
//    void findCitiesBySubString_WithManySpaces_ShouldCollapseToSingleSpace() {
//        // Arrange
//        String searchString = "м   о   с   к   в   а";
//        List<City> cities = Arrays.asList(city1);
//        when(cityRepository.findByNameContainingIgnoreCase("м о с к в а")).thenReturn(cities);
//
//        // Act
//        List<CityDto> result = cityService.findCitiesBySubString(searchString);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1, result.size());
//        verify(cityRepository, times(1)).findByNameContainingIgnoreCase("м о с к в а");
//    }
//
//    @Test
//    void findCitiesBySubString_SingleSpace_ShouldNotChange() {
//        // Arrange
//        String searchString = "санкт петербург";
//        List<City> cities = Arrays.asList(city2);
//        when(cityRepository.findByNameContainingIgnoreCase("санкт петербург")).thenReturn(cities);
//
//        // Act
//        List<CityDto> result = cityService.findCitiesBySubString(searchString);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1, result.size());
//        verify(cityRepository, times(1)).findByNameContainingIgnoreCase("санкт петербург");
//    }
//
//    @Test
//    void findCitiesBySubString_OnlySpaces_ShouldReturnEmptyList() {
//        // Arrange
//        String searchString = "     ";
//
//        // Act
//        List<CityDto> result = cityService.findCitiesBySubString(searchString);
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.isEmpty());
//        verify(cityRepository, never()).findByNameContainingIgnoreCase(anyString());
//    }
//}