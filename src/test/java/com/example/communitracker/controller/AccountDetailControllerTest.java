package com.example.communitracker.controller;

import com.example.communitracker.core.Requester;
import com.example.communitracker.core.Result;
import com.example.communitracker.domain.Account;
import com.example.communitracker.security.SecurityConfig;
import com.example.communitracker.usecase.GetAccountUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountDetailController.class)
@Import(SecurityConfig.class)
class AccountDetailControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetAccountUseCase getAccountUseCase;

    @Test
    void shouldReturnAccountOnSuccess() throws Exception {
        var account = new Account(1L, "Minto", BigDecimal.valueOf(100));
        when(getAccountUseCase.execute(eq(1L), any(Requester.class))).thenReturn(new Result.Success<>(account));

        mockMvc.perform(get("/accounts/1").with(jwt().jwt(j -> j.subject("Minto"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.owner").value("Minto"))
                .andExpect(jsonPath("$.balance").value(100));
    }

    @Test
    void shouldReturnNotFoundOnFailure() throws Exception {
        when(getAccountUseCase.execute(eq(1L), any(Requester.class)))
                .thenReturn(new Result.Failure<>("Conta não encontrada."));

        mockMvc.perform(get("/accounts/1").with(jwt()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Conta não encontrada."));
    }

    @Test
    void shouldReturnUnauthorizedWithoutToken() throws Exception {
        mockMvc.perform(get("/accounts/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnForbiddenWhenAccountBelongsToSomeoneElse() throws Exception {
        when(getAccountUseCase.execute(eq(2L), any(Requester.class)))
                .thenReturn(new Result.Failure<>("Acesso negado à conta solicitada.", Result.Kind.FORBIDDEN));

        mockMvc.perform(get("/accounts/2").with(jwt().jwt(j -> j.subject("Minto"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Acesso negado à conta solicitada."));
    }

    @Test
    void shouldPassPrivilegedRequesterForManagerRole() throws Exception {
        var account = new Account(2L, "Outra Pessoa", BigDecimal.TEN);
        when(getAccountUseCase.execute(eq(2L), eq(new Requester("gerente", true))))
                .thenReturn(new Result.Success<>(account));

        mockMvc.perform(get("/accounts/2").with(jwt()
                        .jwt(j -> j.subject("gerente"))
                        .authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.owner").value("Outra Pessoa"));
    }
}
