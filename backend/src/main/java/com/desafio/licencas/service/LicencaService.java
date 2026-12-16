package com.desafio.licencas.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.desafio.licencas.dto.DashboardResponse;
import com.desafio.licencas.entity.Licenca;
import com.desafio.licencas.exception.LicencaNaoEncontradaException;
import com.desafio.licencas.repository.LicencaRepository;

// @Service: aqui ficam as regras de negócio. O Spring cria um único objeto desta
// classe e o entrega aos controllers (substitui o "new LicencaService()" do Main).
@Service
public class LicencaService {

    private final LicencaRepository licencas;

    public LicencaService(LicencaRepository licencas) {
        this.licencas = licencas;
    }

    public Licenca adicionarLicenca(Licenca licenca) {
        validarRegras(licenca);
        // save devolve a licença já com o id gerado pelo banco; o controller a devolve no JSON
        return licencas.save(licenca);
    }

    public List<Licenca> listarLicencas() {
        return licencas.findAll();
    }

    // Busca por parte do nome, sem diferenciar maiúsculas
    public List<Licenca> buscarPorNome(String nome) {
        return licencas.findByNomeSoftwareContainingIgnoreCase(nome);
    }

    // findById devolve um Optional (uma "caixa" que pode estar vazia, como None em Python).
    // orElseThrow abre a caixa ou, se estiver vazia, lança a exceção que vira 404.
    public Licenca buscarPorId(Long id) {
        return licencas.findById(id)
                .orElseThrow(() -> new LicencaNaoEncontradaException(id));
    }

    // Buscar, alterar e salvar. Se o id não existir, buscarPorId já lança o 404.
    public Licenca atualizarLicenca(Long id, Licenca dados) {
        validarRegras(dados);
        Licenca licenca = buscarPorId(id);
        licenca.atualizar(
            dados.getNomeSoftware(),
            dados.getQuantidadeContratada(),
            dados.getQuantidadeUtilizada(),
            dados.getValorMensal()
        );
        return licencas.save(licenca);
    }

    // Confere se existe antes de apagar, para devolver 404 em vez de não fazer nada
    public void excluirLicenca(Long id) {
        Licenca licenca = buscarPorId(id);
        licencas.delete(licenca);
    }

    // Regra usada no cadastro e na edição. Fica num método private em vez de copiada
    // nos dois lugares: se a regra mudar, muda só aqui.
    // Quem conhece a regra lança a exceção; o GlobalExceptionHandler a captura e responde 400.
    private void validarRegras(Licenca licenca) {
        if (licenca.getQuantidadeContratada() < 0 || licenca.getQuantidadeUtilizada() < 0 || licenca.getValorMensal().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valores negativos não são permitidos.");
        }
        else if (licenca.getQuantidadeUtilizada() > licenca.getQuantidadeContratada()) {
            throw new IllegalArgumentException("O número de licenças utilizadas não pode ser maior que o número de licenças contratadas.");
        }
    }

    public int totalLicencas() {
        return (int) licencas.count();
    }

    public BigDecimal totalValorMensal() {
        BigDecimal total = BigDecimal.ZERO;
        for (Licenca licenca : licencas.findAll()) {
            // BigDecimal é imutável: add devolve um novo valor, por isso o "total = "
            total = total.add(licenca.getValorMensal());
        }
        return total;
    }

    public int totalContratadas() {
        int total = 0;
        for (Licenca licenca : licencas.findAll()) {
            total += licenca.getQuantidadeContratada();
        }
        return total;
    }

    public int totalUtilizadas() {
        int total = 0;
        for (Licenca licenca : licencas.findAll()) {
            total += licenca.getQuantidadeUtilizada();
        }
        return total;
    }

    public double totalOcupacao() {
        int totalContratadas = totalContratadas();
        if (totalContratadas == 0) {
            return 0.0; // Evita divisão por zero
        }
        return (double) totalUtilizadas() / totalContratadas * 100;
    }

    public DashboardResponse obterDashboard() {
        return new DashboardResponse(
            totalLicencas(),
            totalContratadas(),
            totalUtilizadas(),
            totalOcupacao(),
            totalValorMensal()
        );
    }
}
