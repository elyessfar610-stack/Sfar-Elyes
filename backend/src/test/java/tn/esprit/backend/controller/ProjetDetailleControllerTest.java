package tn.esprit.backend.controller;

import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.dto.ProjetDetailleRequest;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProjetDetailleController.class)
class ProjetDetailleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IProjetDetailleService projetDetailleService;

    private ProjetDetaille projetDetaille;
    private ProjetDetailleRequest request;

    @BeforeEach
    void setUp() {
        projetDetaille = ProjetDetaille.builder()
                .id(1L)
                .description("Backend microservices setup")
                .technologie("Spring Boot")
                .coutProvisoire(15000.0)
                .dateDebut(LocalDate.of(2025, 1, 15))
                .build();
        request = new ProjetDetailleRequest(
                1L,
                "Backend microservices setup",
                "Spring Boot",
                15000.0,
                LocalDate.of(2025, 1, 15),
                1L);
    }

    @Test
    void testAddProjetDetaille() throws Exception {
        when(projetDetailleService.addProjetDetaille(any(ProjetDetaille.class)))
                .thenReturn(projetDetaille);

        mockMvc.perform(post("/projet-detaille/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.technologie").value("Spring Boot"));
    }

    @Test
    void testUpdateProjetDetaille() throws Exception {
        when(projetDetailleService.updateProjetDetaille(any(ProjetDetaille.class)))
                .thenReturn(projetDetaille);

        mockMvc.perform(put("/projet-detaille/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Backend microservices setup"));
    }

    @Test
    void testDeleteProjetDetaille() throws Exception {
        doNothing().when(projetDetailleService).deleteProjetDetaille(anyLong());

        mockMvc.perform(delete("/projet-detaille/delete/1"))
                .andExpect(status().isNoContent());

        verify(projetDetailleService, times(1)).deleteProjetDetaille(1L);
    }

    @Test
    void testGetProjetDetailleById_Found() throws Exception {
        when(projetDetailleService.getProjetDetailleById(1L)).thenReturn(projetDetaille);

        mockMvc.perform(get("/projet-detaille/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.technologie").value("Spring Boot"));
    }

    @Test
    void testGetProjetDetailleById_NotFound() throws Exception {
        when(projetDetailleService.getProjetDetailleById(99L))
                .thenThrow(new ResponseStatusException(NOT_FOUND, "ProjetDetaille not found with id: 99"));

        mockMvc.perform(get("/projet-detaille/get/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetAllProjetsDetailles() throws Exception {
        List<ProjetDetaille> list = Arrays.asList(projetDetaille,
                ProjetDetaille.builder()
                        .id(2L)
                        .description("Frontend setup")
                        .technologie("Angular")
                        .coutProvisoire(8000.0)
                        .build());
        when(projetDetailleService.getAllProjetsDetailles()).thenReturn(list);

        mockMvc.perform(get("/projet-detaille/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void testGetProjetDetaillesByProjet() throws Exception {
        List<ProjetDetaille> list = List.of(projetDetaille);
        when(projetDetailleService.getProjetDetaillesByProjet(1L)).thenReturn(list);

        mockMvc.perform(get("/projet-detaille/by-projet/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void testAssignProjetDetailleToProjet() throws Exception {
        when(projetDetailleService.assignProjetDetailleToProjet(1L, 1L)).thenReturn(projetDetaille);

        mockMvc.perform(put("/projet-detaille/assign-projet/1/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void testAssignProjetDetailleToProjet_NotFound() throws Exception {
        when(projetDetailleService.assignProjetDetailleToProjet(99L, 1L))
                .thenThrow(new ResponseStatusException(NOT_FOUND, "ProjetDetaille not found with id: 99"));

        mockMvc.perform(put("/projet-detaille/assign-projet/99/1"))
                .andExpect(status().isNotFound());
    }
}
