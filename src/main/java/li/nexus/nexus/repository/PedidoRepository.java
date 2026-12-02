package li.nexus.nexus.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import li.nexus.nexus.entity.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    Optional<Pedido> findByPagamentoId(Long pagamentoId);
}
