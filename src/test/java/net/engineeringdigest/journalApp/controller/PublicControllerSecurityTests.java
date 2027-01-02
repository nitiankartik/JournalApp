package net.engineeringdigest.journalApp.controller;

import net.engineeringdigest.journalApp.Entity.User;
import net.engineeringdigest.journalApp.config.SpringSecurity;
import net.engineeringdigest.journalApp.filter.JwtFilter;
import net.engineeringdigest.journalApp.repository.UserRepository;
import net.engineeringdigest.journalApp.service.UserDetailsServiceImpl;
import net.engineeringdigest.journalApp.service.UserService;
import net.engineeringdigest.journalApp.utils.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PublicController.class)
@Import({SpringSecurity.class, UserDetailsServiceImpl.class, JwtUtil.class, JwtFilter.class})
@ActiveProfiles("dev")
class PublicControllerSecurityTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @MockBean
    private UserService userService;

    @MockBean
    private UserRepository userRepository;

    @Test
    void loginWithValidCredentialsReturnsJwt() throws Exception {
        User user = User.builder()
                .username("alice")
                .password(passwordEncoder.encode("secret"))
                .roles(Collections.singletonList("USER"))
                .build();
        when(userRepository.findByUsername("alice")).thenReturn(user);

        String jwt = mockMvc.perform(post("/public/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"secret\"}"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        org.junit.jupiter.api.Assertions.assertEquals("alice", jwtUtil.extractUsername(jwt));
    }

    @Test
    void loginWithInvalidCredentialsReturnsUnauthorized() throws Exception {
        User user = User.builder()
                .username("alice")
                .password(passwordEncoder.encode("secret"))
                .roles(Collections.singletonList("USER"))
                .build();
        when(userRepository.findByUsername("alice")).thenReturn(user);

        mockMvc.perform(post("/public/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("incorrect username/password"));
    }

    @Test
    void protectedRouteRejectsUnauthenticatedAndAllowsValidJwt() throws Exception {
        User user = User.builder()
                .username("alice")
                .password(passwordEncoder.encode("secret"))
                .roles(Collections.singletonList("USER"))
                .build();
        when(userRepository.findByUsername("alice")).thenReturn(user);

        mockMvc.perform(get("/journal/all"))
                .andExpect(status().isForbidden());

        String jwt = jwtUtil.generateToken("alice");
        mockMvc.perform(get("/journal/all")
                        .header("Authorization", "Bearer " + jwt))
                .andExpect(status().isNotFound());
    }
}
