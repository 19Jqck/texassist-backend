package pe.textil.texassist.model;

public enum TipoIncidencia {
    DESVIACION_PROCESO("Desviación de proceso"),
    FALLA_MAQUINA("Falla de máquina"),
    CALIDAD("Calidad"),
    MATERIAL("Material o insumo"),
    SEGURIDAD("Seguridad"),
    CONSULTA_GENERAL("Consulta general");

    private final String etiqueta;
    TipoIncidencia(String etiqueta) { this.etiqueta = etiqueta; }
    public String getEtiqueta() { return etiqueta; }
}
