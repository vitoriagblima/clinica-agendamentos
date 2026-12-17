package br.com.vitoriagblm.clinica.repository;

import br.com.vitoriagblm.clinica.model.Agendamento;
import br.com.vitoriagblm.clinica.model.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

/**
 * Interface responsável pelo acesso ao banco de dados da entidade Agendamento.
 * Fornece operações CRUD básicas e verificação de conflito de horários na agenda do profissional.
 */
public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    // Verifica conflito em janela aberta (> inicio e < fim), permitindo consultas seguidas a cada 1h (RN02 e RN03)
    @Query("""
            SELECT COUNT(a) > 0 
            FROM Agendamento a 
            WHERE a.profissional.id = :profissionalId 
              AND a.status = :status 
              AND a.dataHora > :inicio 
              AND a.dataHora < :fim
            """)
    boolean existeConflitoDeHorario(
            @Param("profissionalId") Long profissionalId,
            @Param("status") Status status,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);
}
