
package org.example.dao;

import org.example.model.ClasseJogador;
import org.example.model.Jogador;

import java.util.List;
import java.util.Optional;

public interface JogadorDao {

    Jogador insert(Jogador jogador);

    Jogador update(Jogador jogador);

    void delete(Jogador jogador);

    Optional<Jogador> findById(Long id);

    List<Jogador> findAll();

    // Selects extras
    List<Jogador> findByClasse(ClasseJogador classe);

    List<Jogador> findByCla(String cla);

    /**
     * Verifica se existe outro jogador com esse nome,
     * ignorando o ID informado.
     */
    boolean existsByNome(String nome, Long ignorarId);
}
