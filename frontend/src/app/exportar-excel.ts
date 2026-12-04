export async function exportarExcel(nome: string, colunas: string[], linhas: (string | number)[][], total: number) {
  const { default: escrever } = await import('write-excel-file/browser');
  const rodape = Array(colunas.length).fill(null);
  rodape[0] = 'Total'; rodape[colunas.length-1] = total;
  await escrever([colunas.map(value => ({value, fontWeight:'bold' as const})), ...linhas, rodape],
    { columns: colunas.map(() => ({width:22})) }).toFile(nome+'.xlsx');
}
