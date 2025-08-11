package com.example.springjasperapp.service;

import com.example.springjasperapp.entity.Usuario;
import com.example.springjasperapp.repository.UsuarioRepository;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.HtmlExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleHtmlExporterOutput;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RelatorioService {
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    public byte[] gerarRelatorioUsuarios(String formato) throws Exception {
        // Buscar dados
        List<Usuario> usuarios = usuarioRepository.findAllOrderByDataCriacaoDesc();
        
        // Carregar template do relatório
        InputStream jasperStream = new ClassPathResource("reports/usuarios.jasper").getInputStream();
        
        // Parâmetros do relatório
        Map<String, Object> parametros = new HashMap<>();
        parametros.put("titulo", "Relatório de Usuários");
        parametros.put("totalUsuarios", usuarios.size());
        
        // Fonte de dados
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(usuarios);
        
        // Preencher relatório
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperStream, parametros, dataSource);
        
        // Exportar conforme formato solicitado
        return switch (formato.toLowerCase()) {
            case "pdf" -> JasperExportManager.exportReportToPdf(jasperPrint);
            case "html" -> exportToHtml(jasperPrint);
            default -> throw new IllegalArgumentException("Formato não suportado: " + formato);
        };
    }
    
    private byte[] exportToHtml(JasperPrint jasperPrint) throws JRException {
        HtmlExporter exporter = new HtmlExporter();
        ByteArrayOutputStream htmlOutputStream = new ByteArrayOutputStream();
        
        exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
        exporter.setExporterOutput(new SimpleHtmlExporterOutput(htmlOutputStream));
        
        exporter.exportReport();
        
        return htmlOutputStream.toByteArray();
    }
}