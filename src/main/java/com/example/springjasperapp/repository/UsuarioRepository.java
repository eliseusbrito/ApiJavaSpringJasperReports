package com.example.springjasperapp.repository;

import com.example.springjasperapp.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    
    List<Usuario> findByNomeContainingIgnoreCase(String nome);
    
    @Query("SELECT u FROM Usuario u ORDER BY u.dataCriacao DESC")
    List<Usuario> findAllOrderByDataCriacaoDesc();
}