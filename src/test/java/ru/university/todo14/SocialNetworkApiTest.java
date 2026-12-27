package ru.university.todo14;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:social_test")
@AutoConfigureMockMvc
@Transactional
class SocialNetworkApiTest {
    private static final String USER = "X-User-Id";

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    private String createUser(String name) throws Exception {
        var result = mvc.perform(post("/api/users").contentType(APPLICATION_JSON).content("""
                {"name":"%s","gender":"Жен","age":22,"zodiacSign":"Овен"}
                """.formatted(name)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value(name.trim()))
                .andReturn();
        return mapper.readTree(result.getResponse().getContentAsByteArray()).get("id").asString();
    }

    private void follow(String viewer, String target, boolean friends) throws Exception {
        mvc.perform(post("/api/me/subscriptions/{id}", target).header(USER, viewer))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.friends").value(friends));
    }

    @Test
    void profilesExposeOnlyPublicFields() throws Exception {
        String id = createUser(" Анна ");
        mvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$[0].name").value("Анна"))
                .andExpect(jsonPath("$[0].age").doesNotExist())
                .andExpect(jsonPath("$[0].photos").doesNotExist());
        mvc.perform(get("/api/users/{id}", id).header(USER, id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.age").value(22))
                .andExpect(jsonPath("$.blockedUsers").doesNotExist())
                .andExpect(jsonPath("$.subscriptions").doesNotExist());
    }

    @Test
    void invalidRequestsAndMissingUsersReturnClientErrors() throws Exception {
        mvc.perform(post("/api/users").contentType(APPLICATION_JSON).content("""
                {"name":"Аня","gender":"Жен","age":121,"zodiacSign":"Овен"}
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Возраст должен быть от 1 до 120."));
        mvc.perform(get("/api/me/relations")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/me/relations").header(USER, UUID.randomUUID()))
                .andExpect(status().isNotFound());
        String id = createUser("Оля");
        mvc.perform(post("/api/me/subscriptions/{id}", id).header(USER, id))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/me/photos").header(USER, id).contentType(APPLICATION_JSON)
                        .content("{\"name\":\" \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void onlySubscribersSeePhotosAndOnlyFriendsCanChangeTheirVote() throws Exception {
        String owner = createUser("Аня");
        String viewer = createUser("Лена");
        String photos = "/api/users/" + owner + "/photos";
        String rating = photos + "/2/rating";
        for (String name : new String[]{"Лес", "Море"}) {
            mvc.perform(post("/api/me/photos").header(USER, owner).contentType(APPLICATION_JSON)
                            .content("{\"name\":\"" + name + "\"}"))
                    .andExpect(status().isCreated());
        }
        mvc.perform(get(photos).header(USER, viewer)).andExpect(status().isForbidden());
        mvc.perform(get(photos).header(USER, owner)).andExpect(status().isOk());
        follow(viewer, owner, false);
        mvc.perform(get(photos).header(USER, viewer)).andExpect(status().isOk())
                .andExpect(jsonPath("$[1].name").value("Море"));
        for (String voter : new String[]{owner, viewer}) {
            mvc.perform(put(rating).header(USER, voter).contentType(APPLICATION_JSON).content("{\"like\":true}"))
                    .andExpect(status().isForbidden());
        }
        follow(owner, viewer, true);
        mvc.perform(put(rating).header(USER, viewer).contentType(APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(put(photos + "/3/rating").header(USER, viewer)
                        .contentType(APPLICATION_JSON).content("{\"like\":true}"))
                .andExpect(status().isNotFound());
        mvc.perform(put(rating).header(USER, viewer).contentType(APPLICATION_JSON).content("{\"like\":true}"))
                .andExpect(status().isNoContent());
        mvc.perform(get(photos).header(USER, viewer))
                .andExpect(jsonPath("$[0].likesCount").value(0))
                .andExpect(jsonPath("$[1].likesCount").value(1));
        mvc.perform(put(rating).header(USER, viewer).contentType(APPLICATION_JSON).content("{\"like\":false}"))
                .andExpect(status().isNoContent());
        mvc.perform(get(photos).header(USER, viewer))
                .andExpect(jsonPath("$[1].likesCount").value(0))
                .andExpect(jsonPath("$[1].dislikesCount").value(1));
    }

    @Test
    void blockRestrictsBothDirectionsUntilRemoved() throws Exception {
        String first = createUser("Аня");
        String second = createUser("Лена");
        follow(first, second, false);
        mvc.perform(post("/api/me/subscriptions/{id}", second).header(USER, first))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/me/blocks/{id}", second).header(USER, first))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/me/relations").header(USER, first))
                .andExpect(jsonPath("$.subscriptions[0]").value(second))
                .andExpect(jsonPath("$.blockedUsers[0]").value(second));
        mvc.perform(get("/api/users/{id}", first).header(USER, second)).andExpect(status().isForbidden());
        mvc.perform(get("/api/users/{id}/photos", second).header(USER, first)).andExpect(status().isForbidden());
        mvc.perform(post("/api/me/subscriptions/{id}", first).header(USER, second))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/me/blocks/{id}", second).header(USER, first))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/users/{id}/photos", second).header(USER, first)).andExpect(status().isOk());
        follow(second, first, true);
    }
}
