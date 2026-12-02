package li.nexus.nexus.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import li.nexus.nexus.dto.ClienteGetDTO;
import li.nexus.nexus.dto.ClientePostDTO;
import li.nexus.nexus.entity.Cliente;
import li.nexus.nexus.exception.CNPJInvalidoException;
import li.nexus.nexus.exception.CNPJJaCadastradoException;
import li.nexus.nexus.exception.CNPJNaoEncontradoException;
import li.nexus.nexus.exception.NenhumDadoEncontradoException;
import li.nexus.nexus.exception.PedidoValorExcedeLimiteCreditoException;
import li.nexus.nexus.mapper.ClienteMapper;
import li.nexus.nexus.repository.ClienteRepository;
import li.nexus.nexus.util.DocumentoValidator;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;

    @Transactional
    public ClienteGetDTO saveCliente(ClientePostDTO dto) {
        if (clienteRepository.existsByCnpj(dto.getCnpj())) {
            throw new CNPJJaCadastradoException("Cliente ja cadastrado com este CNPJ: " + dto.getCnpj());
        }

        if (!DocumentoValidator.cnpjValido(dto.getCnpj())) {
            throw new CNPJInvalidoException("O CNPJ informado é inválido.");
        }

        return clienteMapper.toGetDTO(clienteRepository.save(clienteMapper.toEntity(dto)));
    }

    @Transactional
    public List<ClienteGetDTO> getClientes() {
        if (clienteRepository.findAll().isEmpty()) {
            throw new NenhumDadoEncontradoException("Nenhum dado cadastrado ou encontrado.");
        }

        return clienteMapper.toGetDTOList(clienteRepository.findAll());
    }

    @Transactional
    public ClienteGetDTO getClienteByCnpj(String cnpj) {
        if (!clienteRepository.existsByCnpj(cnpj)) {
            throw new CNPJNaoEncontradoException("Cliente não encontrado com este CNPJ: " + cnpj);
        }

        return clienteMapper.toGetDTO(clienteRepository.findByCnpj(cnpj));
    }

    @Transactional
    public ClienteGetDTO patchCliente(String cnpj, ClientePostDTO dto) {
        if (!clienteRepository.existsByCnpj(cnpj)) {
            throw new CNPJNaoEncontradoException("Cliente não encontrado com este CNPJ: " + cnpj);
        }

        if (!DocumentoValidator.cnpjValido(dto.getCnpj())) {
            throw new CNPJInvalidoException("O CNPJ informado é inválido.");
        }

        Cliente cliente = clienteRepository.findByCnpj(cnpj);
        clienteMapper.updateEntity(cliente, dto);
        return clienteMapper.toGetDTO(clienteRepository.save(cliente));
    }

    @Transactional
    public void deleteClienteByCnpj(String cnpj) {
        if (!clienteRepository.existsByCnpj(cnpj)) {
            throw new CNPJNaoEncontradoException("Cliente não encontrado com este CNPJ: " + cnpj);
        }

        clienteRepository.delete(clienteRepository.findByCnpj(cnpj));
    }

    public void reservarLimite(Cliente cliente, BigDecimal valor) {
        BigDecimal limiteAtual = BigDecimal.valueOf(cliente.getLimite());

        if (limiteAtual.compareTo(valor) < 0) {
            throw new PedidoValorExcedeLimiteCreditoException(
                    "O valor do pedido excede o limite disponível do cliente.");
        }

        cliente.setLimite(limiteAtual.subtract(valor).doubleValue());
        clienteRepository.save(cliente);
    }

    public void devolverLimite(Cliente cliente, BigDecimal valor) {
        BigDecimal limiteAtual = BigDecimal.valueOf(cliente.getLimite());

        cliente.setLimite(limiteAtual.add(valor).doubleValue());
        clienteRepository.save(cliente);
    }
}
