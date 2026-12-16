package com.desafio.licencas.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.desafio.licencas.entity.Licenca;

// O repository substitui a List que guardava as licenças na memória.
// JpaRepository<Licenca, Long> já traz save, findAll, findById, deleteById, count...
// O Spring escreve a implementação sozinho: nós só declaramos a interface.
public interface LicencaRepository extends JpaRepository<Licenca, Long> {

    // Consulta derivada do nome do método. O Spring lê
    // "findBy NomeSoftware Containing IgnoreCase" e gera o SQL:
    // SELECT * FROM licenca WHERE UPPER(nome_software) LIKE UPPER('%texto%')
    List<Licenca> findByNomeSoftwareContainingIgnoreCase(String nome);
}
