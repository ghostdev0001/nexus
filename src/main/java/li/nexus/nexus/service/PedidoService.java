package li.nexus.nexus.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import li.nexus.nexus.dto.ItemPostDTO;
import li.nexus.nexus.dto.PedidoGetDTO;
import li.nexus.nexus.dto.PedidoPostDTO;
import li.nexus.nexus.entity.Cliente;
import li.nexus.nexus.entity.Item;
import li.nexus.nexus.entity.Material;
import li.nexus.nexus.entity.Pagamento;
import li.nexus.nexus.entity.Pedido;
import li.nexus.nexus.enums.CategoriaCliente;
import li.nexus.nexus.enums.EstadoPagamento;
import li.nexus.nexus.exception.MaterialNaoEncontradoException;
import li.nexus.nexus.exception.NenhumDadoEncontradoException;
import li.nexus.nexus.exception.NomeNaoEncontradoException;
import li.nexus.nexus.exception.PagamentoPagoException;
import li.nexus.nexus.exception.PagamentoNaoEncontradoException;
import li.nexus.nexus.exception.PedidoNaoEncontradoException;
import li.nexus.nexus.mapper.PedidoMapper;
import li.nexus.nexus.repository.ClienteRepository;
import li.nexus.nexus.repository.ItemRepository;
import li.nexus.nexus.repository.MaterialRepository;
import li.nexus.nexus.repository.PagamentoRepository;
import li.nexus.nexus.repository.PedidoRepository;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final PagamentoRepository pagamentoRepository;
    private final ItemRepository itemRepository;
    private final MaterialRepository materialRepository;
    private final ClienteService clienteService;
    private final PedidoMapper pedidoMapper;

    @Transactional
    public PedidoGetDTO savePedido(PedidoPostDTO dto) {
        if (!clienteRepository.existsByNome(dto.getClienteNome())) {
            throw new NomeNaoEncontradoException("Cliente nao encontrado com este nome: " + dto.getClienteNome());
        }

        if (!pagamentoRepository.existsById(dto.getPagamentoId())) {
            throw new PagamentoNaoEncontradoException("Pagamento nao encontrado com o ID: " + dto.getPagamentoId());
        }

        Cliente cliente = clienteRepository.findByNome(dto.getClienteNome());
        Pagamento pagamento = pagamentoRepository.findById(dto.getPagamentoId()).get();

        List<Long> materialIds = dto.getItens().stream()
                .map(ItemPostDTO::getMaterialId)
                .distinct()
                .toList();

        Map<Long, Material> materiaisPorId = materialRepository.findAllById(materialIds)
                .stream()
                .collect(Collectors.toMap(Material::getId, Function.identity()));

        if (materiaisPorId.size() != materialIds.size()) {
            throw new MaterialNaoEncontradoException(
                    "Um ou mais materiais do pedido não foram encontrados.");
        }

        BigDecimal total = BigDecimal.ZERO;

        for (ItemPostDTO itemDto : dto.getItens()) {
            Material material = materiaisPorId.get(itemDto.getMaterialId());

            BigDecimal subtotal = material.getValor()
                    .multiply(BigDecimal.valueOf(itemDto.getQuantidade()));

            total = total.add(subtotal);
        }

        if (cliente.getCategoria() == CategoriaCliente.VIP) {
            total = total.multiply(BigDecimal.valueOf(100 - 5))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }

        Pedido pedido = pedidoMapper.toEntity(dto);
        pedido.setCliente(cliente);
        pedido.setPagamento(pagamento);
        pedido.setDataEmissao(LocalDate.now());
        pedido.setTotal(total);

        if (pagamento.getEstadoPagamento() != EstadoPagamento.PAGO) {
            clienteService.reservarLimite(cliente, pedido.getTotal());
        }

        Pedido pedidoSalvo = pedidoRepository.save(pedido);

        List<Item> itens = dto.getItens().stream()
                .map(itemDto -> {
                    Item item = new Item();
                    item.setPedido(pedidoSalvo);
                    item.setMaterial(materiaisPorId.get(itemDto.getMaterialId()));
                    item.setQuantidade(itemDto.getQuantidade());
                    return item;
                })
                .toList();

        itemRepository.saveAll(itens);

        return pedidoMapper.toGetDTO(pedidoSalvo);
    }

    @Transactional
    public List<PedidoGetDTO> getPedidos() {
        if (pedidoRepository.findAll().isEmpty()) {
            throw new NenhumDadoEncontradoException("Nenhum dado encontrado ou cadastrado");
        }

        return pedidoMapper.toGetDTOList(pedidoRepository.findAll());
    }

    @Transactional
    public PedidoGetDTO getPedidoById(Long id) {
        if (!pedidoRepository.existsById(id)) {
            throw new PedidoNaoEncontradoException("Pedido nao encontrado com o ID: " + id);
        }

        return pedidoMapper.toGetDTO(pedidoRepository.findById(id).get());
    }

    @Transactional
    public PedidoGetDTO patchPedido(Long id, PedidoPostDTO dto) {
        if (!pedidoRepository.existsById(id)) {
            throw new PedidoNaoEncontradoException("Pedido nao encontrado com o ID: " + id);
        }

        Pedido pedido = pedidoRepository.findById(id).get();
        pedidoMapper.updateEntity(pedido, dto);

        if (dto.getClienteNome() != null) {
            if (!clienteRepository.existsByNome(dto.getClienteNome())) {
                throw new NomeNaoEncontradoException(
                        "Cliente nao encontrado com este nome: " + dto.getClienteNome());
            }
            pedido.setCliente(clienteRepository.findByNome(dto.getClienteNome()));
        }

        if (dto.getPagamentoId() != null) {
            Pagamento pagamento = pagamentoRepository.findById(dto.getPagamentoId())
                    .orElseThrow(() -> new PagamentoNaoEncontradoException(
                            "Pagamento nao encontrado com o ID: " + dto.getPagamentoId()));
                        
            if (pagamento.getEstadoPagamento() == EstadoPagamento.PAGO) {
                throw new PagamentoPagoException("Pagamento já foi pago.");
            }
            pedido.setPagamento(pagamento);

        }

        return pedidoMapper.toGetDTO(pedidoRepository.save(pedido));
    }

    @Transactional
    public void deletePedidoById(Long id) {
        if (!pedidoRepository.existsById(id)) {
            throw new PedidoNaoEncontradoException("Pedido nao encontrado com o ID: " + id);
        }

        pedidoRepository.delete(pedidoRepository.findById(id).get());
    }

}
