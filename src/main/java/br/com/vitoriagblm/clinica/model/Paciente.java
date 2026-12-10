package br.com.vitoriagblm.clinica.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "pacientes")
@Getter
@Setter
@NoArgsConstructor
public class Paciente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // limite seguro para comportar nomes completos compostos sem truncamento
    @Column(nullable = false, length = 150)
    private String nome;

    // tamanho de 14 caracteres para suportar a máscara padrão (000.000.000-00)
    @Column(nullable = false, unique = true, length = 14)
    private String cpf;

    // suporta telefone formatado com DDD e DDI (ex: +55 (41) 99999-9999)
    @Column(nullable = false, length = 20)
    private String telefone;
}
