package com.example.biblioteca_api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "livro")
public class Livro {

    private static final int SEM_EXEMPLARES = 0;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, unique = true, length = 13)
    private String isbn;

    @Column(nullable = false)
    private Integer anoPublicacao;

    @Column(nullable = false)
    private Integer quantidadeTotal;

    @Column(nullable = false)
    private Integer quantidadeDisponivel;

    @Version
    @Column(nullable = false)
    private Long versao;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "livro_autor",
            joinColumns = @JoinColumn(name = "livro_id"),
            inverseJoinColumns = @JoinColumn(name = "autor_id"))
    private Set<Autor> autores = new HashSet<>();

    public int getQuantidadeEmprestada() {
        return quantidadeTotal - quantidadeDisponivel;
    }

    public boolean possuiExemplarDisponivel() {
        return quantidadeDisponivel > SEM_EXEMPLARES;
    }

    public void emprestarExemplar() {
        quantidadeDisponivel--;
    }

    public void devolverExemplar() {
        quantidadeDisponivel++;
    }

    public void alterarQuantidadeTotal(int novaQuantidadeTotal) {
        int emprestados = getQuantidadeEmprestada();
        this.quantidadeTotal = novaQuantidadeTotal;
        this.quantidadeDisponivel = novaQuantidadeTotal - emprestados;
    }
}
