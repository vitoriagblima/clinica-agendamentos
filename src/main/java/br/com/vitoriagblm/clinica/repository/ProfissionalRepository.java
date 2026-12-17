
package br.com.vitoriagblm.clinica.repository;

import br.com.vitoriagblm.clinica.model.Profissional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Interface responsável pelo acesso ao banco de dados da entidade Profissional.
 * Fornece as operações CRUD básicas (salvar, buscar, listar e deletar) via JpaRepository.
 */

public interface ProfissionalRepository extends JpaRepository<Profissional, Long> {
}
