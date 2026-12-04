package tn.esprit.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetDetailleServiceImpl;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock
    private ProjetDetailleRepository projetDetailleRepository;

    @Mock
    private ProjetRepository projetRepository;

    @InjectMocks
    private ProjetDetailleServiceImpl projetDetailleService;

    private ProjetDetaille projetDetaille;
    private Projet projet;

    @BeforeEach
    void setUp() {
        projet = Projet.builder().id(1L).sujet("Cloud Migration").build();
        projetDetaille = ProjetDetaille.builder()
                .id(1L)
                .description("Backend microservices setup")
                .technologie("Spring Boot")
                .coutProvisoire(15000.0)
                .dateDebut(LocalDate.of(2025, 1, 15))
                .build();
    }

    @Test
    void testAddProjetDetaille() {
        when(projetDetailleRepository.save(any(ProjetDetaille.class))).thenReturn(projetDetaille);

        ProjetDetaille result = projetDetailleService.addProjetDetaille(projetDetaille);

        assertNotNull(result);
        assertEquals("Spring Boot", result.getTechnologie());
        verify(projetDetailleRepository, times(1)).save(projetDetaille);
    }

    @Test
    void testUpdateProjetDetaille() {
        when(projetDetailleRepository.save(any(ProjetDetaille.class))).thenReturn(projetDetaille);

        ProjetDetaille result = projetDetailleService.updateProjetDetaille(projetDetaille);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(projetDetailleRepository, times(1)).save(projetDetaille);
    }

    @Test
    void testDeleteProjetDetaille() {
        doNothing().when(projetDetailleRepository).deleteById(anyLong());

        projetDetailleService.deleteProjetDetaille(1L);

        verify(projetDetailleRepository, times(1)).deleteById(1L);
    }

    @Test
    void testGetProjetDetailleById_Found() {
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(projetDetaille));

        ProjetDetaille result = projetDetailleService.getProjetDetailleById(1L);

        assertNotNull(result);
        assertEquals("Backend microservices setup", result.getDescription());
        verify(projetDetailleRepository, times(1)).findById(1L);
    }

    @Test
    void testGetProjetDetailleById_NotFound() {
        when(projetDetailleRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> projetDetailleService.getProjetDetailleById(99L)
        );

        assertTrue(exception.getMessage().contains("ProjetDetaille not found with id: 99"));
        verify(projetDetailleRepository, times(1)).findById(99L);
    }

    @Test
    void testGetAllProjetsDetailles() {
        List<ProjetDetaille> list = Arrays.asList(projetDetaille,
                ProjetDetaille.builder()
                        .id(2L)
                        .description("Frontend setup")
                        .technologie("Angular")
                        .coutProvisoire(8000.0)
                        .build());
        when(projetDetailleRepository.findAll()).thenReturn(list);

        List<ProjetDetaille> result = projetDetailleService.getAllProjetsDetailles();

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(projetDetailleRepository, times(1)).findAll();
    }

    @Test
    void testGetProjetDetaillesByProjet() {
        List<ProjetDetaille> list = List.of(projetDetaille);
        when(projetDetailleRepository.findByProjetId(1L)).thenReturn(list);

        List<ProjetDetaille> result = projetDetailleService.getProjetDetaillesByProjet(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(projetDetailleRepository, times(1)).findByProjetId(1L);
    }

    @Test
    void testAssignProjetDetailleToProjet_Success() {
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(projetDetaille));
        when(projetRepository.findById(1L)).thenReturn(Optional.of(projet));
        when(projetDetailleRepository.save(any(ProjetDetaille.class))).thenReturn(projetDetaille);

        ProjetDetaille result = projetDetailleService.assignProjetDetailleToProjet(1L, 1L);

        assertNotNull(result);
        assertEquals(projet, projetDetaille.getProjet());
        verify(projetDetailleRepository, times(1)).save(projetDetaille);
    }

    @Test
    void testAssignProjetDetailleToProjet_ProjetDetailleNotFound() {
        when(projetDetailleRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> projetDetailleService.assignProjetDetailleToProjet(99L, 1L)
        );

        assertTrue(exception.getMessage().contains("ProjetDetaille not found with id: 99"));
        verify(projetRepository, never()).findById(anyLong());
    }

    @Test
    void testAssignProjetDetailleToProjet_ProjetNotFound() {
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(projetDetaille));
        when(projetRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> projetDetailleService.assignProjetDetailleToProjet(1L, 99L)
        );

        assertTrue(exception.getMessage().contains("Projet not found with id: 99"));
        verify(projetDetailleRepository, never()).save(any());
    }
}
