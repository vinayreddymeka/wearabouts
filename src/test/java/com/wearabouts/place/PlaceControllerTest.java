package com.wearabouts.place;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;

import com.wearabouts.common.ApiExceptionHandler;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

// Fresh context per test so every test starts with an empty repository.
@WebMvcTest(PlaceController.class)
@Import({PlaceService.class, PlaceRepository.class, ApiExceptionHandler.class})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class PlaceControllerTest {

    @Autowired
    private MockMvc mockMvc;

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
    void getOneReturns404ProblemDetailWhenMissing() throws Exception {
        mockMvc.perform(get("/places/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No place with id 99"));
    }

    @Test
    void createWithBlankNameReturns400AndNamesTheField() throws Exception {
        mockMvc.perform(post("/places")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "category": "CAFE", "city": "Tampa"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("must not be blank"));
    }

    @Test
    void changeStatusAllowedMoveReturns200() throws Exception {
        addPlace("Oxford Exchange", "CAFE", "Tampa");

        mockMvc.perform(patch("/places/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "VISITED"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("VISITED"));
    }

    @Test
    void changeStatusFromArchivedReturns409() throws Exception {
        addPlace("Oxford Exchange", "CAFE", "Tampa");
        mockMvc.perform(patch("/places/1/status").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"status": "ARCHIVED"}
                        """));

        mockMvc.perform(patch("/places/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "WANT_TO_GO"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Can't move a place from ARCHIVED to WANT_TO_GO"));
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
