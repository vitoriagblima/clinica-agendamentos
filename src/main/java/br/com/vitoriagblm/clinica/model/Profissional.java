package br.com.vitoriagblm.clinica.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "profissionais")
@Getter
@Setter
@NoArgsConstructor
public class Profissional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // limite seguro para comportar nomes completos compostos sem truncamento
    @Column(nullable = false, length = 150)
    private String nome;

    // margem segura para comportar nomes de especialidades atuais e futuros sem truncamento
    @Column(nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private Especialidade especialidade;
}
