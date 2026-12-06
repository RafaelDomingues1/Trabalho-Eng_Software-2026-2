package com.example.Stimenow;

import com.example.Stimenow.Controllers.AcessoEquipeDemoController;
import com.example.Stimenow.Controllers.EquipeController;
import com.example.Stimenow.Entities.CodigoEquipeEntity;
import com.example.Stimenow.Entities.ColaboradorEntity;
import com.example.Stimenow.Entities.EquipeEntity;
import com.example.Stimenow.Entities.VinculoEquipeEntity;
import com.example.Stimenow.Enums.PerfilEnum;
import com.example.Stimenow.Repositories.CodigoEquipeRepository;
import com.example.Stimenow.Repositories.ColaboradorRepository;
import com.example.Stimenow.Repositories.EquipeRepository;
import com.example.Stimenow.Repositories.VinculoEquipeRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("demo")
class EquipeControllerTests {
    private static final String VINCULO = "/api/equipes/vinculo";
    private static final String PAINEL = "/api/equipes/painel";
    private static final String LOGIN = "/api/equipes/demo/login";

    @Autowired private EquipeController controller;
    @Autowired private AcessoEquipeDemoController acesso;
    @Autowired private ColaboradorRepository colaboradores;
    @Autowired private EquipeRepository equipes;
    @Autowired private CodigoEquipeRepository codigos;
    @Autowired private VinculoEquipeRepository vinculos;

    private MockMvc mvc;
    private ColaboradorEntity colaborador;
    private ColaboradorEntity gerente;
    private ColaboradorEntity outroGerente;
    private MockHttpSession sessaoColaborador;
    private MockHttpSession sessaoGerente;
    private EquipeEntity plataforma;
    private EquipeEntity produto;
    private String codigoPlataforma;
    private String codigoProduto;
    private String codigoRevogado;

    @BeforeEach
    void cadastrarEquipesECodigos() {
        mvc = MockMvcBuilders.standaloneSetup(controller, acesso).build();
        colaborador = conta("Camila", PerfilEnum.COLABORADOR);
        gerente = conta("Gerente de Plataforma", PerfilEnum.GERENTE);
        outroGerente = conta("Gerente de Produto", PerfilEnum.GERENTE);
        sessaoColaborador = sessao(colaborador);
        sessaoGerente = sessao(gerente);
        plataforma = equipes.save(new EquipeEntity("Plataforma", gerente));
        produto = equipes.save(new EquipeEntity("Produto", outroGerente));
        codigoPlataforma = cadastrarCodigo(plataforma, true);
        codigoProduto = cadastrarCodigo(produto, true);
        codigoRevogado = cadastrarCodigo(plataforma, false);
    }

    @AfterEach
    void removerDadosDesteTeste() {
        var historico = vinculos.findAll().stream()
                .filter(vinculo -> vinculo.getColaborador().getId().equals(colaborador.getId())).toList();
        vinculos.deleteAll(historico);
        codigos.deleteAllById(List.of(codigoPlataforma, codigoProduto, codigoRevogado));
        equipes.deleteAll(List.of(plataforma, produto));
        colaboradores.deleteAll(List.of(colaborador, gerente, outroGerente));
    }

    @Test
    void ingressoValidoApareceApenasNoPainelDoGerenteResponsavel() throws Exception {
        mvc.perform(get(VINCULO).session(sessaoColaborador)).andExpect(status().isNoContent());
        mvc.perform(get(PAINEL).session(sessaoGerente)).andExpect(jsonPath("$[0].membros").isEmpty());

        ingressar(" " + codigoPlataforma.toLowerCase(java.util.Locale.ROOT) + " ", sessaoColaborador)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.equipe").value("Plataforma"))
                .andExpect(jsonPath("$.dataInicio").isNotEmpty());
        mvc.perform(get(VINCULO).session(sessaoColaborador)).andExpect(jsonPath("$.equipe").value("Plataforma"));
        mvc.perform(get(PAINEL).session(sessaoGerente))
                .andExpect(jsonPath("$[0].membros[0].nome").value("Camila"))
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get(PAINEL).session(sessao(outroGerente)))
                .andExpect(jsonPath("$[0].equipe").value("Produto"))
                .andExpect(jsonPath("$[0].membros").isEmpty());
    }

    @Test
    void rejeitaCodigoInexistenteRevogadoOuEmBranco() throws Exception {
        for (String codigo : List.of("INEXISTENTE", codigoRevogado)) {
            ingressar(codigo, sessaoColaborador).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.mensagem", containsString("inválido ou revogado")));
        }
        ingressar(" ", sessaoColaborador).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem", containsString("Informe o código")));
        assertThat(vinculos.findByColaboradorIdAndDataTerminoIsNull(colaborador.getId())).isEmpty();
        mvc.perform(get(PAINEL).session(sessaoGerente)).andExpect(jsonPath("$[0].membros").isEmpty());
    }

    @Test
    void rejeitaSegundoIngressoNaMesmaEquipeEOuEmOutra() throws Exception {
        ingressar(codigoPlataforma, sessaoColaborador).andExpect(status().isCreated());
        var original = vinculos.findByColaboradorIdAndDataTerminoIsNull(colaborador.getId()).orElseThrow();
        for (String codigo : List.of(codigoPlataforma, codigoProduto)) {
            ingressar(codigo, sessaoColaborador).andExpect(status().isConflict())
                    .andExpect(jsonPath("$.mensagem", containsString("já está vinculado")));
        }
        var atual = vinculos.findByColaboradorIdAndDataTerminoIsNull(colaborador.getId()).orElseThrow();
        assertThat(atual.getId()).isEqualTo(original.getId());
        assertThat(atual.getDataInicio()).isEqualTo(original.getDataInicio());
    }

    @Test
    void cancelarMantemMembroEConfirmarPreservaHistoricoELiberaNovoIngresso() throws Exception {
        ingressar(codigoPlataforma, sessaoColaborador).andExpect(status().isCreated());
        UUID id = vinculos.findByColaboradorIdAndDataTerminoIsNull(colaborador.getId()).orElseThrow().getId();

        decidirSaida(id, false).andExpect(status().isOk()).andExpect(jsonPath("$.dataTermino").doesNotExist());
        mvc.perform(get(PAINEL).session(sessaoGerente)).andExpect(jsonPath("$[0].membros.length()").value(1));

        decidirSaida(id, true).andExpect(status().isOk()).andExpect(jsonPath("$.dataTermino").isNotEmpty());
        var historico = vinculos.findById(id).orElseThrow();
        assertThat(historico.getDataTermino()).isAfterOrEqualTo(historico.getDataInicio());
        mvc.perform(get(VINCULO).session(sessaoColaborador)).andExpect(status().isNoContent());
        mvc.perform(get(PAINEL).session(sessaoGerente)).andExpect(jsonPath("$[0].membros").isEmpty());

        ingressar(codigoProduto, sessaoColaborador).andExpect(status().isCreated())
                .andExpect(jsonPath("$.equipe").value("Produto"));
        decidirSaida(id, true).andExpect(status().isConflict());
        mvc.perform(get(PAINEL).session(sessao(outroGerente)))
                .andExpect(jsonPath("$[0].membros[0].nome").value("Camila"));
    }

    @Test
    void exigeSessaoEPerfisCorretos() throws Exception {
        mvc.perform(post(VINCULO).contentType(APPLICATION_JSON)
                .content("{\"codigo\":\"%s\",\"colaboradorId\":\"%s\"}"
                        .formatted(codigoPlataforma, colaborador.getId())))
                .andExpect(status().isUnauthorized());
        ingressar(codigoPlataforma, sessaoGerente).andExpect(status().isForbidden());
        mvc.perform(get(PAINEL).session(sessaoColaborador)).andExpect(status().isForbidden());
        assertThat(vinculos.findByColaboradorIdAndDataTerminoIsNull(colaborador.getId())).isEmpty();
    }

    @Test
    void loginDemoAbreSessaoELogoutRevogaAcesso() throws Exception {
        var sessao = (MockHttpSession) mvc.perform(post(LOGIN).contentType(APPLICATION_JSON)
                .content("{\"usuario\":\"cb01-gerente\",\"senha\":\"AulaCB01-2026\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.perfil").value("GERENTE"))
                .andReturn().getRequest().getSession(false);
        mvc.perform(get(PAINEL).session(sessao)).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].equipe", org.hamcrest.Matchers.hasItem("Plataforma")));
        mvc.perform(post("/api/equipes/demo/logout").contentType(APPLICATION_JSON).session(sessao))
                .andExpect(status().isNoContent());
        mvc.perform(get(PAINEL).session(sessao)).andExpect(status().isUnauthorized());
    }

    @Test
    void doisIngressosSimultaneosGravamUmUnicoVinculo() throws Exception {
        var trabalhadores = Executors.newFixedThreadPool(2);
        var prontos = new CountDownLatch(2);
        var iniciar = new CountDownLatch(1);
        try {
            var primeira = trabalhadores.submit(() -> ingressarEmParalelo(codigoPlataforma, prontos, iniciar));
            var segunda = trabalhadores.submit(() -> ingressarEmParalelo(codigoProduto, prontos, iniciar));
            assertThat(prontos.await(5, TimeUnit.SECONDS)).isTrue();
            iniciar.countDown();
            assertThat(List.of(primeira.get(10, TimeUnit.SECONDS), segunda.get(10, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(201, 409);
        } finally {
            trabalhadores.shutdownNow();
        }
        assertThat(vinculos.findByColaboradorIdAndDataTerminoIsNull(colaborador.getId())).isPresent();
    }

    @Test
    void bancoRejeitaSegundoVinculoMesmoSemPassarPeloService() {
        vinculos.saveAndFlush(new VinculoEquipeEntity(colaborador, plataforma, Instant.now()));
        assertThatThrownBy(() -> vinculos.saveAndFlush(new VinculoEquipeEntity(colaborador, produto, Instant.now())))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("uq_vinculo_equipe_colaborador_ativo");
    }

    private int ingressarEmParalelo(String codigo, CountDownLatch prontos, CountDownLatch iniciar) throws Exception {
        prontos.countDown();
        assertThat(iniciar.await(5, TimeUnit.SECONDS)).isTrue();
        return ingressar(codigo, sessao(colaborador)).andReturn().getResponse().getStatus();
    }

    private ResultActions ingressar(String codigo, MockHttpSession sessao) throws Exception {
        return mvc.perform(post(VINCULO).session(sessao).contentType(APPLICATION_JSON)
                .content("{\"codigo\":\"%s\"}".formatted(codigo)));
    }

    private ResultActions decidirSaida(UUID id, boolean confirmar) throws Exception {
        return mvc.perform(post(VINCULO + "/{id}/saida", id).session(sessaoColaborador)
                .contentType(APPLICATION_JSON).content("{\"confirmar\":%b}".formatted(confirmar)));
    }

    private ColaboradorEntity conta(String nome, PerfilEnum perfil) {
        var conta = new ColaboradorEntity();
        conta.setName(nome);
        conta.setUsername("teste-" + UUID.randomUUID());
        conta.setEmail(conta.getUsername() + "@teste.invalid");
        conta.setEspecializacao("Testes");
        conta.setPerfil(perfil);
        return colaboradores.save(conta);
    }

    private MockHttpSession sessao(ColaboradorEntity conta) {
        var sessao = new MockHttpSession();
        sessao.setAttribute(EquipeController.CONTA, conta.getId());
        return sessao;
    }

    private String cadastrarCodigo(EquipeEntity equipe, boolean ativo) {
        String codigo = "CB01-" + UUID.randomUUID().toString().toUpperCase(java.util.Locale.ROOT);
        return codigos.save(new CodigoEquipeEntity(codigo, equipe, ativo)).getCodigo();
    }
}
