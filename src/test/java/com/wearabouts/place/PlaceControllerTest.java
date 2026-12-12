package com.wearabouts.place;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

// @WebMvcTest starts only the web layer (no Tomcat, no port): fast.
// @Import adds the real service and repository, so each test runs the whole
// controller -> service -> repository path.
// @DirtiesContext: Spring normally reuses one context (and so one repository) for all
// tests in a class. Throwing it away after each test gives every test an empty repository.
@WebMvcTest(PlaceController.class)
@Import({PlaceService.class, PlaceRepository.class})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class PlaceControllerTest {

    @Autowired
    private MockMvc mockMvc;   // sends fake HTTP requests to the controller

    private void addPlace(String name, String category, String city) throws Exception {
        String json = """
                {"name": "%s", "category": "%s", "city": "%s"}
                """.formatted(name, category, city);
        mockMvc.perform(post("/places").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
    }

    @Test
    void createReturns201WithLocationAndNewPlace() throws Exception {
        mockMvc.perform(post("/places")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Oxford Exchange", "category": "CAFE", "city": "Tampa"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/places/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("WANT_TO_GO"));
    }

    @Test
    void getOneReturnsThePlace() throws Exception {
        addPlace("Oxford Exchange", "CAFE", "Tampa");

        mockMvc.perform(get("/places/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Oxford Exchange"));
    }

    @Test
    void getOneReturns404WhenMissing() throws Exception {
        mockMvc.perform(get("/places/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void listWithNoFiltersReturnsEveryPlace() throws Exception {
        addPlace("Oxford Exchange", "CAFE", "Tampa");
        addPlace("Bayshore Boulevard", "PHOTO_SPOT", "Tampa");

        mockMvc.perform(get("/places"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void listFiltersByCategoryAndCityIgnoringCase() throws Exception {
        addPlace("Oxford Exchange", "CAFE", "Tampa");
        addPlace("Bayshore Boulevard", "PHOTO_SPOT", "Tampa");
        addPlace("Kahwa Coffee", "CAFE", "St. Petersburg");

        mockMvc.perform(get("/places").param("category", "CAFE").param("city", "tampa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Oxford Exchange"));
    }
}
