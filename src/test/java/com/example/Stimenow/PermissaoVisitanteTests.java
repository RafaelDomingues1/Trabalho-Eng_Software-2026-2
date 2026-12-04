package com.example.Stimenow;

import com.example.Stimenow.Repositories.RegistroUsoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("demo")
@Transactional
class PermissaoVisitanteTests {
    @Autowired WebApplicationContext contexto;
    @Autowired RegistroUsoRepository registros;

    @Test
    void negativaNovaTentativaRetornoERecarga() throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(contexto).build();
        var visitante = new MockHttpSession();
        var api = "/api/monitoramento";
        long antes = registros.count();
        mvc.perform(get(api).session(visitante)).andExpect(jsonPath("$.etapa").value("explicacao"));
        mvc.perform(post(api + "/solicitar").session(visitante)).andExpect(status().isOk());
        mvc.perform(post(api + "/simulador").param("escolha", "NEGADA").session(visitante)).andExpect(status().isOk());
        mvc.perform(post(api + "/retornar").session(visitante)).andExpect(jsonPath("$.etapa").value("negado"));
        mvc.perform(post(api + "/solicitar").session(visitante)).andExpect(status().isOk());
        mvc.perform(post(api + "/simulador").param("escolha", "CONCEDIDA").session(visitante)).andExpect(status().isOk());
        assertThat(registros.count()).isEqualTo(antes);
        var resultado = mvc.perform(post(api + "/retornar").session(visitante))
                .andExpect(jsonPath("$.intervalo.id").exists()).andReturn().getResponse().getContentAsString();
        mvc.perform(post(api + "/retornar").session(visitante)).andExpect(content().string(resultado));
        mvc.perform(get(api).session(visitante)).andExpect(content().string(resultado));
        mvc.perform(get(api).session(new MockHttpSession())).andExpect(jsonPath("$.etapa").value("explicacao"));
        assertThat(registros.count()).isEqualTo(antes + 1);
    }
}
