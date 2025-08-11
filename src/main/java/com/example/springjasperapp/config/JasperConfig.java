package com.example.springjasperapp.config;

import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JRException;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.io.FileOutputStream;
import java.io.File;

@Component
public class JasperConfig implements CommandLineRunner {
    
    @Override
    public void run(String... args) throws Exception {
        System.out.println("Iniciando compilação dos relatórios JasperReports...");
        
        try {
            // Verificar se o diretório de relatórios existe
            ClassPathResource resource = new ClassPathResource("reports/");
            if (resource.exists()) {
                System.out.println("Diretório de relatórios encontrado.");
                // Compilar relatórios se necessário
                compileReportIfNeeded("reports/usuarios.jrxml");
            } else {
                System.out.println("Diretório de relatórios não encontrado. Criando estrutura...");
                // Aqui você pode criar a estrutura de diretórios se necessário
            }
        } catch (Exception e) {
            System.err.println("Erro durante a inicialização dos relatórios: " + e.getMessage());
        }
    }
    
    private void compileReportIfNeeded(String jrxmlPath) {
        try {
            // Verificar se o arquivo .jrxml existe
            ClassPathResource jrxmlResource = new ClassPathResource(jrxmlPath);
            if (jrxmlResource.exists()) {
                System.out.println("Arquivo JRXML encontrado: " + jrxmlPath);
                
                // Compilar o relatório
                InputStream jrxmlInputStream = jrxmlResource.getInputStream();
                String jasperPath = jrxmlPath.replace(".jrxml", ".jasper");
                String outputPath = "src/main/resources/" + jasperPath;
                
                // Criar diretório se não existir
                File outputFile = new File(outputPath);
                outputFile.getParentFile().mkdirs();
                
                // Compilar usando InputStream e OutputStream
                FileOutputStream jasperOutputStream = new FileOutputStream(outputPath);
                JasperCompileManager.compileReportToStream(
                    jrxmlInputStream, 
                    jasperOutputStream
                );
                
                // Fechar streams
                jrxmlInputStream.close();
                jasperOutputStream.close();
                
                System.out.println("Relatório compilado com sucesso: " + jasperPath);
            } else {
                System.out.println("Arquivo JRXML não encontrado: " + jrxmlPath);
            }
        } catch (Exception e) {
            System.err.println("Erro ao compilar relatório " + jrxmlPath + ": " + e.getMessage());
        }
    }
}