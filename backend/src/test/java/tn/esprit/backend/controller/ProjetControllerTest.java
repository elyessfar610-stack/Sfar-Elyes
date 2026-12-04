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
import tn.esprit.backend.dto.ProjetRequest;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProjetController.class)
class ProjetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IProjetService projetService;

    private Projet projet;
    private ProjetRequest request;

    @BeforeEach
    void setUp() {
        projet = Projet.builder()
                .id(1L)
                .sujet("Cloud Migration")
                .build();
        request = new ProjetRequest(1L, "Cloud Migration");
    }

    @Test
    void testAddProjet() throws Exception {
        when(projetService.addProjet(any(Projet.class))).thenReturn(projet);

        mockMvc.perform(post("/projet/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sujet").value("Cloud Migration"));
    }

    @Test
    void testUpdateProjet() throws Exception {
        when(projetService.updateProjet(any(Projet.class))).thenReturn(projet);

        mockMvc.perform(put("/projet/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sujet").value("Cloud Migration"));
    }

    @Test
    void testDeleteProjet() throws Exception {
        doNothing().when(projetService).deleteProjet(anyLong());

        mockMvc.perform(delete("/projet/delete/1"))
                .andExpect(status().isNoContent());

        verify(projetService, times(1)).deleteProjet(1L);
    }

    @Test
    void testGetProjetById_Found() throws Exception {
        when(projetService.getProjetById(1L)).thenReturn(projet);

        mockMvc.perform(get("/projet/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sujet").value("Cloud Migration"));
    }

    @Test
    void testGetProjetById_NotFound() throws Exception {
        when(projetService.getProjetById(99L))
                .thenThrow(new ResponseStatusException(NOT_FOUND, "Projet not found with id: 99"));

        mockMvc.perform(get("/projet/get/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetAllProjets() throws Exception {
        List<Projet> list = Arrays.asList(projet,
                Projet.builder().id(2L).sujet("DevOps Implementation").build());
        when(projetService.getAllProjets()).thenReturn(list);

        mockMvc.perform(get("/projet/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].sujet").value("Cloud Migration"))
                .andExpect(jsonPath("$[1].sujet").value("DevOps Implementation"));
    }
}
