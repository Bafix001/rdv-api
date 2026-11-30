package com.omar.rdv.activite;

import com.jayway.jsonpath.JsonPath;
import com.omar.rdv.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class ActiviteControllerTest {

    private static final String URL = "/api/v1/prestataire/activite";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void consulteSonActivite() throws Exception {
        String jeton = inscrireEtConnecter("awa@mail.com", "salon-awa");

        consulter(jeton)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("salon-awa"))
                .andExpect(jsonPath("$.nom").value("Salon Awa"))
                .andExpect(jsonPath("$.delaiMinimumReservationMinutes").value(60))
                .andExpect(jsonPath("$.horizonReservationJours").value(60))
                .andExpect(jsonPath("$.pasCreneauxMinutes").value(15))
                .andExpect(jsonPath("$.delaiAnnulationHeures").value(24));
    }

    @Test
    void refuseLaConsultationSansJeton() throws Exception {
        mockMvc.perform(get(URL)).andExpect(status().isUnauthorized());
    }

    @Test
    void chaquePrestataireVoitSeulementSonActivite() throws Exception {
        inscrireEtConnecter("awa@mail.com", "salon-awa");
        String jetonFatou = inscrireEtConnecter("fatou@mail.com", "salon-fatou");

        consulter(jetonFatou)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("salon-fatou"));
    }

    @Test
    void modifieSonActivite() throws Exception {
        String jeton = inscrireEtConnecter("awa@mail.com", "salon-awa");

        modifier(jeton, modification("nouveau-salon", 30))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("nouveau-salon"))
                .andExpect(jsonPath("$.pasCreneauxMinutes").value(30));

        // La modification est bien enregistrée
        consulter(jeton)
                .andExpect(jsonPath("$.slug").value("nouveau-salon"))
                .andExpect(jsonPath("$.pasCreneauxMinutes").value(30));
    }

    @Test
    void peutGarderSonPropreSlug() throws Exception {
        String jeton = inscrireEtConnecter("awa@mail.com", "salon-awa");

        modifier(jeton, modification("salon-awa", 30))
                .andExpect(status().isOk());
    }

    @Test
    void refuseUnSlugDejaPris() throws Exception {
        inscrireEtConnecter("awa@mail.com", "salon-awa");
        String jetonFatou = inscrireEtConnecter("fatou@mail.com", "salon-fatou");

        modifier(jetonFatou, modification("salon-awa", 15))
                .andExpect(status().isConflict());
    }

    @Test
    void refuseUnPasDeCreneauxNonAutorise() throws Exception {
        String jeton = inscrireEtConnecter("awa@mail.com", "salon-awa");

        modifier(jeton, modification("salon-awa", 7))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.pasCreneauxValide").exists());
    }

    @Test
    void refuseUnReglageHorsLimites() throws Exception {
        String jeton = inscrireEtConnecter("awa@mail.com", "salon-awa");
        String json = modification("salon-awa", 15)
                .replace("\"horizonReservationJours\":60", "\"horizonReservationJours\":400");

        modifier(jeton, json)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.horizonReservationJours").exists());
    }

    // ================= Méthodes utilitaires =================

    private ResultActions consulter(String jeton) throws Exception {
        return mockMvc.perform(get(URL).header("Authorization", "Bearer " + jeton));
    }

    private ResultActions modifier(String jeton, String json) throws Exception {
        return mockMvc.perform(put(URL)
                .header("Authorization", "Bearer " + jeton)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private String inscrireEtConnecter(String email, String slug) throws Exception {
        mockMvc.perform(post("/api/v1/prestataire/auth/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"Awa Diallo","email":"%s","motDePasse":"secret1234",
                                 "nomActivite":"Salon Awa","slug":"%s","telephone":"0600000000",
                                 "fuseauHoraire":"Europe/Paris","devise":"EUR"}
                                """.formatted(email, slug)))
                .andExpect(status().isCreated());

        String reponse = mockMvc.perform(post("/api/v1/prestataire/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","motDePasse":"secret1234"}
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(reponse, "$.jeton");
    }

    private String modification(String slug, int pas) {
        return """
                {"nom":"Salon Awa","slug":"%s","telephone":"0600000000","adresse":"12 rue de Rome",
                 "fuseauHoraire":"Europe/Paris","devise":"EUR",
                 "delaiMinimumReservationMinutes":60,"horizonReservationJours":60,
                 "pasCreneauxMinutes":%d,"delaiAnnulationHeures":24}
                """.formatted(slug, pas);
    }
}
