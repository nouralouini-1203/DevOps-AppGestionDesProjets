package tn.esprit.backend;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiWriteProtectionTests {
    @Autowired
    private MockMvc mvc;

    @Test
    void entrepriseAndProjetKeepTheirPublicWriteContract() throws Exception {
        long entreprise = create("/entreprise", """
            {"id":9000000,"nom":"Atelier","adresse":"Tunis"}
            """);
        mvc.perform(put("/entreprise/update").contentType(MediaType.APPLICATION_JSON).content("""
            {"id":%d,"nom":"Atelier DevOps","adresse":"Tunis"}
            """.formatted(entreprise)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.nom").value("Atelier DevOps"));

        long projet = create("/projet", """
            {"sujet":"Qualité"}
            """);
        mvc.perform(put("/projet/update").contentType(MediaType.APPLICATION_JSON).content("""
            {"id":%d,"sujet":"Qualité continue"}
            """.formatted(projet)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.sujet").value("Qualité continue"));
    }

    @Test
    void equipeAndProjetDetailleOnlyAcceptAnIdentifierForTheirLinks() throws Exception {
        long entreprise = create("/entreprise", """
            {"nom":"ESPRIT","adresse":"Ariana"}
            """);
        long equipe = create("/equipe", """
            {"nom":"DevOps","specialite":"Informatique"}
            """);
        mvc.perform(put("/equipe/update").contentType(MediaType.APPLICATION_JSON).content("""
            {"id":%d,"nom":"DevOps 2","specialite":"Informatique",
             "entreprise":{"id":%d,"nom":"Cette valeur ne doit pas être persistée"}}
            """.formatted(equipe, entreprise)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.entreprise.id").value(entreprise))
            .andExpect(jsonPath("$.entreprise.nom").value("ESPRIT"));

        long projet = create("/projet", """
            {"sujet":"SonarQube"}
            """);
        long detail = create("/projet-detaille", """
            {"description":"Pipeline","technologie":"Java","coutProvisoire":10,
             "dateDebut":"2026-01-05","projet":{"id":%d}}
            """.formatted(projet));
        mvc.perform(put("/projet-detaille/update").contentType(MediaType.APPLICATION_JSON).content("""
            {"id":%d,"description":"Analyse Java","technologie":"Java","coutProvisoire":20,
             "dateDebut":"2026-01-05"}
            """.formatted(detail)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.description").value("Analyse Java"));
    }

    @Test
    void updatesRequireAnExistingIdentifier() throws Exception {
        for (String resource : new String[]{"/entreprise", "/projet", "/equipe", "/projet-detaille"}) {
            mvc.perform(put(resource + "/update").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
            mvc.perform(put(resource + "/update").contentType(MediaType.APPLICATION_JSON)
                    .content("{\"id\":9000000}"))
                .andExpect(status().isNotFound());
        }
    }

    @Test
    void linkedObjectsRequireAnExistingIdentifier() throws Exception {
        mvc.perform(post("/equipe/add").contentType(MediaType.APPLICATION_JSON)
                .content("{\"entreprise\":{}}"))
            .andExpect(status().isBadRequest());
        mvc.perform(post("/equipe/add").contentType(MediaType.APPLICATION_JSON)
                .content("{\"entreprise\":{\"id\":9000000}}"))
            .andExpect(status().isNotFound());
        mvc.perform(post("/projet-detaille/add").contentType(MediaType.APPLICATION_JSON)
                .content("{\"projet\":{}}"))
            .andExpect(status().isBadRequest());
        mvc.perform(post("/projet-detaille/add").contentType(MediaType.APPLICATION_JSON)
                .content("{\"projet\":{\"id\":9000000}}"))
            .andExpect(status().isNotFound());
    }

    @Test
    void corsAllowsAngularAndRejectsUnlistedOrigins() throws Exception {
        mvc.perform(options("/entreprise/add").header("Origin", "http://localhost:4200")
                .header("Access-Control-Request-Method", "POST"))
            .andExpect(status().isOk())
            .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
        mvc.perform(options("/entreprise/add").header("Origin", "https://example.org")
                .header("Access-Control-Request-Method", "POST"))
            .andExpect(status().isForbidden());
    }

    private long create(String resource, String body) throws Exception {
        String response = mvc.perform(post(resource + "/add").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isOk()).andExpect(jsonPath("$.id").isNumber())
            .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(response, "$.id");
        return id.longValue();
    }
}
