package com.desafio.licencas;

import static org.hamcrest.Matchers.closeTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.desafio.licencas.entity.Licenca;
import com.desafio.licencas.repository.LicencaRepository;

import java.math.BigDecimal;

// Testes da API. Sobe a aplicação inteira (com o banco em memória
// de src/test/resources) e faz requisições HTTP de mentira com o MockMvc,
// sem precisar abrir a porta 8080. É o equivalente ao TestClient do Flask/FastAPI.
//
// Rode com: .\mvnw.cmd test
@SpringBootTest
@AutoConfigureMockMvc
class LicencaControllerTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private LicencaRepository repository;

    // Roda antes de CADA teste: começa sempre com o banco vazio,
    // para um teste não depender do que o outro cadastrou
    @BeforeEach
    void limparBanco() {
        repository.deleteAll();
    }

    // Atalho para cadastrar direto no banco, sem passar pela API
    private Licenca salvar(String nome, int contratadas, int utilizadas, String valor) {
        return repository.save(new Licenca(nome, contratadas, utilizadas, new BigDecimal(valor)));
    }

    @Test
    void cadastraEDevolveALicencaComId() throws Exception {
        mvc.perform(post("/licencas")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nomeSoftware":"Zoom","quantidadeContratada":100,"quantidadeUtilizada":50,"valorMensal":2500}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.nomeSoftware").value("Zoom"))
            .andExpect(jsonPath("$.percentualOcupacao").value(50.0));
    }

    @Test
    void recusaUtilizadasMaiorQueContratadas() throws Exception {
        mvc.perform(post("/licencas")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nomeSoftware":"Teste","quantidadeContratada":10,"quantidadeUtilizada":15,"valorMensal":100}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.mensagem").value(
                "O número de licenças utilizadas não pode ser maior que o número de licenças contratadas."));
    }

    @Test
    void recusaCamposAusentesENegativos() throws Exception {
        // Sem nome e sem valorMensal, e contratadas negativa: cada campo traz seu motivo
        mvc.perform(post("/licencas")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"quantidadeContratada":-1,"quantidadeUtilizada":0}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.mensagem").value("Dados inválidos."))
            .andExpect(jsonPath("$.campos.nomeSoftware").exists())
            .andExpect(jsonPath("$.campos.valorMensal").exists())
            .andExpect(jsonPath("$.campos.quantidadeContratada").exists());
    }

    @Test
    void recusaJsonComTipoErrado() throws Exception {
        mvc.perform(post("/licencas")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nomeSoftware":"X","quantidadeContratada":"abc","quantidadeUtilizada":0,"valorMensal":1}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.mensagem").exists());
    }

    @Test
    void buscaPorIdOu404() throws Exception {
        Licenca zoom = salvar("Zoom", 100, 50, "2500");

        mvc.perform(get("/licencas/" + zoom.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nomeSoftware").value("Zoom"));

        mvc.perform(get("/licencas/999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.mensagem").value("Licença com id 999 não encontrada."));
    }

    @Test
    void atualizaLicencaExistente() throws Exception {
        Licenca zoom = salvar("Zoom", 100, 50, "2500");

        mvc.perform(put("/licencas/" + zoom.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nomeSoftware":"Zoom Pro","quantidadeContratada":200,"quantidadeUtilizada":150,"valorMensal":4000}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(zoom.getId()))
            .andExpect(jsonPath("$.nomeSoftware").value("Zoom Pro"))
            .andExpect(jsonPath("$.quantidadeContratada").value(200));
    }

    @Test
    void atualizarIdInexistenteDa404() throws Exception {
        mvc.perform(put("/licencas/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nomeSoftware":"X","quantidadeContratada":1,"quantidadeUtilizada":1,"valorMensal":1}
                    """))
            .andExpect(status().isNotFound());
    }

    @Test
    void excluiEDepoisDa404() throws Exception {
        Licenca zoom = salvar("Zoom", 100, 50, "2500");

        mvc.perform(delete("/licencas/" + zoom.getId()))
            .andExpect(status().isNoContent());

        mvc.perform(delete("/licencas/" + zoom.getId()))
            .andExpect(status().isNotFound());
    }

    @Test
    void buscaPorParteDoNome() throws Exception {
        salvar("Zoom", 100, 50, "2500");
        salvar("Slack", 300, 280, "9500");

        mvc.perform(get("/licencas").param("nome", "zo"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].nomeSoftware").value("Zoom"));
    }

    // Zoom, Slack e Figma: 3 licenças, 420 contratadas, 348 utilizadas, 82,857% e R$ 12.900
    @Test
    void dashboardSomaTudo() throws Exception {
        salvar("Zoom", 100, 50, "2500");
        salvar("Slack", 300, 280, "9500");
        salvar("Figma", 20, 18, "900");

        mvc.perform(get("/dashboard"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalLicencas").value(3))
            .andExpect(jsonPath("$.totalContratado").value(420))
            .andExpect(jsonPath("$.totalUtilizado").value(348))
            .andExpect(jsonPath("$.percentualOcupacao").value(closeTo(82.857, 0.001)))
            .andExpect(jsonPath("$.custoMensalTotal").value(12900));
    }
}
