package com.desafio.licencas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.desafio.licencas.dto.LicencaRequest;
import com.desafio.licencas.entity.Licenca;
import com.desafio.licencas.service.LicencaService;

import jakarta.validation.Valid;

// O controller só recebe a requisição HTTP e repassa ao service.
// Nenhuma regra de negócio mora aqui.
@RestController
@RequestMapping("/licencas")
public class LicencaController {

    private final LicencaService licencaService;

    public LicencaController(LicencaService licencaService) {
        this.licencaService = licencaService;
    }

    // GET /licencas          -> todas
    // GET /licencas?nome=zo  -> só as que têm "zo" no nome
    // required = false: sem o parâmetro, "nome" chega como null
    @GetMapping
    public List<Licenca> listarLicencas(@RequestParam(required = false) String nome) {
        if (nome == null || nome.isBlank()) {
            return licencaService.listarLicencas();
        }
        return licencaService.buscarPorNome(nome.trim());
    }

    // @PathVariable pega o {id} da URL. /licencas/5 -> id = 5
    @GetMapping("/{id}")
    public Licenca buscarPorId(@PathVariable Long id) {
        return licencaService.buscarPorId(id);
    }

    // 201 Created + a licença salva (com id) no corpo: o frontend lê esse JSON.
    // @Valid dispara as anotações do LicencaRequest.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Licenca adicionarLicenca(@Valid @RequestBody LicencaRequest request) {
        return licencaService.adicionarLicenca(request.paraLicenca());
    }

    @PutMapping("/{id}")
    public Licenca atualizarLicenca(@PathVariable Long id, @Valid @RequestBody LicencaRequest request) {
        return licencaService.atualizarLicenca(id, request.paraLicenca());
    }

    // 204 No Content: deu certo e não há nada para devolver
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirLicenca(@PathVariable Long id) {
        licencaService.excluirLicenca(id);
    }
}
