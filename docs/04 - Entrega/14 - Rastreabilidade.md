## 14. Rastreabilidade

| Requisitos | Regras | Casos de uso | Tela ou documento | Modelo e validação |
|---|---|---|---|---|
| <span style="color:var(--gama-revisao, #ad283c)">RF01–RF03</span> | <span style="color:var(--gama-revisao, #ad283c)">RN01–RN02, RN18</span> | <span style="color:var(--gama-revisao, #ad283c)">UC01, UC02</span> | <span style="color:var(--gama-revisao, #ad283c)">Acesso e matriz de permissões</span> | <span style="color:var(--gama-revisao, #ad283c)">Configuração e usuário · CT01, CT15, CT29</span> |
| <span style="color:var(--gama-revisao, #ad283c)">RF04–RF08</span> | <span style="color:var(--gama-revisao, #ad283c)">RN01–RN04, RN33</span> | <span style="color:var(--gama-revisao, #ad283c)">UC02</span> | <span style="color:var(--gama-revisao, #ad283c)">Cadastros e histórico de proprietários</span> | <span style="color:var(--gama-revisao, #ad283c)">Cliente, veículo, titularidade, catálogos · CT25</span> |
| <span style="color:var(--gama-revisao, #ad283c)">RF09–RF11, RF23</span> | <span style="color:var(--gama-revisao, #ad283c)">RN05–RN08, RN15, RN21–RN22, RN34</span> | <span style="color:var(--gama-revisao, #ad283c)">UC03, UC04, UC11</span> | <span style="color:var(--gama-revisao, #ad283c)">Registro manual, conferência de XML e recebimento</span> | <span style="color:var(--gama-revisao, #ad283c)">Compra, item, recebimento e movimento · CT02–CT04, CT08, CT28</span> |
| <span style="color:var(--gama-revisao, #ad283c)">RF12</span> | <span style="color:var(--gama-revisao, #ad283c)">RN09, RN15</span> | <span style="color:var(--gama-revisao, #ad283c)">UC05</span> | <span style="color:var(--gama-revisao, #ad283c)">Consulta de saldo e histórico</span> | <span style="color:var(--gama-revisao, #ad283c)">Peça e movimento · CT05, CT07, CT16</span> |
| <span style="color:var(--gama-revisao, #ad283c)">RF13–RF15</span> | <span style="color:var(--gama-revisao, #ad283c)">RN04, RN10–RN11, RN16, RN20, RN31</span> | <span style="color:var(--gama-revisao, #ad283c)">UC06, UC07</span> | <span style="color:var(--gama-revisao, #ad283c)">Entrada, orçamento e decisão</span> | <span style="color:var(--gama-revisao, #ad283c)">OS, proposta, decisão e evento · CT10, CT23–CT26</span> |
| <span style="color:var(--gama-revisao, #ad283c)">RF16–RF18, RF22</span> | <span style="color:var(--gama-revisao, #ad283c)">RN11–RN15, RN17, RN19–RN22, RN31–RN33</span> | <span style="color:var(--gama-revisao, #ad283c)">UC06, UC08</span> | <span style="color:var(--gama-revisao, #ad283c)">Execução, evidências e histórico da OS</span> | <span style="color:var(--gama-revisao, #ad283c)">Peça da OS, evento, checklist e evidência · CT05–CT11, CT23–CT27</span> |
| <span style="color:var(--gama-revisao, #ad283c)">RF19</span> | <span style="color:var(--gama-revisao, #ad283c)">RN09, RN14–RN15, RN18, RN21–RN26, RN30</span> | <span style="color:var(--gama-revisao, #ad283c)">UC09</span> | <span style="color:var(--gama-revisao, #ad283c)">Ajuste manual e confirmação de negativo</span> | <span style="color:var(--gama-revisao, #ad283c)">Movimento de estoque · CT12–CT17, CT21–CT22</span> |
| <span style="color:var(--gama-revisao, #ad283c)">RF20–RF21</span> | <span style="color:var(--gama-revisao, #ad283c)">RN17–RN18, RN27–RN29</span> | <span style="color:var(--gama-revisao, #ad283c)">UC10</span> | <span style="color:var(--gama-revisao, #ad283c)">Relatórios de compras e OS concluídas</span> | <span style="color:var(--gama-revisao, #ad283c)">Totais na data de recebimento ou conclusão · CT18–CT20</span> |
| <span style="color:var(--gama-revisao, #ad283c)">RNF01, RNF05, RNF07</span> | <span style="color:var(--gama-revisao, #ad283c)">RN02, RN18</span> | <span style="color:var(--gama-revisao, #ad283c)">UC01, UC02, UC08</span> | <span style="color:var(--gama-revisao, #ad283c)">Acesso e evidências</span> | <span style="color:var(--gama-revisao, #ad283c)">Autorização, hash de senha e acesso aos anexos · CT01, CT15, CT29 e revisão de configuração</span> |
| <span style="color:var(--gama-revisao, #ad283c)">RNF02–RNF03</span> | <span style="color:var(--gama-revisao, #ad283c)">RN14–RN15, RN22, RN30</span> | <span style="color:var(--gama-revisao, #ad283c)">UC04, UC08, UC09</span> | <span style="color:var(--gama-revisao, #ad283c)">Recebimento, execução e ajuste</span> | <span style="color:var(--gama-revisao, #ad283c)">Atomicidade, concorrência e auditoria · CT03–CT09, CT13, CT17, CT21–CT22</span> |
| <span style="color:var(--gama-revisao, #ad283c)">RNF04, RNF06</span> | <span style="color:var(--gama-revisao, #ad283c)">RN14, RN24, RN34</span> | <span style="color:var(--gama-revisao, #ad283c)">UC05, UC09, UC11</span> | <span style="color:var(--gama-revisao, #ad283c)">Mensagens, modelos e anexos editáveis</span> | <span style="color:var(--gama-revisao, #ad283c)">Mensagens · CT14, CT20, CT28–CT29. Editabilidade conferida nas fontes Mermaid.</span> |

### Onde conferir cada orientação

| <span style="color:var(--gama-revisao, #ad283c)">Orientação</span> | <span style="color:var(--gama-revisao, #ad283c)">Tela ou evidência</span> | <span style="color:var(--gama-revisao, #ad283c)">Modelo e critério</span> |
|---|---|---|
| Cliente do atendimento | 08 - Protótipos#Veículo e proprietários | TitularidadeVeiculo · CT25 |
| Compra por XML | 08 - Protótipos#Importação e recebimento | Compra / ItemCompra / Recebimento · CT02–04, CT28 |
| Saída com saldo negativo | 08 - Protótipos#Saldo negativo | MovimentoEstoque · CT07, CT14 |
| Revisão e nova autorização | 08 - Protótipos#Orçamento e decisão | VersaoOrcamento / DecisaoOrcamento · CT23, CT24 e CT26 |
| Fotos, checklist e transições | 08 - Protótipos#Fotos, checklist e entrega | EvidenciaOS / ChecklistOS / EventoOS · CT27 |

### Rastreabilidade dos diferenciais

<span style="color:var(--gama-revisao, #ad283c)">RF24–RF25 · RN35–RN37 · UC12 · página do cliente e orçamento interno · LinkOrcamento e DecisaoOrcamento · CT30–CT33. RF26 · RN38 · UC13 · TV da recepção · OrdemServico e Veiculo · CT34.</span>

<span style="color:var(--gama-revisao, #ad283c)">Inventário conferido: RF01–RF27, RNF01–RNF08, RN01–RN38, UC01–UC13 e CT01–CT38. RF24–RF26 e RN35–RN38 estão vinculados a UC12–UC13 e aos critérios futuros CT30–CT34.</span>

<span style="color:var(--gama-revisao, #ad283c)">RF27 · UC02 · lista de clientes · Cliente, titularidade e OS · CT35–CT36. RNF08 · todas as telas · padrões visuais em 08 - Protótipos · CT37–CT38.</span>
