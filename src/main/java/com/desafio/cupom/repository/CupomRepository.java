package com.desafio.cupom.repository;

import com.desafio.cupom.domain.Cupom;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CupomRepository extends JpaRepository<Cupom, Long> {

    @Query("select cupom from Cupom cupom")
    List<Cupom> buscarTodos();

    @Query("select cupom from Cupom cupom where cupom.id = :id")
    Optional<Cupom> buscarPorId(@Param("id") Long id);

    @Query("select cupom from Cupom cupom where cupom.codigo = :codigo")
    Optional<Cupom> buscarPorCodigo(@Param("codigo") String codigo);

    default Cupom salvar(Cupom cupom) {
        return save(cupom);
    }
}
