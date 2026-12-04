package tn.esprit.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetServiceImpl;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock
    private ProjetRepository projetRepository;

    @InjectMocks
    private ProjetServiceImpl projetService;

    private Projet projet;

    @BeforeEach
    void setUp() {
        projet = Projet.builder()
                .id(1L)
                .sujet("Cloud Migration")
                .build();
    }

    @Test
    void testAddProjet() {
        when(projetRepository.save(any(Projet.class))).thenReturn(projet);

        Projet result = projetService.addProjet(projet);

        assertNotNull(result);
        assertEquals("Cloud Migration", result.getSujet());
        verify(projetRepository, times(1)).save(projet);
    }

    @Test
    void testUpdateProjet() {
        when(projetRepository.save(any(Projet.class))).thenReturn(projet);

        Projet result = projetService.updateProjet(projet);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(projetRepository, times(1)).save(projet);
    }

    @Test
    void testDeleteProjet() {
        doNothing().when(projetRepository).deleteById(anyLong());

        projetService.deleteProjet(1L);

        verify(projetRepository, times(1)).deleteById(1L);
    }

    @Test
    void testGetProjetById_Found() {
        when(projetRepository.findById(1L)).thenReturn(Optional.of(projet));

        Projet result = projetService.getProjetById(1L);

        assertNotNull(result);
        assertEquals("Cloud Migration", result.getSujet());
        verify(projetRepository, times(1)).findById(1L);
    }

    @Test
    void testGetProjetById_NotFound() {
        when(projetRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> projetService.getProjetById(99L)
        );

        assertTrue(exception.getMessage().contains("Projet not found with id: 99"));
        verify(projetRepository, times(1)).findById(99L);
    }

    @Test
    void testGetAllProjets() {
        List<Projet> projets = Arrays.asList(projet,
                Projet.builder().id(2L).sujet("DevOps Implementation").build());
        when(projetRepository.findAll()).thenReturn(projets);

        List<Projet> result = projetService.getAllProjets();

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(projetRepository, times(1)).findAll();
    }
}
