package br.com.gamagaragem.cliente.repository;

import br.com.gamagaragem.cliente.entity.Cliente;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Integer> {
    Page<Cliente> findByNomeContainingIgnoreCase(String nome, Pageable pagina);
}
