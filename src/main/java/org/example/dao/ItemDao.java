
package org.example.dao;

import java.util.List;
import java.util.Optional;

import org.example.model.Item;
import org.example.model.RaridadeItem;

public interface ItemDao {

    Item insert(Item item);

    Item update(Item item);

    void delete(Item item);

    Optional<Item> findById(Long id);

    List<Item> findAll();

    // Selects extras
    List<Item> findByRaridade(RaridadeItem raridade);

    List<Item> findByJogador(Long jogadorId);

    /**
     * Verifica se o jogador já possui outro item
     * com esse nome, ignorando determinado ID.
     */
    boolean existsByNomeAndJogador(
            String nome,
            Long jogadorId,
            Long ignorarId
    );
}
