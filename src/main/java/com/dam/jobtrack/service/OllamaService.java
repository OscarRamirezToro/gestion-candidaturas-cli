package com.dam.jobtrack.service;

import com.dam.jobtrack.exception.IaException;
import com.dam.jobtrack.model.Oferta;
import io.github.ollama4j.Ollama;
import io.github.ollama4j.models.generate.OllamaGenerateRequest;
import io.github.ollama4j.models.response.OllamaResult;

public class OllamaService implements AsistenteIaPort {

    private static final String DEFAULT_HOST = "http://localhost:11434";
    private static final String DEFAULT_MODEL = "llama3.2";
    private static final long TIMEOUT_SECONDS = 90L;

    private final Ollama ollamaClient;
    private final String model;

    public OllamaService() {
        this(DEFAULT_HOST, DEFAULT_MODEL);
    }

    public OllamaService(String host, String model) {
        this.ollamaClient = new Ollama(host);
        this.ollamaClient.setRequestTimeoutSeconds(TIMEOUT_SECONDS);
        this.model = model;
    }

    @Override
    public String generarCartaPresentacion(Oferta oferta) throws IaException {
        if (oferta == null) {
            throw new IaException("No se ha seleccionado ninguna oferta válida para generar la carta.");
        }

        if (!servidorDisponible()) {
            throw new IaException(
                    "No se pudo conectar con el servidor local de Ollama en " + DEFAULT_HOST + ".\n" +
                            "Comprueba que el contenedor Docker 'ollama-jobtrack' esté iniciado."
            );
        }

        String prompt = construirPromptCarta(oferta);

        try {
            OllamaGenerateRequest request = OllamaGenerateRequest.builder()
                    .withModel(model)
                    .withPrompt(prompt)
                    .build();

            OllamaResult result = ollamaClient.generate(request, null);

            if (result == null || result.getResponse() == null || result.getResponse().isBlank()) {
                throw new IaException("El modelo de IA devolvió una respuesta vacía.");
            }

            return result.getResponse().trim();
        } catch (IaException e) {
            throw e;
        } catch (Exception e) {
            throw new IaException(
                    "Error al comunicarse con Ollama (" + model + "): " + e.getMessage(),
                    e
            );
        }
    }

    private boolean servidorDisponible() {
        try {
            return ollamaClient.ping();
        } catch (Exception e) {
            return false;
        }
    }

    private String construirPromptCarta(Oferta oferta) {
        String titulo = valorSeguro(oferta.getTitulo(), "Desarrollador/a de Software");
        String empresa = valorSeguro(oferta.getNombreEmpresa(), "la empresa");
        String descripcion = valorSeguro(oferta.getDescripcion(), "Sin descripción detallada.");
        String salario = (oferta.getSalario() != null)
                ? oferta.getSalario().toPlainString() + " €"
                : "No especificado";

        return "Actúa como un candidato técnico especializado en desarrollo de software (perfil DAM). " +
                "Redacta una carta de presentación profesional, directa y persuasiva en español para postular a la siguiente oferta de empleo.\n\n" +
                "CONTEXTO DE LA OFERTA:\n" +
                "- Puesto: " + titulo + "\n" +
                "- Empresa: " + empresa + "\n" +
                "- Salario orientativo: " + salario + "\n" +
                "- Descripción y requisitos: " + descripcion + "\n\n" +
                "INSTRUCCIONES:\n" +
                "- Devuelve únicamente el texto de la carta listo para copiar y pegar (sin saludos introductorios ni explicaciones tuyas fuera de la carta).\n" +
                "- Usa marcadores entre corchetes como [Tu Nombre] o [Tu Teléfono/Email] donde falten datos personales.\n" +
                "- Mantén un tono profesional, cercano y orientado a aportar valor desde el primer día (máximo 3-4 párrafos).";
    }

    private String valorSeguro(String valor, String porDefecto) {
        return (valor == null || valor.isBlank()) ? porDefecto : valor.trim();
    }
}