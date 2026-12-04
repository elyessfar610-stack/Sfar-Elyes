package tn.esprit.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.service.impl.EntrepriseServiceImpl;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    private EntrepriseRepository entrepriseRepository;

    @InjectMocks
    private EntrepriseServiceImpl entrepriseService;

    private Entreprise entreprise;

    @BeforeEach
    void setUp() {
        entreprise = Entreprise.builder()
                .id(1L)
                .nom("Tech Corp")
                .adresse("123 Innovation Street")
                .build();
    }

    @Test
    void testAddEntreprise() {
        when(entrepriseRepository.save(any(Entreprise.class))).thenReturn(entreprise);

        Entreprise result = entrepriseService.addEntreprise(entreprise);

        assertNotNull(result);
        assertEquals("Tech Corp", result.getNom());
        verify(entrepriseRepository, times(1)).save(entreprise);
    }

    @Test
    void testUpdateEntreprise() {
        when(entrepriseRepository.save(any(Entreprise.class))).thenReturn(entreprise);

        Entreprise result = entrepriseService.updateEntreprise(entreprise);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(entrepriseRepository, times(1)).save(entreprise);
    }

    @Test
    void testDeleteEntreprise() {
        doNothing().when(entrepriseRepository).deleteById(anyLong());

        entrepriseService.deleteEntreprise(1L);

        verify(entrepriseRepository, times(1)).deleteById(1L);
    }

    @Test
    void testGetEntrepriseById_Found() {
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(entreprise));

        Entreprise result = entrepriseService.getEntrepriseById(1L);

        assertNotNull(result);
        assertEquals("Tech Corp", result.getNom());
        verify(entrepriseRepository, times(1)).findById(1L);
    }

    @Test
    void testGetEntrepriseById_NotFound() {
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> entrepriseService.getEntrepriseById(99L)
        );

        assertTrue(exception.getMessage().contains("Entreprise not found with id: 99"));
        verify(entrepriseRepository, times(1)).findById(99L);
    }

    @Test
    void testGetAllEntreprises() {
        List<Entreprise> entreprises = Arrays.asList(entreprise,
                Entreprise.builder().id(2L).nom("Startup Inc").adresse("456 Main St").build());
        when(entrepriseRepository.findAll()).thenReturn(entreprises);

        List<Entreprise> result = entrepriseService.getAllEntreprises();

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(entrepriseRepository, times(1)).findAll();
    }
}
