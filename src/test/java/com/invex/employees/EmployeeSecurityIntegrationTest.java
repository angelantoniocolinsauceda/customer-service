package com.invex.employees;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:secure;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "api.security.username=test-api",
        "api.security.password=test-secret"
})
@ActiveProfiles("prod")
@AutoConfigureMockMvc
class EmployeeSecurityIntegrationTest {
    @Autowired MockMvc mvc;

    @Test void rejectsAnonymousAndInvalidCredentials() throws Exception {
        mvc.perform(get("/employees")).andExpect(status().isUnauthorized());
        mvc.perform(get("/employees").headers(basicAuth("test-api", "wrong")))
                .andExpect(status().isUnauthorized());
    }

    @Test void acceptsConfiguredCredentialsAndKeepsHealthPublic() throws Exception {
        mvc.perform(get("/employees").headers(basicAuth("test-api", "test-secret")))
                .andExpect(status().isOk());
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }

    private HttpHeaders basicAuth(String username, String password) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(username, password);
        return headers;
    }
}
