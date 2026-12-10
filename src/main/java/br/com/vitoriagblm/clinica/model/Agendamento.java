package br.com.vitoriagblm.clinica.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "agendamentos")
@Getter
@Setter
@NoArgsConstructor
public class Agendamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // muitos agendamentos podem pertencer a um mesmo paciente
    @ManyToOne(optional = false)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    // muitos agendamentos podem pertencer a um mesmo profissional
    @ManyToOne(optional = false)
    @JoinColumn(name = "profissional_id", nullable = false)
    private Profissional profissional;

    @Column(nullable = false)
    private LocalDateTime dataHora;

    // margem segura para comportar estados de Status sem truncamento
    @Column(nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private Status status = Status.AGENDADO;

    public void cancelar() {
        this.status = Status.CANCELADO;
    }

    public void concluir() {
        this.status = Status.CONCLUIDO;
    }
}