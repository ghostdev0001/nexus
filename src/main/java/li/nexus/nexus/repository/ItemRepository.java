package li.nexus.nexus.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import li.nexus.nexus.entity.Item;

public interface ItemRepository extends JpaRepository<Item, Long> {

    boolean existsByPedidoId(Long pedidoId);

    List<Item> findAllByPedidoId(List<Long> pedidoId);
}
