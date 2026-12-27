package br.com.escaleira.escaleira_api.repository;

import br.com.escaleira.escaleira_api.entity.ModalidadeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ModalidadeRepository extends JpaRepository<ModalidadeEntity, Long> {
}
