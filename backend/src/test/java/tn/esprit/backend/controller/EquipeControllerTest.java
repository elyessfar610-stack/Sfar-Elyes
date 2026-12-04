package tn.esprit.backend.controller;

import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.mockito.ArgumentCaptor;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.dto.EquipeRequest;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EquipeController.class)
class EquipeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IEquipeService equipeService;

    private Equipe equipe;
    private EquipeRequest request;

    @BeforeEach
    void setUp() {
        equipe = Equipe.builder()
                .id(1L)
                .nom("Alpha Team")
                .specialite("Backend")
                .build();
        request = new EquipeRequest(1L, "Alpha Team", "Backend", 1L);
    }

    @Test
    void testAddEquipe() throws Exception {
        when(equipeService.addEquipe(any(Equipe.class))).thenReturn(equipe);

        mockMvc.perform(post("/equipe/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Alpha Team"));

        ArgumentCaptor<Equipe> captor = ArgumentCaptor.forClass(Equipe.class);
        verify(equipeService).addEquipe(captor.capture());
        assertEquals(1L, captor.getValue().getEntreprise().getId());
    }

    @Test
    void testAddEquipeWithoutEntreprise() throws Exception {
        when(equipeService.addEquipe(any(Equipe.class))).thenReturn(equipe);

        mockMvc.perform(post("/equipe/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new EquipeRequest(null, "Solo Team", "DevOps", null))))
                .andExpect(status().isCreated());

        ArgumentCaptor<Equipe> captor = ArgumentCaptor.forClass(Equipe.class);
        verify(equipeService).addEquipe(captor.capture());
        assertEquals(null, captor.getValue().getEntreprise());
    }

    @Test
    void testUpdateEquipe() throws Exception {
        when(equipeService.updateEquipe(any(Equipe.class))).thenReturn(equipe);

        mockMvc.perform(put("/equipe/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Alpha Team"));
    }

    @Test
    void testDeleteEquipe() throws Exception {
        doNothing().when(equipeService).deleteEquipe(anyLong());

        mockMvc.perform(delete("/equipe/delete/1"))
                .andExpect(status().isNoContent());

        verify(equipeService, times(1)).deleteEquipe(1L);
    }

    @Test
    void testGetEquipeById_Found() throws Exception {
        when(equipeService.getEquipeById(1L)).thenReturn(equipe);

        mockMvc.perform(get("/equipe/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Alpha Team"));
    }

    @Test
    void testGetEquipeById_NotFound() throws Exception {
        when(equipeService.getEquipeById(99L))
                .thenThrow(new ResponseStatusException(NOT_FOUND, "Equipe not found with id: 99"));

        mockMvc.perform(get("/equipe/get/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetAllEquipes() throws Exception {
        List<Equipe> list = Arrays.asList(equipe,
                Equipe.builder().id(2L).nom("Beta Team").specialite("Frontend").build());
        when(equipeService.getAllEquipes()).thenReturn(list);

        mockMvc.perform(get("/equipe/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void testGetEquipesByEntreprise() throws Exception {
        List<Equipe> list = List.of(equipe);
        when(equipeService.getEquipesByEntreprise(1L)).thenReturn(list);

        mockMvc.perform(get("/equipe/by-entreprise/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void testAssignEquipeToEntreprise() throws Exception {
        when(equipeService.assignEquipeToEntreprise(1L, 1L)).thenReturn(equipe);

        mockMvc.perform(put("/equipe/assign-entreprise/1/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void testAssignEquipeToProjet() throws Exception {
        when(equipeService.assignEquipeToProjet(1L, 1L)).thenReturn(equipe);

        mockMvc.perform(put("/equipe/assign-projet/1/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void testAssignEquipeToEntreprise_EquipeNotFound() throws Exception {
        when(equipeService.assignEquipeToEntreprise(99L, 1L))
                .thenThrow(new ResponseStatusException(NOT_FOUND, "Equipe not found with id: 99"));

        mockMvc.perform(put("/equipe/assign-entreprise/99/1"))
                .andExpect(status().isNotFound());
    }
}
