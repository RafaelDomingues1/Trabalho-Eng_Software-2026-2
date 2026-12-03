package com.example.Stimenow;

import com.example.Stimenow.Controllers.EquipeController;
import com.example.Stimenow.Controllers.UsoEquipeController;
import com.example.Stimenow.Entities.ColaboradorEntity;
import com.example.Stimenow.Entities.EquipeEntity;
import com.example.Stimenow.Entities.ProgramaEntity;
import com.example.Stimenow.Entities.RegistroUsoEntity;
import com.example.Stimenow.Entities.VinculoEquipeEntity;
import com.example.Stimenow.Enums.PerfilEnum;
import com.example.Stimenow.Repositories.ColaboradorRepository;
import com.example.Stimenow.Repositories.EquipeRepository;
import com.example.Stimenow.Repositories.ProgramaRepository;
import com.example.Stimenow.Repositories.RegistroUsoRepository;
import com.example.Stimenow.Repositories.VinculoEquipeRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("demo")
class UsoEquipeControllerTests {
    @Autowired private UsoEquipeController controller;
    @Autowired private ColaboradorRepository colaboradores;
    @Autowired private EquipeRepository equipes;
    @Autowired private VinculoEquipeRepository vinculos;
    @Autowired private ProgramaRepository programas;
    @Autowired private RegistroUsoRepository registros;

    private MockMvc mvc;
    private ColaboradorEntity gerente, outroGerente, comum, ana, bruno;
    private EquipeEntity equipe, equipeVazia;
    private ProgramaEntity ide, navegador;
    private List<RegistroUsoEntity> registrosCriados;

    @BeforeEach
    void cadastrar() {
        mvc = MockMvcBuilders.standaloneSetup(controller).build();
        gerente = conta("Gerente GR02", PerfilEnum.GERENTE);
        outroGerente = conta("Outro Gerente GR02", PerfilEnum.GERENTE);
        comum = conta("Colaborador Comum GR02", PerfilEnum.COLABORADOR);
        ana = conta("Ana GR02", PerfilEnum.COLABORADOR);
        bruno = conta("Bruno GR02", PerfilEnum.COLABORADOR);
        equipe = equipes.save(new EquipeEntity("Time GR02", gerente));
        equipeVazia = equipes.save(new EquipeEntity("Time vazio GR02", gerente));
        vinculos.save(new VinculoEquipeEntity(ana, equipe, Instant.now()));
        vinculos.save(new VinculoEquipeEntity(bruno, equipe, Instant.now()));
        ide = programa("IDE GR02");
        navegador = programa("Navegador GR02");
        var hoje = LocalDate.now();
        registrosCriados = registros.saveAll(List.of(
                registro(ana, ide, hoje.atTime(8, 0), hoje.atTime(10, 0)),            // 120 min
                registro(ana, navegador, hoje.atTime(10, 0), hoje.atTime(10, 30)),    // 30 min
                registro(bruno, ide, hoje.atTime(9, 0), hoje.atTime(10, 30))));       // 90 min
    }

    @AfterEach
    void limpar() {
        registros.deleteAll(registrosCriados);
        var ids = List.of(ana.getId(), bruno.getId());
        vinculos.deleteAll(vinculos.findAll().stream()
                .filter(v -> ids.contains(v.getColaborador().getId())).toList());
        equipes.deleteAll(List.of(equipe, equipeVazia));
        programas.deleteAll(List.of(ide, navegador));
        colaboradores.deleteAll(List.of(gerente, outroGerente, comum, ana, bruno));
    }

    @Test
    void visaoConsolidadaSomaEquipeEMediaPorColaborador() throws Exception {
        mvc.perform(get(url(equipe)).session(sessao(gerente)))      // padrões: CONSOLIDADA e últimos 7 dias
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.visao").value("CONSOLIDADA"))
                .andExpect(jsonPath("$.periodo").value("ULTIMOS_7_DIAS"))
                .andExpect(jsonPath("$.porDia.length()").value(7))
                .andExpect(jsonPath("$.totalMinutos").value(240))
                .andExpect(jsonPath("$.totalFormatado").value("4h 0min"))
                .andExpect(jsonPath("$.mediaMinutos").value(120))
                .andExpect(jsonPath("$.mediaFormatada").value("2h 0min"))
                .andExpect(jsonPath("$.porDia[6].programas[0].nome").value("IDE GR02"))
                .andExpect(jsonPath("$.porDia[6].programas[0].formatado").value("3h 30min"))
                .andExpect(jsonPath("$.porDia[6].programas[1].formatado").value("0h 30min"))
                .andExpect(jsonPath("$.porColaborador[0].nome").value("Ana GR02"))
                .andExpect(jsonPath("$.porColaborador[0].formatado").value("2h 30min"))
                .andExpect(jsonPath("$.porColaborador[0].programas[0].nome").value("IDE GR02"))
                .andExpect(jsonPath("$.porColaborador[0].programas[0].formatado").value("2h 0min"))
                .andExpect(jsonPath("$.semDados").value(false));
    }

    @Test
    void visaoIndividualMostraDiasEProporcaoPorAplicativo() throws Exception {
        mvc.perform(get(url(equipe)).param("visao", "INDIVIDUAL").param("periodo", "HOJE")
                        .param("colaboradorId", ana.getId().toString()).session(sessao(gerente)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.porDia.length()").value(1))
                .andExpect(jsonPath("$.porDia[0].formatado").value("2h 30min"))
                .andExpect(jsonPath("$.porDia[0].programas[0].nome").value("IDE GR02"))
                .andExpect(jsonPath("$.porDia[0].programas[0].minutos").value(120))
                .andExpect(jsonPath("$.porPrograma[0].nome").value("IDE GR02"))
                .andExpect(jsonPath("$.porPrograma[0].percentual").value(80.0))
                .andExpect(jsonPath("$.porPrograma[1].nome").value("Navegador GR02"))
                .andExpect(jsonPath("$.porPrograma[1].percentual").value(20.0))
                .andExpect(jsonPath("$.mediaMinutos").doesNotExist());
    }

    @Test
    void periodoSemRegistrosRetornaMensagemAmigavel() throws Exception {
        var fim = LocalDate.now().minusDays(30);
        mvc.perform(get(url(equipe)).param("periodo", "PERSONALIZADO")
                        .param("inicio", fim.minusDays(2).toString()).param("fim", fim.toString())
                        .session(sessao(gerente)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.semDados").value(true))
                .andExpect(jsonPath("$.mensagem", containsString("Não há registros de uso")));
    }

    @Test
    void equipeSemColaboradoresRetornaMensagemInformativa() throws Exception {
        mvc.perform(get(url(equipeVazia)).session(sessao(gerente)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.semDados").value(true))
                .andExpect(jsonPath("$.mensagem", containsString("ainda não tem colaboradores")));
    }

    @Test
    void validaPeriodoEVisao() throws Exception {
        var s = sessao(gerente);
        mvc.perform(get(url(equipe)).param("periodo", "PERSONALIZADO").session(s))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem", containsString("Informe a data inicial")));
        mvc.perform(get(url(equipe)).param("periodo", "PERSONALIZADO")
                        .param("inicio", "2026-12-10").param("fim", "2026-12-01").session(s))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem", containsString("posterior")));
        mvc.perform(get(url(equipe)).param("visao", "INDIVIDUAL").session(s))
                .andExpect(status().isBadRequest());
        mvc.perform(get(url(equipe)).param("visao", "INDIVIDUAL")
                        .param("colaboradorId", comum.getId().toString()).session(s))
                .andExpect(status().isNotFound());
        mvc.perform(get(url(equipe)).param("periodo", "ONTEM").session(s)).andExpect(status().isBadRequest());
    }

    @Test
    void exigeLoginPerfilGerenteEEquipeDoProprioGerente() throws Exception {
        mvc.perform(get(url(equipe))).andExpect(status().isUnauthorized());
        mvc.perform(get(url(equipe)).session(sessao(comum))).andExpect(status().isForbidden());
        mvc.perform(get(url(equipe)).session(sessao(outroGerente))).andExpect(status().isForbidden());
        mvc.perform(get(url(equipe)).session(sessao(gerente))).andExpect(status().isOk());
    }

    private String url(EquipeEntity e) {
        return "/api/equipes/" + e.getId() + "/uso";
    }

    private MockHttpSession sessao(ColaboradorEntity conta) {
        var sessao = new MockHttpSession();
        sessao.setAttribute(EquipeController.CONTA, conta.getId());
        return sessao;
    }

    private ColaboradorEntity conta(String nome, PerfilEnum perfil) {
        var id = UUID.randomUUID().toString().substring(0, 8);
        var c = new ColaboradorEntity();
        c.setName(nome);
        c.setUsername("gr02-" + id);
        c.setEmail("gr02-" + id + "@teste.invalid");
        c.setEspecializacao("Teste");
        c.setPassword("senha-de-teste-123");
        c.setPerfil(perfil);
        return colaboradores.save(c);
    }

    private ProgramaEntity programa(String nome) {
        var p = new ProgramaEntity();
        p.setNome(nome);
        return programas.save(p);
    }

    private RegistroUsoEntity registro(ColaboradorEntity c, ProgramaEntity p, LocalDateTime inicio, LocalDateTime fim) {
        var r = new RegistroUsoEntity();
        r.setColaborador(c);
        r.setPrograma(p);
        r.setInicio(inicio);
        r.setFim(fim);
        return r;
    }
}
