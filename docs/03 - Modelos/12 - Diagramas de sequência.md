## 12. Diagramas de sequência

<span style="color:var(--gama-revisao, #ad283c)">As sequências descrevem a utilização de peça na OS (UC08) e a decisão sobre uma revisão do orçamento (UC07).</span>

**UC08 — confirmar utilização de peça na ordem de serviço.** O diagrama abaixo mostra a sequência normal e os resultados alternativos.

```mermaid
sequenceDiagram
    actor M as Mecânico
    participant A as Aplicação
    participant D as Domínio
    participant B as Banco
    M->>A: Confirmar uso da linha
    A->>A: Validar identidade e perfil
    A->>B: Iniciar transação e serializar peça
    A->>B: Consultar saída anterior da linha
    alt Linha já consumida
        A->>B: Encerrar sem nova saída
        A-->>M: Mostrar confirmação anterior
    else Primeira confirmação
        A->>D: Verificar estado e aprovação vigente
        A->>B: Recalcular saldo previsto
        alt Estado inválido ou confirmação de negativo ausente ou desatualizada
            A->>B: Desfazer transação
            A-->>M: Exibir motivo ou novo saldo para confirmação
        else Uso autorizado
            A->>B: Registrar saída, consentimento se necessário e utilização
            A->>B: Confirmar transação
            A-->>M: Mostrar utilização e saldo
        end
    end
```


<span style="color:var(--gama-revisao, #ad283c)">Falhas de persistência desfazem a operação. A revalidação do saldo evita confirmar um valor diferente daquele apresentado ao usuário.</span>

### UC07 — Revisar o preço antes da execução

```mermaid
sequenceDiagram
    actor C as Cliente
    actor T as Atendente
    participant S as Sistema
    T->>S: Preparar revisão do serviço ainda não executado
    S-->>T: v1 aprovada R$ 381 e v2 proposta R$ 411
    T->>C: Comunicar proposta revisada
    C-->>T: Informar decisão
    T->>S: Registrar resposta, valor, meio e data
    alt Aprovação da revisão
        S-->>T: Liberar a linha pelo novo valor
    else Recusa da revisão
        S-->>T: Manter a condição anteriormente aprovada
    end
```

### Resposta direta do cliente

<span style="color:var(--gama-revisao, #ad283c)">Cliente abre link → API consulta proposta → cliente envia decisão → API valida versão e grava decisão, evento e situação na mesma transação → oficina e painel consultam o resultado.</span>
