package com.example.demo.service;

import java.awt.Color;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import com.example.demo.model.Cita;
import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;

import jakarta.servlet.http.HttpServletResponse;

@Service
public class PdfService {

    public void exportarReceta(HttpServletResponse response, Cita cita) throws IOException {
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();

        // 1. Título y Cabecera
        Font fontTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
        fontTitulo.setSize(18);
        fontTitulo.setColor(new Color(25, 135, 84));

        Paragraph titulo = new Paragraph("Veterinaria ZooloCotas", fontTitulo);
        titulo.setAlignment(Paragraph.ALIGN_CENTER);
        document.add(titulo);

        Font fontSubtitulo = FontFactory.getFont(FontFactory.HELVETICA);
        fontSubtitulo.setSize(12);
        Paragraph subtitulo = new Paragraph("Receta Médica / Historial Clínico", fontSubtitulo);
        subtitulo.setAlignment(Paragraph.ALIGN_CENTER);
        document.add(subtitulo);
        
        document.add(new Paragraph("\n"));

        // 2. Datos del Médico
        Font fontBold = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
        document.add(new Paragraph("Médico Veterinario: " + cita.getMedico().getNombre(), fontBold));
        document.add(new Paragraph("Colegiatura N°: " + cita.getMedico().getNumeroColegiatura()));
        document.add(new Paragraph("Fecha de Atención: " + cita.getFechaHora().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))));
        
        document.add(new Paragraph("----------------------------------------------------------------------------------------------------------------"));

        // 3. Datos del Paciente y Propietario
        document.add(new Paragraph("Paciente: " + cita.getMascota().getNombre() + " (" + cita.getMascota().getEspecie() + ")", fontBold));
        document.add(new Paragraph("Raza: " + cita.getMascota().getRaza()));
        document.add(new Paragraph("Propietario: " + cita.getMascota().getPropietario().getNombre()));
        document.add(new Paragraph("DNI Propietario: " + cita.getMascota().getPropietario().getDni()));

        document.add(new Paragraph("----------------------------------------------------------------------------------------------------------------\n"));

        // 4. Detalles Médicos
        document.add(new Paragraph("Motivo de Consulta:", fontBold));
        document.add(new Paragraph(cita.getMotivo() + "\n\n"));

        document.add(new Paragraph("Anamnesis (Síntomas):", fontBold));
        document.add(new Paragraph(cita.getAnamnesis() + "\n\n"));

        document.add(new Paragraph("Diagnóstico:", fontBold));
        document.add(new Paragraph(cita.getDiagnostico() + "\n\n"));

        // 5. Receta
        Font fontReceta = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
        fontReceta.setSize(14);
        document.add(new Paragraph("TRATAMIENTO / RECETA:", fontReceta));
        document.add(new Paragraph(cita.getTratamiento()));

        // 6. Pie de página
        document.add(new Paragraph("\n\n\n\n\n"));
        Paragraph firma = new Paragraph("_____________________________\nFirma y Sello del Médico");
        firma.setAlignment(Paragraph.ALIGN_CENTER);
        document.add(firma);

        document.close();
    }
}