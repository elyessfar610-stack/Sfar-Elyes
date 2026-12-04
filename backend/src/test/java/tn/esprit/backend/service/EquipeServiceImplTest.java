package tn.esprit.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.EquipeServiceImpl;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock
    private EquipeRepository equipeRepository;

    @Mock
    private EntrepriseRepository entrepriseRepository;

    @Mock
    private ProjetRepository projetRepository;

    @InjectMocks
    private EquipeServiceImpl equipeService;

    private Equipe equipe;
    private Entreprise entreprise;
    private Projet projet;

    @BeforeEach
    void setUp() {
        entreprise = Entreprise.builder().id(1L).nom("Tech Corp").build();
        projet = Projet.builder().id(1L).sujet("Cloud Migration").build();
        equipe = Equipe.builder().id(1L).nom("Alpha Team").specialite("Backend").build();
    }

    @Test
    void testAddEquipe() {
        when(equipeRepository.save(any(Equipe.class))).thenReturn(equipe);

        Equipe result = equipeService.addEquipe(equipe);

        assertNotNull(result);
        assertEquals("Alpha Team", result.getNom());
        verify(equipeRepository, times(1)).save(equipe);
    }

    @Test
    void testUpdateEquipe() {
        when(equipeRepository.save(any(Equipe.class))).thenReturn(equipe);

        Equipe result = equipeService.updateEquipe(equipe);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(equipeRepository, times(1)).save(equipe);
    }

    @Test
    void testDeleteEquipe() {
        doNothing().when(equipeRepository).deleteById(anyLong());

        equipeService.deleteEquipe(1L);

        verify(equipeRepository, times(1)).deleteById(1L);
    }

    @Test
    void testGetEquipeById_Found() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));

        Equipe result = equipeService.getEquipeById(1L);

        assertNotNull(result);
        assertEquals("Alpha Team", result.getNom());
        verify(equipeRepository, times(1)).findById(1L);
    }

    @Test
    void testGetEquipeById_NotFound() {
        when(equipeRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> equipeService.getEquipeById(99L)
        );

        assertTrue(exception.getMessage().contains("Equipe not found with id: 99"));
        verify(equipeRepository, times(1)).findById(99L);
    }

    @Test
    void testGetAllEquipes() {
        List<Equipe> equipes = Arrays.asList(equipe,
                Equipe.builder().id(2L).nom("Beta Team").specialite("Frontend").build());
        when(equipeRepository.findAll()).thenReturn(equipes);

        List<Equipe> result = equipeService.getAllEquipes();

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(equipeRepository, times(1)).findAll();
    }

    @Test
    void testGetEquipesByEntreprise() {
        List<Equipe> equipes = List.of(equipe);
        when(equipeRepository.findByEntrepriseId(1L)).thenReturn(equipes);

        List<Equipe> result = equipeService.getEquipesByEntreprise(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(equipeRepository, times(1)).findByEntrepriseId(1L);
    }

    @Test
    void testAssignEquipeToEntreprise_Success() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(entreprise));
        when(equipeRepository.save(any(Equipe.class))).thenReturn(equipe);

        Equipe result = equipeService.assignEquipeToEntreprise(1L, 1L);

        assertNotNull(result);
        verify(equipeRepository, times(1)).findById(1L);
        verify(entrepriseRepository, times(1)).findById(1L);
        verify(equipeRepository, times(1)).save(equipe);
    }

    @Test
    void testAssignEquipeToEntreprise_EquipeNotFound() {
        when(equipeRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> equipeService.assignEquipeToEntreprise(99L, 1L)
        );

        assertTrue(exception.getMessage().contains("Equipe not found with id: 99"));
        verify(entrepriseRepository, never()).findById(anyLong());
    }

    @Test
    void testAssignEquipeToEntreprise_EntrepriseNotFound() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> equipeService.assignEquipeToEntreprise(1L, 99L)
        );

        assertTrue(exception.getMessage().contains("Entreprise not found with id: 99"));
        verify(equipeRepository, never()).save(any());
    }

    @Test
    void testAssignEquipeToProjet_Success() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(projetRepository.findById(1L)).thenReturn(Optional.of(projet));
        when(equipeRepository.save(any(Equipe.class))).thenReturn(equipe);

        Equipe result = equipeService.assignEquipeToProjet(1L, 1L);

        assertNotNull(result);
        assertTrue(equipe.getProjets().contains(projet));
        verify(equipeRepository, times(1)).save(equipe);
    }

    @Test
    void testAssignEquipeToProjet_ProjetNotFound() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(projetRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> equipeService.assignEquipeToProjet(1L, 99L)
        );

        assertTrue(exception.getMessage().contains("Projet not found with id: 99"));
        verify(equipeRepository, never()).save(any());
    }
}
