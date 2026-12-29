package br.com.escaleira.escaleira_api.repository;

import br.com.escaleira.escaleira_api.entity.AgendamentoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AgendamentoRepository extends JpaRepository<AgendamentoEntity, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByTelefoneIgnoreCase(String telefone);

    boolean existsByEmailIgnoreCaseAndIdAgendamentoNot(
            String email, Long idAgendamento
    );

    boolean existsByTelefoneIgnoreCaseAndIdAgendamentoNot(
            String telefone, Long idAgendamento
    );
}