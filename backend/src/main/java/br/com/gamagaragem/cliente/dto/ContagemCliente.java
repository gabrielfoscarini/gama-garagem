package br.com.gamagaragem.cliente.dto;

/** Números que acompanham o cliente na listagem: frota ativa, atendimentos em curso e data da última visita. */
public record ContagemCliente(int veiculos, int ordensAbertas, String ultimaVisita) {
    public static final ContagemCliente VAZIA = new ContagemCliente(0, 0, null);
}
