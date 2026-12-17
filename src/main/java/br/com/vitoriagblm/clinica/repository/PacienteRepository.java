package br.com.vitoriagblm.clinica.repository;

import br.com.vitoriagblm.clinica.model.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Interface responsável pelo acesso ao banco de dados da entidade Paciente.
 * Fornece operações CRUD básicas via JpaRepository e consultas personalizadas.
 */

public interface PacienteRepository extends JpaRepository<Paciente, Long> {

    // Verifica se já existe um paciente cadastrado com o CPF informado (campo único)
    boolean existsByCpf(String cpf);
}
