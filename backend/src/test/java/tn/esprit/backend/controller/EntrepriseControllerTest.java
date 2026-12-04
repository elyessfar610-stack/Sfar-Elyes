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
import tn.esprit.backend.dto.EntrepriseRequest;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EntrepriseController.class)
class EntrepriseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IEntrepriseService entrepriseService;

    private Entreprise entreprise;
    private EntrepriseRequest request;

    @BeforeEach
    void setUp() {
        entreprise = Entreprise.builder()
                .id(1L)
                .nom("Tech Corp")
                .adresse("123 Innovation Street")
                .build();
        request = new EntrepriseRequest(1L, "Tech Corp", "123 Innovation Street");
    }

    @Test
    void testAddEntreprise() throws Exception {
        when(entrepriseService.addEntreprise(any(Entreprise.class))).thenReturn(entreprise);

        mockMvc.perform(post("/entreprise/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Tech Corp"));
    }

    @Test
    void testUpdateEntreprise() throws Exception {
        when(entrepriseService.updateEntreprise(any(Entreprise.class))).thenReturn(entreprise);

        mockMvc.perform(put("/entreprise/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Tech Corp"));
    }

    @Test
    void testDeleteEntreprise() throws Exception {
        doNothing().when(entrepriseService).deleteEntreprise(anyLong());

        mockMvc.perform(delete("/entreprise/delete/1"))
                .andExpect(status().isNoContent());

        verify(entrepriseService, times(1)).deleteEntreprise(1L);
    }

    @Test
    void testGetEntrepriseById_Found() throws Exception {
        when(entrepriseService.getEntrepriseById(1L)).thenReturn(entreprise);

        mockMvc.perform(get("/entreprise/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Tech Corp"));
    }

    @Test
    void testGetEntrepriseById_NotFound() throws Exception {
        when(entrepriseService.getEntrepriseById(99L))
                .thenThrow(new ResponseStatusException(NOT_FOUND, "Entreprise not found with id: 99"));

        mockMvc.perform(get("/entreprise/get/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetAllEntreprises() throws Exception {
        List<Entreprise> list = Arrays.asList(entreprise,
                Entreprise.builder().id(2L).nom("Startup Inc").adresse("456 Main St").build());
        when(entrepriseService.getAllEntreprises()).thenReturn(list);

        mockMvc.perform(get("/entreprise/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nom").value("Tech Corp"))
                .andExpect(jsonPath("$[1].nom").value("Startup Inc"));
    }
}
