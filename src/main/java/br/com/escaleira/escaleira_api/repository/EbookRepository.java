package br.com.escaleira.escaleira_api.repository;

import br.com.escaleira.escaleira_api.entity.EbookEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EbookRepository extends JpaRepository<EbookEntity, Long> {

    boolean existsBySlugIgnoreCase(String slug);

    boolean existsBySlugIgnoreCaseAndIdEbookNot(
            String slug, Long idEbook
    );
}