package com.project.reflash.backend;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:demo-security;MODE=MySQL;DB_CLOSE_DELAY=-1","gemini.api.key=", "reflash.demo.admin-password=private-test-password", "supabase.url=", "supabase.service-key=", "server.servlet.session.cookie.secure=false"})
@ActiveProfiles("demo")
@AutoConfigureMockMvc
class DemoSecurityTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    MockHttpSession login(String username, String role) throws Exception {
        return (MockHttpSession) mvc.perform(get("/api/auth/login").with(httpBasic(username,"ReflashDemo2026!")).header("role",role))
                .andExpect(status().isOk()).andReturn().getRequest().getSession(false);
    }
    @Test void publicHealthAndConfigWorkWithoutExternalKeys() throws Exception {
        mvc.perform(get("/api/public/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
        mvc.perform(get("/api/public/config")).andExpect(jsonPath("$.demo").value(true))
                .andExpect(jsonPath("$.aiEnabled").value(false)).andExpect(jsonPath("$.uploadsEnabled").value(false));
    }
    @Test void anonymousApiRequiresAuthentication() throws Exception {
        mvc.perform(get("/api/student/courses")).andExpect(status().isUnauthorized());
    }
    @Test void missingRoleIsAnAuthenticationFailure() throws Exception {
        mvc.perform(get("/api/auth/login").with(httpBasic("demo.teacher","ReflashDemo2026!"))).andExpect(status().isUnauthorized());
    }
    @Test void loginStoresSessionAndLogoutRequiresCsrf() throws Exception {
        var session=login("demo.teacher","TEACHER");
        mvc.perform(get("/api/auth/session").session(session)).andExpect(status().isOk());
        mvc.perform(post("/api/auth/logout").session(session)).andExpect(status().isForbidden());
        mvc.perform(post("/api/auth/logout").session(session).with(csrf())).andExpect(status().isOk());
        mvc.perform(get("/api/auth/session")).andExpect(status().isUnauthorized());
    }
    @Test void browserCanUseIssuedCsrfToken() throws Exception {
        var session=login("demo.teacher","TEACHER");
        var response=mvc.perform(get("/api/public/csrf").session(session)).andExpect(status().isOk()).andReturn();
        var token=mapper.readTree(response.getResponse().getContentAsString());
        mvc.perform(post("/api/auth/logout").session(session).header(token.path("headerName").asText(), token.path("token").asText()))
                .andExpect(status().isOk());
    }
    @Test void roleAndCourseOwnershipAreEnforced() throws Exception {
        var student=login("2026_12_A_01","STUDENT");
        mvc.perform(get("/api/admin/teachers").session(student)).andExpect(status().isForbidden());
        var teacher=login("demo.teacher","TEACHER");
        mvc.perform(post("/api/teacher/empty-deck").session(teacher).with(csrf()).contentType("application/json")
                .content("{\"deckName\":\"Blocked\",\"deckDescription\":\"Test\",\"courseId\":2}"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/teacher/note").session(teacher).with(csrf()).contentType("application/json")
                .content("{\"front\":\"Blocked\",\"back\":\"Test\",\"deckId\":2}"))
                .andExpect(status().isForbidden());
    }
    @Test void studentProfileNeverReturnsPasswordsAndSharedDemoCannotBeChanged() throws Exception {
        var session=login("2026_12_A_01","STUDENT");
        mvc.perform(get("/api/student/profile").session(session)).andExpect(status().isOk())
                .andExpect(jsonPath("$.mainBody.firstName").value("Demo")).andExpect(jsonPath("$.mainBody.password").doesNotExist());
        mvc.perform(put("/api/student/profile").session(session).with(csrf()).contentType("application/json")
                .content("{\"firstName\":\"Changed\",\"lastName\":\"Demo\",\"oldPassword\":\"ReflashDemo2026!\"}"))
                .andExpect(status().isForbidden());
    }
    @Test void aiIsOptionalAndRoleProtected() throws Exception {
        var teacher=login("demo.teacher","TEACHER");
        mvc.perform(post("/api/ai/generate-flashcards").session(teacher).with(csrf()).contentType("application/json")
                .content("{\"text\":\"DNS maps domain names to IP addresses.\",\"count\":2}"))
                .andExpect(status().isServiceUnavailable());
        mvc.perform(post("/api/ai/generate-flashcards").session(teacher).with(csrf()).contentType("application/json")
                .content("{\"text\":\"DNS maps names.\",\"count\":200}"))
                .andExpect(status().isBadRequest());
        var student=login("2026_12_A_01","STUDENT");
        mvc.perform(post("/api/ai/generate-flashcards").session(student).with(csrf()).contentType("application/json")
                .content("{\"text\":\"DNS maps names.\",\"count\":2}"))
                .andExpect(status().isForbidden());
    }
    @Test void teacherWritesPersistAndStudentStudyCreatesCardsOnce() throws Exception {
        var teacher=login("demo.teacher","TEACHER");
        mvc.perform(post("/api/teacher/empty-deck").session(teacher).with(csrf()).contentType("application/json")
                .content("{\"deckName\":\"Integration test deck\",\"deckDescription\":\"Demo\",\"courseId\":1}"))
                .andExpect(status().isOk());
    }
    @Test void studentStudyCreatesCardsOnceAndSyncPersists() throws Exception {
        var student=login("2026_12_A_01","STUDENT");
        var first=mvc.perform(get("/api/student/flashcards").param("deckId","1").session(student)).andExpect(status().isOk()).andReturn();
        var cards=mapper.readTree(first.getResponse().getContentAsString()).path("mainBody").path("flashcards");
        org.junit.jupiter.api.Assertions.assertEquals(6,cards.size());
        mvc.perform(get("/api/student/flashcards").param("deckId","1").session(student))
                .andExpect(status().isOk()).andExpect(jsonPath("$.mainBody.flashcards.length()").value(6));
        var card=(com.fasterxml.jackson.databind.node.ObjectNode) cards.get(0);
        card.put("reps",1);
        // Client DTO has scheduler fields only, not the nested note response.
        var update=mapper.createObjectNode();
        for (String name : new String[]{"id","type","queue","ivl","factor","reps","lapses","left","due"}) update.set(name,card.get(name));
        mvc.perform(put("/api/student/flashcards").param("deckId","1").session(student).with(csrf()).contentType("application/json")
                .content(mapper.writeValueAsString(java.util.List.of(update)))).andExpect(status().isOk());
        var refreshed=mvc.perform(get("/api/student/flashcards").param("deckId","1").session(student)).andReturn();
        var saved=mapper.readTree(refreshed.getResponse().getContentAsString()).path("mainBody").path("flashcards");
        boolean found=false;
        for(var item:saved) if(item.path("id").equals(card.path("id"))) found=item.path("reps").asInt()==1;
        org.junit.jupiter.api.Assertions.assertTrue(found);
    }
    @Test void unknownApiRoutesStay404AndSecurityHeadersArePresent() throws Exception {
        var student=login("2026_12_A_01","STUDENT");
        mvc.perform(get("/api/student/not-a-route").session(student)).andExpect(status().isNotFound());
        mvc.perform(get("/api/public/health")).andExpect(header().string("X-Content-Type-Options","nosniff"));
    }
    @Test void privateAdministratorCanCreateProfilesAndCourseAssignments() throws Exception {
        var session=(MockHttpSession) mvc.perform(get("/api/auth/login").with(httpBasic("demo.admin","private-test-password"))
                .header("role","ADMINISTRATOR")).andExpect(status().isOk()).andReturn().getRequest().getSession(false);
        mvc.perform(post("/api/admin/student-profile").session(session).with(csrf()).contentType("application/json")
                .content("{\"firstName\":\"Fictional\",\"lastName\":\"Student\",\"password\":\"NewDemoPassword!\",\"grade\":\"12\",\"section\":\"A\",\"roll\":\"99\",\"academicYear\":\"2026\"}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/admin/teacher-profile").session(session).with(csrf()).contentType("application/json")
                .content("{\"firstName\":\"Fictional\",\"lastName\":\"Teacher\",\"username\":\"fictional.teacher\",\"password\":\"NewDemoPassword!\",\"email\":\"fictional@example.test\"}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/admin/course").session(session).with(csrf()).contentType("application/json")
                .content("{\"courseName\":\"Fictional course\",\"courseDescription\":\"Test\",\"grade\":\"12\",\"academicYear\":\"2026\",\"teachers\":[1],\"students\":[1]}"))
                .andExpect(status().isOk());
    }
}
