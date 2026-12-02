package br.com.curso.gastos.lancamento;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GastoRepository extends JpaRepository<Gasto, Long> {
    @Modifying
    @Query("delete from Gasto g where g.id = :id")
    int removerPorId(@Param("id") Long id);
}
