package com.ghg.Portaria.domain.morador;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {

    @Query("SELECT v FROM Veiculo v JOIN v.morador m WHERE v.placa = :placa AND m.ativo = true")
    Optional<Veiculo> findByPlacaAndMoradorAtivo(@Param("placa") String placa);
}
