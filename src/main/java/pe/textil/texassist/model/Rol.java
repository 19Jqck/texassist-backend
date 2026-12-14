package pe.textil.texassist.model;

/** Perfiles del desafio. El nivel define que procedimientos puede ver cada perfil (RNF02). */
public enum Rol {
    OPERARIO(1), SUPERVISOR(2), PLANEAMIENTO(3);

    private final int nivel;
    Rol(int nivel) { this.nivel = nivel; }
    public int getNivel() { return nivel; }
    public boolean alcanza(Rol minimo) { return this.nivel >= minimo.nivel; }
}
