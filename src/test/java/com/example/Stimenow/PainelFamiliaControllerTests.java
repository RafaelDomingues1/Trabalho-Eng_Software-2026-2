package com.example.Stimenow;

import com.example.Stimenow.Controllers.PainelFamiliaController;
import com.example.Stimenow.Entities.*;
import com.example.Stimenow.Repositories.*;
import com.example.Stimenow.Services.AcessoFamiliar;
import jakarta.servlet.http.Cookie;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PainelFamiliaControllerTests {
    final ResponsavelRepository contas = mock(ResponsavelRepository.class);
    final FilhoRepository filhos = mock(FilhoRepository.class);
    final MockMvc mvc = MockMvcBuilders.standaloneSetup(
            new PainelFamiliaController(new AcessoFamiliar(contas, filhos))).build();
    final String painel = "/api/responsavel/painel";

    @Test
    void visitantePrecisaEntrar() throws Exception {
        mvc.perform(get(painel)).andExpect(status().isUnauthorized());
        verifyNoInteractions(filhos);
    }

    @Test
    void filhoNaoPodeAbrirPainel() throws Exception {
        UUID dispositivo = UUID.randomUUID();
        when(filhos.findByDispositivo(dispositivo)).thenReturn(Optional.of(
                new FilhoEntity(new FamiliaEntity("Oliveira","CASA-724",null), "Lia", dispositivo)));
        mvc.perform(get(painel).cookie(new Cookie("stime_dispositivo", dispositivo.toString())))
                .andExpect(status().isForbidden());
        verify(filhos, never()).findByFamiliaIdOrderByNomeAsc(any());
    }

    @Test
    void credenciaisInvalidasNaoAbremSessao() throws Exception {
        mvc.perform(post("/api/responsavel/login").contentType("application/json")
                .content("{\"usuario\":\"inexistente\",\"senha\":\"incorreta\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginLimitaConsultaAFamiliaDaContaESairRevogaSessao() throws Exception {
        UUID idConta = UUID.randomUUID();
        UUID idFamilia = UUID.randomUUID();
        FamiliaEntity familia = mock(FamiliaEntity.class);
        when(familia.getId()).thenReturn(idFamilia);
        when(familia.getNome()).thenReturn("Família Oliveira");
        ResponsavelEntity conta = spy(new ResponsavelEntity("oliveira",
                new BCryptPasswordEncoder().encode("senha-de-teste"), familia));
        when(conta.getId()).thenReturn(idConta);
        when(contas.findByUsuario("oliveira")).thenReturn(Optional.of(conta));
        when(contas.findById(idConta)).thenReturn(Optional.of(conta));
        when(filhos.findByFamiliaIdOrderByNomeAsc(idFamilia)).thenReturn(List.of(
                new FilhoEntity(familia, "Lia", UUID.randomUUID())));

        MockHttpSession sessao = (MockHttpSession) mvc.perform(post("/api/responsavel/login")
                .contentType("application/json").content("{\"usuario\":\"oliveira\",\"senha\":\"senha-de-teste\"}"))
                .andExpect(status().isNoContent()).andReturn().getRequest().getSession(false);
        UUID outraFamilia = UUID.randomUUID();
        mvc.perform(get(painel).session(sessao).param("familiaId", outraFamilia.toString()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.familia").value("Família Oliveira"))
                .andExpect(jsonPath("$.membros.length()").value(1)).andExpect(jsonPath("$.membros[0]").value("Lia"));
        verify(filhos, never()).findByFamiliaIdOrderByNomeAsc(outraFamilia);
        mvc.perform(post("/api/responsavel/logout").session(sessao).contentType("application/json").content("{}"))
                .andExpect(status().isNoContent());
        org.junit.jupiter.api.Assertions.assertTrue(sessao.isInvalid());
    }
}
