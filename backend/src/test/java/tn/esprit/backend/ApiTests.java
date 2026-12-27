package tn.esprit.backend;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Tests de l'API complète (contrôleur, service, base H2). */
@SpringBootTest
@AutoConfigureMockMvc
class ApiTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    private int ajouter(String type, String json) throws Exception {
        String body = envoyer("POST", "/" + type + "/add", json).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private ResultActions envoyer(String methode, String url, String json) throws Exception {
        var requete = "POST".equals(methode) ? post(url) : put(url);
        return mvc.perform(requete.contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void modifierUnDetailConserveSonProjet() throws Exception {
        int projet = ajouter("projet", "{\"sujet\":\"P\"}");
        int detail = ajouter("projet-detaille", "{\"description\":\"D\",\"projet\":{\"id\":" + projet + "}}");

        // L'interface relit le détail avec son projet, puis le renvoie
        mvc.perform(get("/projet-detaille/get/" + detail)).andExpect(jsonPath("$.projet.id").value(projet));
        envoyer("PUT", "/projet-detaille/update",
                "{\"id\":" + detail + ",\"description\":\"D2\",\"projet\":{\"id\":" + projet + "}}")
                .andExpect(status().isOk());

        mvc.perform(get("/projet-detaille/by-projet/" + projet))
                .andExpect(jsonPath("$[0].description").value("D2"));
    }

    @Test
    void modifierUneEquipeConserveSesProjets() throws Exception {
        int projet = ajouter("projet", "{\"sujet\":\"P\"}");
        int equipe = ajouter("equipe", "{\"nom\":\"E\"}");
        mvc.perform(put("/equipe/assign-projet/" + equipe + "/" + projet)).andExpect(status().isOk());

        envoyer("PUT", "/equipe/update", "{\"id\":" + equipe + ",\"nom\":\"E2\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.nom").value("E2"));

        assertEquals(1, jdbc.queryForObject(
                "select count(*) from equipes_projets where equipes_id = ? and projets_id = ?",
                Integer.class, equipe, projet));
    }

    @Test
    void supprimerUneEntrepriseLieeAUneEquipeDonne409() throws Exception {
        int entreprise = ajouter("entreprise", "{\"nom\":\"X\",\"adresse\":\"Tunis\"}");
        int equipe = ajouter("equipe", "{\"nom\":\"E\",\"entreprise\":{\"id\":" + entreprise + "}}");

        mvc.perform(delete("/entreprise/delete/" + entreprise))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.message").isNotEmpty());

        mvc.perform(delete("/equipe/delete/" + equipe)).andExpect(status().isOk());
        mvc.perform(delete("/entreprise/delete/" + entreprise)).andExpect(status().isOk());
        mvc.perform(get("/entreprise/get/" + entreprise)).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/entreprise/get/999999", "/equipe/get/999999", "/projet/get/999999",
            "/projet-detaille/get/999999"})
    void lireUnIdInconnuDonne404(String url) throws Exception {
        mvc.perform(get(url)).andExpect(status().isNotFound()).andExpect(jsonPath("$.message").isNotEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/equipe/assign-projet/999999/1", "/equipe/assign-entreprise/999999/1",
            "/projet-detaille/assign-projet/999999/1"})
    void affecterUnIdInconnuDonne404(String url) throws Exception {
        mvc.perform(put(url)).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = {"entreprise", "equipe", "projet", "projet-detaille"})
    void champObligatoireVideDonne400(String type) throws Exception {
        envoyer("POST", "/" + type + "/add", "{}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void modifierEntrepriseEtProjet() throws Exception {
        int entreprise = ajouter("entreprise", "{\"nom\":\"X\"}");
        envoyer("PUT", "/entreprise/update", "{\"id\":" + entreprise + ",\"nom\":\"X2\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.nom").value("X2"));
        envoyer("PUT", "/entreprise/update", "{\"id\":999999,\"nom\":\"X\"}").andExpect(status().isNotFound());

        int projet = ajouter("projet", "{\"sujet\":\"P\"}");
        envoyer("PUT", "/projet/update", "{\"id\":" + projet + ",\"sujet\":\"P2\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.sujet").value("P2"));
        envoyer("PUT", "/projet/update", "{\"sujet\":\"sans id\"}").andExpect(status().isNotFound());
    }
}
